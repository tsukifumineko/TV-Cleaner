package com.tvcleanzer.launcher;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * 1.46 «Сейчас играет»: a small glass card on the home screen with what plays
 * (music in the background, a podcast, a paused video), its cover from the session, and
 * circular previous / play / next controls. Off by default; needs the notification listener
 * the phone allows (NowPlayingListener).
 */
final class NowPlaying extends LinearLayout {
    private static final int PREVIOUS = 0, PLAY_PAUSE = 1, NEXT = 2;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ImageView art;
    private final TextView title, sub;
    private final TransportButton playBtn;
    private MediaSessionManager msm;
    private MediaController ctl;
    private MediaSessionManager.OnActiveSessionsChangedListener sessions;
    private final MediaController.Callback cb = new MediaController.Callback() {
        @Override public void onPlaybackStateChanged(PlaybackState s) { show(); }
        @Override public void onMetadataChanged(MediaMetadata m) { show(); }
        @Override public void onSessionDestroyed() { pick(null); }
    };

    /** Has the phone allowed the listener (so the TV's sessions can be seen)? */
    static boolean allowed(Context c) {
        try {
            String s = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
            return s != null && s.contains(c.getPackageName() + "/");
        } catch (Throwable t) {
            return false;
        }
    }

    NowPlaying(Context c) {
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        int p = Ui.dp(c, 10);
        setPadding(p, p, p, p);
        setBackground(liquidGlass(c));
        setElevation(Ui.dp(c, 7));
        setVisibility(GONE);

        // Album art (or the playing app's icon) is clipped to a true circle, with its own fine rim.
        int as = Ui.dp(c, 52);
        FrameLayout cover = new FrameLayout(c);
        art = new ImageView(c);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable clip = new GradientDrawable();
        clip.setShape(GradientDrawable.OVAL);
        clip.setColor(0x33202A38);
        art.setBackground(clip);
        art.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        art.setClipToOutline(true);
        cover.addView(art, new FrameLayout.LayoutParams(as, as));
        View artRim = new View(c);
        artRim.setBackground(circleRim(c, 0x8AFFFFFF));
        artRim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        cover.addView(artRim, new FrameLayout.LayoutParams(as, as));
        addView(cover, new LayoutParams(as, as));

        LinearLayout words = new LinearLayout(c);
        words.setOrientation(VERTICAL);
        words.setGravity(Gravity.CENTER_VERTICAL);
        words.setPadding(Ui.dp(c, 12), 0, Ui.dp(c, 8), 0);
        title = Ui.text(c, 15, 0xFFFFFFFF, "sans-serif-medium");
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setShadowLayer(Ui.dp(c, 4), 0, Ui.dp(c, 1), 0xAA000000);
        sub = Ui.text(c, 13, 0xD9FFFFFF, "sans-serif");
        sub.setSingleLine(true);
        sub.setShadowLayer(Ui.dp(c, 3), 0, Ui.dp(c, 1), 0x88000000);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(title);
        words.addView(sub);
        words.setFocusable(true);
        words.setClickable(true);
        if (android.os.Build.VERSION.SDK_INT >= 26) words.setDefaultFocusHighlightEnabled(false);
        plate(words);
        words.setOnClickListener(v -> openApp());
        addView(words, new LayoutParams(Ui.dp(c, 220), LayoutParams.WRAP_CONTENT));

        addAction(new TransportButton(c, PREVIOUS, KeyEvent.KEYCODE_MEDIA_PREVIOUS,
                T.t("Предыдущий трек")));
        playBtn = new TransportButton(c, PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                T.t("Воспроизвести"));
        addAction(playBtn);
        addAction(new TransportButton(c, NEXT, KeyEvent.KEYCODE_MEDIA_NEXT,
                T.t("Следующий трек")));
    }

