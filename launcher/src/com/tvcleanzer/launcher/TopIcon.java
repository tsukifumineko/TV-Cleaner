package com.tvcleanzer.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/**
 * Top-bar button with a glyph (Glyphs: the icon pack and canvas glyphs), the compact twin of
 * a Pill: network in a status colour, the VPN plate, Bluetooth, the TV's settings or the gear.
 * Both sizes use white ink on a translucent capsule for focus. Status colours return on blur.
 */
final class TopIcon extends View {
    static final int WIFI = Glyphs.WIFI, ETHERNET = Glyphs.ETHERNET, VPN = Glyphs.VPN, OFFLINE = Glyphs.OFFLINE,
            TV = Glyphs.TV, BT = Glyphs.BT, BT_OFF = Glyphs.BT_OFF, GEAR = Glyphs.GEAR, VPN_PLATE = Glyphs.VPN_PLATE,
            MEM = Glyphs.MEM, POWER = Glyphs.POWER;

    /** Told when the icon gets or loses the focus (the memory icon shows its numbers then). */
    interface FocusHook { void focused(boolean has); }
    FocusHook hook;
    /** Bluetooth on with nothing connected: a quiet grey. */
    static final int IDLE = 0xFF9CA3AF;
    /** Green: online; orange: no network or no internet; blue: through a VPN. */
    static final int OK = 0xFF4ADE80, BAD = 0xFFFB923C, VPN_COLOR = 0xFF60A5FA, OFF = 0xFFF87171;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean mini;
    private int glyph;
    private int status; // 0 = no status dot

    TopIcon(Context c, int glyph, int status) { this(c, glyph, status, false); }

    TopIcon(Context c, int glyph, int status, boolean mini) {
        super(c);
        Glyphs.init(c);
        this.glyph = glyph;
        this.status = status;
        this.mini = mini;
        setFocusable(true);
        if (android.os.Build.VERSION.SDK_INT >= 26) setDefaultFocusHighlightEnabled(false);
        setClickable(true);
        setOnFocusChangeListener((v, has) -> {
            if (getParent() instanceof HeaderStrip) ((HeaderStrip) getParent()).invalidate();
            invalidate();
            if (hook != null) hook.focused(has);
        });
    }

    @Override public void setSelected(boolean selected) {
        super.setSelected(selected);
        if (getParent() instanceof HeaderStrip) ((HeaderStrip) getParent()).invalidate();
        invalidate();
    }

    void set(int glyph, int status) {
        if (glyph == this.glyph && status == this.status) return;
        this.glyph = glyph;
        this.status = status;
        invalidate();
    }

    int glyph() { return glyph; }
    int status() { return status; }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), cx = w / 2f, cy = h / 2f;
        boolean active = isFocused() || isSelected();
        if (!(getParent() instanceof HeaderStrip) && (active || !mini)) {
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(active ? HeaderStrip.HIGHLIGHT : 0x18FFFFFF);
            c.drawCircle(cx, cy, Math.min(w, h) / 2f, fill);
        }
        int col = status != 0 ? status : (mini ? 0xF2FFFFFF : 0xE6FFFFFF);
        if (mini && status == IDLE) col = 0x99FFFFFF;
        float s = Math.min(h, w) * 0.29f;
        Glyphs.drawHeader(c, glyph, cx, cy, s, active ? 0xFFFFFFFF : col, ink, fill);
    }
}
