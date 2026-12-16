package com.tvcleanzer.launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.ScrollView;

/** Keeps remote focus immediate while the viewport glides to its new row. */
final class ShowcaseScroll extends ScrollView {
    View header;
    View favorites;
    View front;
    android.widget.TextView title;
    android.widget.LinearLayout firstAppsRow;
    private final boolean motion;
    private final Rect bounds = new Rect();
    private ValueAnimator pan;
    private boolean choosingFocus;

    ShowcaseScroll(Context context, boolean motion) {
        super(context);
        this.motion = motion;
    }

    @Override public boolean arrowScroll(int direction) {
        View current = findFocus();
        if (current != null) {
            View next = current.focusSearch(direction);
            if (next != null && next != current && inside(next, this)) {
                return next.requestFocus(direction);
            }
        }
        return super.arrowScroll(direction);
    }

    private static boolean inside(View view, View ancestor) {
        for (ViewParent p = view.getParent(); p != null; p = p.getParent()) {
            if (p == ancestor) return true;
        }
        return false;
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        super.onMeasure(widthSpec, heightSpec);
        if (front == null) return;
        int reserve = getChildAt(0).getPaddingBottom();
        if (firstAppsRow != null) {
            View first = firstAppsRow.getChildAt(0);
            reserve = firstAppsRow.getPaddingTop() + first.getPaddingTop()
                    + Math.round(first.getMeasuredWidth() * 0.09f);
        }
        int height = Math.max(0, getMeasuredHeight() - header.getMeasuredHeight() - reserve);
        if (front.getMinimumHeight() != height) {
            front.setMinimumHeight(height);
            super.onMeasure(widthSpec, heightSpec);
            positioned = false;
        }
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        updateHeader();
        View focused = findFocus();
        if (focused instanceof AppTile && (changed || !positioned)) {
            positioned = true;
            position(focused, false);
        }
    }

    private boolean positioned;

    // Pin the header until the shelf reaches it, then let the shelf push it offscreen.
    private void updateHeader() {
        if (header == null || favorites == null || front == null) return;
        int room = front.getTop() + favorites.getTop() - header.getBottom();
        int pinned = Math.min(getScrollY(), Math.max(0, room));
        header.setTranslationY(pinned);
        float visible = 1f - (getScrollY() - pinned) / (float) Math.max(1, header.getHeight());
        header.setAlpha(Math.max(0f, Math.min(1f, 2f * visible - 1f)));
    }

    @Override protected void onScrollChanged(int x, int y, int oldX, int oldY) {
        super.onScrollChanged(x, y, oldX, oldY);
        updateHeader();
    }

    @Override public void requestChildFocus(View child, View focused) {
        choosingFocus = focused instanceof AppTile;
        super.requestChildFocus(child, focused);
        choosingFocus = false;
        if (focused instanceof AppTile && isLaidOut()) position(focused, motion);
        else if (focused != null && inside(focused, header)) {
            if (pan != null) pan.cancel();
            scrollTo(0, 0);
        }
    }

    private void position(View focused, boolean animate) {
        boolean onShelf = inside(focused, favorites);
        if (title != null) {
            title.animate().cancel();
            float alpha = onShelf ? 1f : 0f;
            if (animate) title.animate().alpha(alpha).setDuration(150).start();
            else title.setAlpha(alpha);
        }
        focused.getDrawingRect(bounds);
        offsetDescendantRectToMyCoords(focused, bounds);
        int margin = getChildAt(0).getPaddingBottom();
        int target = getScrollY();
        if (onShelf) target = 0;
        else if (inside(focused, firstAppsRow)) {
            target = favorites == null ? 0
                    : Math.max(0, firstAppsRow.getBottom() + margin - getHeight());
        } else if (bounds.bottom + margin > target + getHeight()) {
            target = bounds.bottom + margin - getHeight();
        } else if (bounds.top < target) {
            target = bounds.top;
        }
        if (pan != null) pan.cancel();
        if (!animate || target == getScrollY()) {
            scrollTo(0, target);
            return;
        }
        pan = ValueAnimator.ofInt(getScrollY(), target);
        pan.setInterpolator(new DecelerateInterpolator());
        pan.setDuration(240);
        pan.addUpdateListener(a -> scrollTo(0, (int) a.getAnimatedValue()));
        pan.start();
    }

    @Override protected int computeScrollDeltaToGetChildRectOnScreen(Rect rect) {
        View focus = findFocus();
        if (choosingFocus || focus instanceof AppTile) return 0;
        return super.computeScrollDeltaToGetChildRectOnScreen(rect);
    }

    @Override public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
        View focus = findFocus();
        if (focus instanceof AppTile) return false;
        return super.requestChildRectangleOnScreen(child, rectangle, immediate);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && pan != null) pan.cancel();
        return super.dispatchTouchEvent(event);
    }

    @Override protected void onDetachedFromWindow() {
        if (pan != null) pan.cancel();
        super.onDetachedFromWindow();
    }
}
