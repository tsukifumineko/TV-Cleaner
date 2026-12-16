package com.tvcleanzer.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.widget.LinearLayout;

/** A single moving selection behind the toolbar symbols. */
final class HeaderStrip extends LinearLayout {
    static final int HIGHLIGHT = 0x40FFFFFF;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean animate;
    private View target;
    private float from, center;
    private long started;

    HeaderStrip(Context context, boolean animate) {
        super(context);
        this.animate = animate;
        paint.setColor(HIGHLIGHT);
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        View next = getFocusedChild();
        if (next == null) {
            for (int i = 0; i < getChildCount(); i++) {
                View item = getChildAt(i);
                if (item.isSelected() && item.getVisibility() == VISIBLE) {
                    next = item;
                    break;
                }
            }
        }
        if (next != null) {
            float end = (next.getLeft() + next.getRight()) * .5f;
            long now = getDrawingTime();
            if (next != target) {
                from = target == null || !animate ? end : center;
                started = now;
            }
            float t = Math.min(1f, Math.max(0f, (now - started) / 170f));
            center = end + (from - end) * (1f - t) * (1f - t) * (1f - t);
            float half = next.getWidth() * .5f;
            float radius = next.getHeight() * .5f;
            canvas.drawRoundRect(center - half, next.getTop(), center + half, next.getBottom(),
                    radius, radius, paint);
            if (t < 1f && from != end) postInvalidateOnAnimation();
        }
        target = next;
        super.dispatchDraw(canvas);
    }
}