    /** Low-opacity white layers let the moving wallpaper show through like liquid glass. */
    private static Drawable liquidGlass(Context c) {
        float radius = Ui.dp(c, 22);
        int inset = Ui.dp(c, 1);
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x38FFFFFF, 0x1EFFFFFF, 0x12FFFFFF});
        base.setCornerRadius(radius);

        GradientDrawable sheen = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x1CFFFFFF, 0x06FFFFFF, 0x00000000});
        sheen.setCornerRadius(radius - inset);

        GradientDrawable edge = new GradientDrawable();
        edge.setColor(0x00000000);
        edge.setCornerRadius(radius - inset);
        edge.setStroke(Math.max(1, Ui.dp(c, 1)), 0x78FFFFFF);

        LayerDrawable glass = new LayerDrawable(new Drawable[]{base, sheen, edge});
        glass.setLayerInset(1, inset, inset, inset, inset);
        glass.setLayerInset(2, inset, inset, inset, inset);
        return glass;
    }

    private static GradientDrawable circleRim(Context c, int color) {
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(0x00000000);
        ring.setStroke(Math.max(1, Ui.dp(c, 1)), color);
        return ring;
    }

    private static GradientDrawable focusPlate(Context c) {
        float radius = Ui.dp(c, 12);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x2AFFFFFF, 0x12FFFFFF});
        g.setCornerRadius(radius);
        g.setStroke(Math.max(1, Ui.dp(c, 1)), 0x8CFFFFFF);
        return g;
    }

    private void addAction(TransportButton action) {
        LayoutParams lp = new LayoutParams(Ui.dp(getContext(), 44), Ui.dp(getContext(), 44));
        lp.leftMargin = Ui.dp(getContext(), 5);
        addView(action, lp);
    }

    private void plate(final View v) {
        v.setOnFocusChangeListener((x, has) -> x.setBackground(has ? focusPlate(getContext()) : null));
    }

    /** An outlined circular transport button with a crisp vector-drawn media symbol. */
    private final class TransportButton extends View {
        private final int action, key;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path icon = new Path();
        private boolean playing;

        TransportButton(Context c, int action, int key, String description) {
            super(c);
            this.action = action;
            this.key = key;
            setFocusable(true);
            setClickable(true);
            setContentDescription(description);
            if (android.os.Build.VERSION.SDK_INT >= 26) setDefaultFocusHighlightEnabled(false);
            setOnClickListener(v -> press(this.key));
            setOnFocusChangeListener((v, has) -> {
                invalidate();
                float scale = has ? 1.08f : 1f;
                v.animate().scaleX(scale).scaleY(scale)
                        .translationZ(has ? Ui.dp(c, 7) : 0)
                        .setInterpolator(new DecelerateInterpolator(1.5f))
                        .setDuration(150).start();
            });
        }

        void setPlaying(boolean value) {
            if (playing == value) return;
            playing = value;
            setContentDescription(T.t(playing ? "Пауза" : "Воспроизвести"));
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float side = Math.min(getWidth(), getHeight());
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float radius = side * 0.5f - Ui.dp(getContext(), 1);
            boolean focused = isFocused();

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(focused ? 0x3AFFFFFF : 0x14FFFFFF);
            canvas.drawCircle(cx, cy, radius, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Ui.dp(getContext(), focused ? 1.7f : 1f));
            paint.setColor(focused ? 0xF0FFFFFF : 0x72FFFFFF);
            canvas.drawCircle(cx, cy, radius, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xF5FFFFFF);
            float s = radius * 0.72f;
            if (action == PREVIOUS) {
                icon.reset();
                icon.moveTo(cx + s * 0.48f, cy - s * 0.74f);
                icon.lineTo(cx - s * 0.38f, cy);
                icon.lineTo(cx + s * 0.48f, cy + s * 0.74f);
                icon.close();
                canvas.drawPath(icon, paint);
                canvas.drawRoundRect(new RectF(cx - s * 0.78f, cy - s * 0.74f,
                        cx - s * 0.58f, cy + s * 0.74f), s * 0.1f, s * 0.1f, paint);
            } else if (action == NEXT) {
                icon.reset();
                icon.moveTo(cx - s * 0.48f, cy - s * 0.74f);
                icon.lineTo(cx + s * 0.38f, cy);
                icon.lineTo(cx - s * 0.48f, cy + s * 0.74f);
                icon.close();
                canvas.drawPath(icon, paint);
                canvas.drawRoundRect(new RectF(cx + s * 0.58f, cy - s * 0.74f,
                        cx + s * 0.78f, cy + s * 0.74f), s * 0.1f, s * 0.1f, paint);
            } else if (playing) {
                canvas.drawRoundRect(new RectF(cx - s * 0.52f, cy - s * 0.72f,
                        cx - s * 0.16f, cy + s * 0.72f), s * 0.12f, s * 0.12f, paint);
                canvas.drawRoundRect(new RectF(cx + s * 0.16f, cy - s * 0.72f,
                        cx + s * 0.52f, cy + s * 0.72f), s * 0.12f, s * 0.12f, paint);
            } else {
                icon.reset();
                icon.moveTo(cx - s * 0.52f, cy - s * 0.78f);
                icon.lineTo(cx + s * 0.72f, cy);
                icon.lineTo(cx - s * 0.52f, cy + s * 0.78f);
                icon.close();
                canvas.drawPath(icon, paint);
            }
        }
    }

    private void press(int key) {
        MediaController c = ctl;
        if (c == null) return;
        try {
            MediaController.TransportControls t = c.getTransportControls();
            if (key == KeyEvent.KEYCODE_MEDIA_NEXT) t.skipToNext();
            else if (key == KeyEvent.KEYCODE_MEDIA_PREVIOUS) t.skipToPrevious();
            else {
                PlaybackState s = c.getPlaybackState();
                if (s != null && s.getState() == PlaybackState.STATE_PLAYING) t.pause(); else t.play();
            }
        } catch (Throwable t) {
            HomeKeyService.log("now playing: " + t);
        }
    }

    private void openApp() {
        MediaController c = ctl;
        if (c == null) return;
        try {
            if (c.getSessionActivity() != null) {
                c.getSessionActivity().send();
                return;
            }
            android.content.pm.PackageManager pm = getContext().getPackageManager();
            Intent i = pm.getLeanbackLaunchIntentForPackage(c.getPackageName());
            if (i == null) i = pm.getLaunchIntentForPackage(c.getPackageName());
            if (i != null) getContext().startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable t) {
            HomeKeyService.log("now playing: " + t);
        }
    }

    /** The home came to the front: follow the TV's sessions. */
    void resume() {
        if (!allowed(getContext())) {
            setVisibility(GONE);
            return;
        }
        try {
            msm = (MediaSessionManager) getContext().getSystemService(Context.MEDIA_SESSION_SERVICE);
            ComponentName me = new ComponentName(getContext(), NowPlayingListener.class);
            sessions = list -> main.post(() -> pick(list));
            msm.addOnActiveSessionsChangedListener(sessions, me, main);
            pick(msm.getActiveSessions(me));
        } catch (Throwable t) {
            HomeKeyService.log("now playing: " + t);
            setVisibility(GONE);
        }
    }

    void pause() {
        try { if (msm != null && sessions != null) msm.removeOnActiveSessionsChangedListener(sessions); } catch (Throwable ignored) {}
        sessions = null;
        if (ctl != null) try { ctl.unregisterCallback(cb); } catch (Throwable ignored) {}
        ctl = null;
    }

    /** The session to show: one that plays, else the first paused one with a title. */
    private void pick(List<MediaController> list) {
        MediaController best = null;
        if (list != null) {
            for (MediaController c : list) {
                if (c.getPackageName().equals(getContext().getPackageName())) continue;
                PlaybackState s = c.getPlaybackState();
                int st = s == null ? 0 : s.getState();
                if (st == PlaybackState.STATE_PLAYING) { best = c; break; }
                if (best == null && st == PlaybackState.STATE_PAUSED && c.getMetadata() != null) best = c;
            }
        }
        if (ctl != null && (best == null || !best.getSessionToken().equals(ctl.getSessionToken()))) {
            try { ctl.unregisterCallback(cb); } catch (Throwable ignored) {}
            ctl = null;
        }
        if (best != null && ctl == null) {
            ctl = best;
            try { ctl.registerCallback(cb, main); } catch (Throwable ignored) {}
        }
        show();
    }

    private void show() {
        MediaController c = ctl;
        MediaMetadata m = c == null ? null : c.getMetadata();
        PlaybackState s = c == null ? null : c.getPlaybackState();
        int st = s == null ? 0 : s.getState();
        CharSequence t = m == null ? null : m.getText(MediaMetadata.METADATA_KEY_TITLE);
        if (c == null || TextUtils.isEmpty(t) || (st != PlaybackState.STATE_PLAYING && st != PlaybackState.STATE_PAUSED
                && st != PlaybackState.STATE_BUFFERING)) {
            if (getVisibility() != GONE) setVisibility(GONE);
            return;
        }
        title.setText(t);
        CharSequence a = m.getText(MediaMetadata.METADATA_KEY_ARTIST);
        if (TextUtils.isEmpty(a)) a = m.getText(MediaMetadata.METADATA_KEY_ALBUM);
        if (TextUtils.isEmpty(a)) a = label(c.getPackageName());
        sub.setText(a);
        Bitmap b = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (b == null) b = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (b == null) b = m.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        if (b != null) {
            art.setImageBitmap(b);
        } else {
            Drawable appIcon = null;
            try { appIcon = getContext().getPackageManager().getApplicationIcon(c.getPackageName()); }
            catch (Throwable ignored) {}
            art.setImageDrawable(appIcon);
        }
        art.setVisibility(art.getDrawable() == null ? GONE : VISIBLE);
        playBtn.setPlaying(st == PlaybackState.STATE_PLAYING);
        setVisibility(VISIBLE);
    }

    private String label(String pkg) {
        try {
            android.content.pm.PackageManager pm = getContext().getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (Throwable t) {
            return pkg;
        }
    }
}
