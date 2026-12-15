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
    View favorites;
    View appsHeading;
    View appsPage;
    View firstAppsRow;
    private final Rect headingBounds = new Rect();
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

    @Override public void requestChildFocus(View child, View focused) {
        choosingFocus = isLaidOut() && focused != null;
        super.requestChildFocus(child, focused);
        if (!choosingFocus) return;
        choosingFocus = false;
        focused.getDrawingRect(bounds);
        offsetDescendantRectToMyCoords(focused, bounds);
        int margin = Ui.dp(getContext(), 14);
        bounds.inset(0, -margin);
        int target = inside(focused, favorites) ? 0
                : getScrollY() + super.computeScrollDeltaToGetChildRectOnScreen(bounds);
        if (appsHeading != null && inside(focused, firstAppsRow)) {
            appsHeading.getDrawingRect(headingBounds);
            offsetDescendantRectToMyCoords(appsHeading, headingBounds);
            int top = Math.max(0, headingBounds.top - margin);
            if ((top < getScrollY() || bounds.bottom > getScrollY() + getHeight())
                    && bounds.bottom - top <= getHeight()) target = top;
        }
        // A short grid still has a full viewport of its own. Never settle above its boundary.
        if (appsPage != null && inside(focused, appsPage)) {
            appsPage.getDrawingRect(headingBounds);
            offsetDescendantRectToMyCoords(appsPage, headingBounds);
            if (inside(focused, firstAppsRow) || appsPage.getHeight() <= getHeight()) {
                target = headingBounds.top;
            } else {
                int clearOfStatus = bounds.top - appsPage.getPaddingTop();
                target = Math.max(headingBounds.top, Math.min(target, clearOfStatus));
            }
        }
        if (pan != null) pan.cancel();
        if (!motion || target == getScrollY()) {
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
        if (choosingFocus || (focus != null && inside(focus, favorites))) return 0;
        return super.computeScrollDeltaToGetChildRectOnScreen(rect);
    }

    @Override public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
        View focus = findFocus();
        if (focus != null && inside(focus, favorites)) return false;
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
