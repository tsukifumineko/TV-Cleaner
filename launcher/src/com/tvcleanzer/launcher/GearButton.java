package com.tvcleanzer.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Round focusable settings button with a filled gear. */
final class GearButton extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Glyphs symbols;
    private final int idle, ink;

    GearButton(Context c, int accent) {
        super(c);
        idle = GlassMenu.idle(c);
        ink = GlassMenu.ink(c);
        setFocusable(true);
        // Android 8+ paints a grey "default focus highlight" over focusable views without a
        // focused-state background: on tiles it covered the colour ring ("рамка обрезается").
        if (android.os.Build.VERSION.SDK_INT >= 26) setDefaultFocusHighlightEnabled(false);
        setClickable(true);
        symbols = new Glyphs(c);
        setOnFocusChangeListener((v, has) -> {
            animate().scaleX(has ? 1.15f : 1f).scaleY(has ? 1.15f : 1f).setDuration(160).start();
            invalidate();
        });
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), cx = w / 2f, cy = getHeight() / 2f;
        boolean f = hasFocus() || isFocused();
        fill.setColor(f ? 0xFFFFFFFF : idle);
        c.drawCircle(cx, cy, Math.min(w, getHeight()) / 2f, fill);

        symbols.draw(c, Glyphs.GEAR, cx, cy, w * .34f, f ? 0xFF111111 : ink);
    }
}
