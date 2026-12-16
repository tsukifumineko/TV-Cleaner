package com.tvcleanzer.launcher;

import android.content.Context;
import android.graphics.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/** API 33+ adapter for QmDeve/AndroidLiquidGlassView's MIT shader, revision d4238c5.
 * The sampled layer is already blurred and scaled by BannerWash. */
@android.annotation.TargetApi(33)
final class GlassShader {
    private static String program;
    private final RuntimeShader shader;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    GlassShader(Context context, float unit) {
        if (program == null) program = load(context);
        shader = new RuntimeShader(program);
        shader.setFloatUniform("offset", 0f, 0f);
        shader.setFloatUniform("refractionHeight", 12f * unit);
        shader.setFloatUniform("refractionAmount", -24f * unit);
        shader.setFloatUniform("depthEffect", .32f);
        shader.setFloatUniform("chromaticAberration", .28f);
        shader.setFloatUniform("contrast", .06f);
        shader.setFloatUniform("whitePoint", -.08f);
        shader.setFloatUniform("chromaMultiplier", 1.24f);
        shader.setFloatUniform("tintColor", .035f, .045f, .085f);
        shader.setFloatUniform("tintAlpha", .16f);
        paint.setShader(shader);
    }

    private static String load(Context context) {
        int id = context.getResources().getIdentifier("liquidglass_effect", "raw", context.getPackageName());
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getResources().openRawResource(id), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) text.append(line).append('\n');
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return text.toString();
    }

    void draw(Canvas canvas, RectF bounds, float radius, Shader backdrop, int alpha) {
        shader.setFloatUniform("size", bounds.width(), bounds.height());
        shader.setFloatUniform("cornerRadii", radius, radius, radius, radius);
        shader.setInputShader("content", backdrop);
        paint.setAlpha(alpha);
        canvas.drawRoundRect(bounds, radius, radius, paint);
    }
}
