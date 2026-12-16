package com.tvcleanzer.launcher;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Refract the launcher's blurred banner, without copying the window or blurring its controls. */
final class LiquidGlass extends Drawable {
    private final BannerWash source;
    private final float radius, unit;
    private final int opacity;
    private final Paint lens = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Matrix transform = new Matrix();
    private final int[] location = new int[2];
    private GlassShader effect;
    private boolean useShader = android.os.Build.VERSION.SDK_INT >= 33;
    private Bitmap bitmap;
    private int alpha = 255;

    LiquidGlass(BannerWash source, float radius, float unit, int transparency) {
        this.source = source;
        this.radius = radius;
        this.unit = unit;
        opacity = 100 - transparency * 20;
        ColorMatrix color = new ColorMatrix();
        color.setSaturation(1.38f);
        lens.setColorFilter(new ColorMatrixColorFilter(color));
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(unit * Ui.EDGE_DP);
        if (source != null) source.track(this);
    }

    @Override protected void onBoundsChange(Rect b) {
        if (b.isEmpty()) return;
        body.setShader(new LinearGradient(0, b.top, 0, b.bottom,
                new int[]{0xF32C2D34, 0xFB101118, 0xFF090A10, 0xFA1A1B24},
                new float[]{0f, .22f, .83f, 1f}, Shader.TileMode.CLAMP));
        rim.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom,
                new int[]{0x68191C24, Ui.GLASS_EDGE, 0x52070A11, 0x75050810, 0x64161B24},
                new float[]{0f, .18f, .52f, .86f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override public void draw(Canvas c) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        float r = Math.min(radius, Math.min(b.width(), b.height()) / 2f);
        rect.set(b);
        Bitmap frame = source == null ? null : source.frame();
        if (frame != null && getCallback() instanceof View) {
            if (frame != bitmap) {
                bitmap = frame;
                lens.setShader(new BitmapShader(frame, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            }
            View host = (View) getCallback();
            host.getLocationInWindow(location);
            int x = location[0], y = location[1];
            source.getLocationInWindow(location);
            float scale = Math.max((float) source.getWidth() / frame.getWidth(),
                    (float) source.getHeight() / frame.getHeight());
            float dx = location[0] - x + (source.getWidth() - frame.getWidth() * scale) / 2f;
            float dy = location[1] - y + (source.getHeight() - frame.getHeight() * scale) / 2f;
            boolean rendered = false;
            if (useShader && c.isHardwareAccelerated()) {
                try {
                    if (effect == null) effect = new GlassShader(host.getContext(), unit);
                    transform.setScale(scale, scale);
                    transform.postTranslate(dx, dy);
                    lens.getShader().setLocalMatrix(transform);
                    effect.draw(c, rect, r, lens.getShader(), alpha * opacity / 100);
                    rendered = true;
                } catch (RuntimeException unsupported) {
                    useShader = false;
                    android.util.Log.w("LiquidGlass", "Using Canvas fallback", unsupported);
                }
            }
            if (!rendered) {
                // Sample progressively further inside at the curved perimeter.
                // Nested strokes avoid full-screen render passes on older TV GPUs.
                float depth = Math.min(12 * unit, r * .65f);
                lens.setStyle(Paint.Style.STROKE);
                lens.setStrokeWidth(depth / 6f + .5f);
                for (int i = 0; i < 6; i++) {
                    float t = (i + .5f) / 6f;
                    float inset = depth * t;
                    float bend = 24 * unit * (1 - t) * (1 - t);
                    transform.setScale(scale, scale);
                    transform.postTranslate(dx, dy);
                    transform.postScale(1 + bend * 2 / b.width(), 1 + bend * 2 / b.height(),
                            b.exactCenterX(), b.exactCenterY());
                    lens.getShader().setLocalMatrix(transform);
                    lens.setAlpha(Math.round((1 - t) * (90 + opacity) * alpha / 255f));
                    rect.set(b);
                    rect.inset(inset, inset);
                    c.drawRoundRect(rect, r - inset, r - inset, lens);
                }
            }
        }
        rect.set(b);
        body.setAlpha(220 * opacity * alpha / 25500);
        c.drawRoundRect(rect, r, r, body);
        rect.inset(rim.getStrokeWidth() * .5f, rim.getStrokeWidth() * .5f);
        c.drawRoundRect(rect, r, r, rim);
    }

    @Override public void setAlpha(int alpha) {
        this.alpha = alpha;
        rim.setAlpha(alpha);
        invalidateSelf();
    }
    @Override public void setColorFilter(ColorFilter filter) {
        body.setColorFilter(filter);
        invalidateSelf();
    }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
