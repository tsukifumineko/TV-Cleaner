package com.tvcleanzer.launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.ImageView;

/** Blend at the small IconArt.wash resolution, keeping wallpaper opacity constant. */
final class BannerWash extends ImageView {
    private final Paint mix = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final ValueAnimator fade = ValueAnimator.ofFloat(0f, 1f);
    private Bitmap frame, start, target;
    private Canvas output;

    BannerWash(Context context, float opacity) {
        super(context);
        setScaleType(ScaleType.CENTER_CROP);
        setAlpha(opacity);
        fade.addUpdateListener(a -> {
            output.drawBitmap(start, 0, 0, null);
            mix.setAlpha(Math.round(255 * a.getAnimatedFraction()));
            output.drawBitmap(target, 0, 0, mix);
            invalidate();
        });
    }

    void show(Bitmap next, int duration) {
        if (next == target) return;
        fade.cancel();
        if (frame == null) {
            frame = next.copy(Bitmap.Config.ARGB_8888, true);
            start = next.copy(Bitmap.Config.ARGB_8888, true);
            output = new Canvas(frame);
            setImageBitmap(frame);
            target = next;
            if (duration > 0) {
                float opacity = getAlpha();
                setAlpha(0f);
                animate().alpha(opacity).setDuration(duration).start();
            }
            return;
        }
        target = next;
        if (duration == 0) {
            output.drawBitmap(next, 0, 0, null);
            invalidate();
            return;
        }
        // A key repeat can interrupt a transition at any point.
        new Canvas(start).drawBitmap(frame, 0, 0, null);
        fade.setDuration(duration);
        fade.start();
    }

    @Override protected void onDetachedFromWindow() {
        fade.cancel();
        animate().cancel();
        super.onDetachedFromWindow();
    }
}
