package com.tvcleanzer.launcher;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.content.Context;
import android.graphics.drawable.Drawable;

/** Google Material Symbols, filled. Each view owns its tinted vector. */
final class Glyphs {
    static final int WIFI = 0, ETHERNET = 1, VPN = 2, OFFLINE = 3, TV = 4, BT = 5, BT_OFF = 6,
            GEAR = 7, MORE = 8, INPUT = 9, VPN_PLATE = 10, MEM = 11, POWER = 12, LIVE = 13, AV = 14,
            PREVIOUS = 15, NEXT = 16, PLAY = 17, PAUSE = 18;

    private static final String[] NAMES = {
            "wifi", "lan", "vpn_lock", "wifi_off", "tv_options_input_settings", "bluetooth",
            "bluetooth_disabled", "settings", "apps", "settings_input_hdmi", "vpn_key", "memory",
            "power_settings_new", "live_tv", "settings_input_component", "skip_previous",
            "skip_next", "play_arrow", "pause"
    };
    private final Context context;
    private Drawable icon;
    private int current = -1, tint;

    Glyphs(Context context) { this.context = context; }

    void draw(Canvas canvas, int glyph, float cx, float cy, float half, int color) {
        if (glyph != current) {
            int id = context.getResources().getIdentifier("ms_" + NAMES[glyph], "drawable", context.getPackageName());
            icon = context.getDrawable(id).mutate();
            current = glyph;
            tint = ~color;
        }
        if (tint != color) {
            icon.setTint(color);
            tint = color;
        }
        int size = Math.max(1, Math.round(half * 2));
        int left = Math.round(cx - size * .5f), top = Math.round(cy - size * .5f);
        icon.setBounds(left, top, left + size, top + size);
        icon.draw(canvas);
    }

    /** A dock button's face: a grey glass square (or circle) with a white glyph, the size of an
     *  app icon next to it (owners: «Все приложения» and the gear as icons, not words). */
    static final class Face extends Drawable {
        private final int glyph;
        private final boolean round;
        private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Glyphs symbols;

        Face(Context context, int glyph, boolean round) {
            symbols = new Glyphs(context);
            this.glyph = glyph;
            this.round = round;
        }

        @Override public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            float w = b.width(), h = b.height(), cx = b.exactCenterX(), cy = b.exactCenterY();
            bg.setShader(new android.graphics.LinearGradient(0, b.top, 0, b.bottom,
                    0xFF6B7280, 0xFF4B5563, android.graphics.Shader.TileMode.CLAMP));
            if (round) c.drawCircle(cx, cy, Math.min(w, h) / 2f, bg);
            else c.drawRect(b, bg);
            float s = Math.min(w, h) * (glyph == MORE ? 0.30f : 0.27f);
            symbols.draw(c, glyph, cx, cy, s * 1.15f, (bg.getAlpha() << 24) | 0xFFFFFF);
        }

        @Override public void setAlpha(int a) { bg.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter cf) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
