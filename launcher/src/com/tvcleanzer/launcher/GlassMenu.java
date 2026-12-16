package com.tvcleanzer.launcher;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Remote-friendly menu cards shared by the control panel and launcher action lists. */
final class GlassMenu {
    private final Context context;
    private final Dialog dialog;
    private final LinearLayout body;
    private final int gap;
    private View first;

    GlassMenu(Context c) {
        context = c;
        gap = Ui.dp(c, 6);
        dialog = new Dialog(c, android.R.style.Theme_Material_Dialog_NoActionBar);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0));
        window.setDimAmount(.20f);
        ScrollView scroll = new ScrollView(c);
        scroll.setBackground(surface(c));
        scroll.setClipToOutline(true);
        scroll.setVerticalScrollBarEnabled(false);
        body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(gap * 2, gap * 2, gap * 2, gap * 2);
        scroll.addView(body);
        dialog.setContentView(scroll);
    }

    static GradientDrawable surface(Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xEE465365, 0xF0263042, 0xF0202632});
        g.setCornerRadius(Ui.dp(c, 22));
        g.setStroke(Math.max(1, Ui.dp(c, .8f)), 0x35FFFFFF);
        return g;
    }

    static void style(View card, boolean focused) {
        card.setBackground(Ui.round(focused ? 0xFFEBEFF5 : 0x80121A24, Ui.dp(card.getContext(), 13)));
    }

    GlassMenu setTitle(String title) {
        TextView heading = Ui.text(context, 17, 0xFFFFFFFF, "sans-serif-medium");
        heading.setText(title);
        heading.setPadding(gap, gap, gap, gap);
        body.addView(heading);
        return this;
    }

    GlassMenu setItems(String[] labels, DialogInterface.OnClickListener listener) {
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            add(card(-1, labels[i], false, () -> listener.onClick(dialog, index)));
        }
        return this;
    }

    GlassMenu setOnKeyListener(DialogInterface.OnKeyListener listener) {
        dialog.setOnKeyListener(listener);
        return this;
    }

    private View card(int glyph, String name, boolean large, Runnable action) {
        LinearLayout card = new LinearLayout(context);
        card.setGravity(large ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
        if (large) card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(gap * 2, gap, gap * 2, gap);
        card.setMinimumHeight(Ui.dp(context, 44));
        card.setFocusable(true);
        if (android.os.Build.VERSION.SDK_INT >= 26) card.setDefaultFocusHighlightEnabled(false);
        TopIcon symbol = glyph < 0 ? null : new TopIcon(context, glyph, 0, true);
        if (symbol != null) {
            symbol.setFocusable(false);
            symbol.setClickable(false);
            int size = Ui.dp(context, large ? 54 : 31);
            card.addView(symbol, size, size);
        }
        TextView label = Ui.text(context, 14, 0xFFFFFFFF, "sans-serif-medium");
        label.setText(name);
        if (large) label.setGravity(Gravity.CENTER);
        else if (glyph >= 0) label.setPaddingRelative(gap, 0, 0, 0);
        card.addView(label);
        style(card, false);
        card.setOnFocusChangeListener((v, focused) -> {
            style(v, focused);
            int ink = focused ? 0xFF151B24 : 0xFFFFFFFF;
            label.setTextColor(ink);
            if (symbol != null) symbol.set(glyph, ink);
        });
        card.setOnClickListener(v -> {
            dialog.dismiss();
            if (action != null) action.run();
        });
        if (first == null) first = card;
        return card;
    }

    private void add(View row) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        if (body.getChildCount() > 0) lp.topMargin = gap;
        body.addView(row, lp);
    }

    void action(int glyph, String name, Runnable run) {
        add(card(glyph, name, false, run));
    }

    void controls(Runnable power, int glyph, String network, Runnable connect, Runnable bluetooth) {
        LinearLayout row = new LinearLayout(context);
        LinearLayout stack = new LinearLayout(context);
        stack.setOrientation(LinearLayout.VERTICAL);
        View net = card(glyph, network, false, connect);
        stack.addView(net, -1, -2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = gap;
        stack.addView(card(Glyphs.BT, "Bluetooth", false, bluetooth), lp);
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, -1, 1f);
        left.setMarginEnd(gap);
        row.addView(card(Glyphs.POWER, T.t("Питание"), true, power), left);
        row.addView(stack, new LinearLayout.LayoutParams(0, -2, 1.4f));
        add(row);
    }

    GlassMenu cancelButton() {
        add(card(-1, T.t("Отмена"), false, null));
        return this;
    }

    void show() {
        Window w = dialog.getWindow();
        w.setGravity(Gravity.TOP | Gravity.END);
        android.view.WindowManager.LayoutParams p = w.getAttributes();
        p.x = Ui.dp(context, 32);
        p.y = Ui.dp(context, 78);
        p.width = Math.min(Ui.dp(context, 340), context.getResources().getDisplayMetrics().widthPixels - 2 * p.x);
        body.measure(View.MeasureSpec.makeMeasureSpec(p.width, View.MeasureSpec.EXACTLY), 0);
        p.height = Math.min(body.getMeasuredHeight(), context.getResources().getDisplayMetrics().heightPixels - p.y - gap * 3);
        w.setAttributes(p);
        dialog.show();
        if (first != null) first.requestFocus();
    }
}
