package com.tvcleanzer.launcher;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Refract the launcher's blurred banner, without copying the window or blurring its controls. */
final class LiquidGlass extends Drawable {
    private final BannerWash source;
    private final float radius, unit;
    private final int opacity;
    private final boolean light;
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
    private Bitmap edgeMask;
    private Paint backdrop;
    private Bitmap panelImage;
    private Bitmap wallpaper;
    private final Paint frost = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    static LiquidGlass panel(View view, float radius) {
        android.content.Context context = view.getContext();
        LiquidGlass glass = new LiquidGlass(null, radius, Math.max(1, Ui.dp(context, 1)), new Prefs(context));
        view.setBackground(glass);
        return glass;
    }

    static void popup(View view, View behind, float radius) {
        LiquidGlass glass = panel(view, radius);
        // Wait for the popup window's final screen coordinates before sampling.
        view.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                view.getViewTreeObserver().removeOnPreDrawListener(this);
                glass.setBackdrop(Frost.panelBlur(behind, view));
                return true;
            }
        });
    }

    @Override public void getOutline(Outline outline) {
        outline.setRoundRect(getBounds(), radius);
    }

    void setBackdrop(Bitmap image) {
        backdrop = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        if (image == null) {
            backdrop.setColor(light ? 0xF0333231 : 0xF0101420);
        } else {
            backdrop.setShader(new BitmapShader(image, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            panelImage = image;
        }
        invalidateSelf();
    }

    // One cached alpha ramp along the whole perimeter, including the corners.
    // The blurred cutout is rasterized once, independently of the changing banner.
    private Bitmap edge(Rect bounds, float radius) {
        if (edgeMask == null) {
            edgeMask = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ALPHA_8);
            Canvas mask = new Canvas(edgeMask);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            RectF area = new RectF(0, 0, bounds.width(), bounds.height());
            mask.drawRoundRect(area, radius, radius, paint);
            float depth = Math.min(12 * unit, radius * .75f);
            float inset = depth * .32f;
            area.inset(inset, inset);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
            paint.setMaskFilter(new BlurMaskFilter(Math.max(1f, depth * .6f), BlurMaskFilter.Blur.NORMAL));
            mask.drawRoundRect(area, radius - inset, radius - inset, paint);
        }
        return edgeMask;
    }

    LiquidGlass(BannerWash source, float radius, float unit, Prefs prefs) {
        this.source = source;
        this.radius = radius;
        this.unit = unit;
        light = prefs.lightGlass();
        opacity = 100 - prefs.glassTransparency() * 20;
        ColorMatrix color = new ColorMatrix();
        color.setSaturation(light ? .48f : .74f);
        lens.setColorFilter(new ColorMatrixColorFilter(color));
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(unit * (light ? .9f : Ui.EDGE_DP));
        if (source != null) source.track(this);
    }

    @Override protected void onBoundsChange(Rect b) {
        if (b.isEmpty()) return;
        edgeMask = null;
        body.setDither(true);
        body.setShader(new LinearGradient(0, b.top, 0, b.bottom,
                light ? new int[]{0xFF666360, 0xFF494846, 0xFF41403E, 0xFF605F5D}
                      : new int[]{0xF32C2D34, 0xFB101118, 0xFF090A10, 0xFA1A1B24},
                light ? new float[]{0f, Math.min(.17f, 10 * unit / b.height()),
                        1 - Math.min(.17f, 10 * unit / b.height()), 1f}
                      : new float[]{0f, .22f, .83f, 1f}, Shader.TileMode.CLAMP));
        float edge = Math.min(.25f, radius / b.height());
        rim.setDither(true);
        rim.setShader(new LinearGradient(0, b.top, 0, b.bottom,
                light ? new int[]{0x75FFFFFF, 0x28FFFFFF, 0x66101010, 0x66101010, 0x28FFFFFF, 0x80FFFFFF}
                      : new int[]{0x36C7CFDB, 0x12677484, 0x32090D16, 0x32090D16, 0x16586478, 0x30B8C2D3},
                new float[]{0f, edge * .45f, edge, 1 - edge, 1 - edge * .45f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override public void draw(Canvas c) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        float r = Math.min(radius, Math.min(b.width(), b.height()) / 2f);
        rect.set(b);
        if (backdrop != null) {
            if (backdrop.getShader() != null) {
                transform.setScale(b.width() / (float) panelImage.getWidth(), b.height() / (float) panelImage.getHeight());
                transform.postTranslate(b.left, b.top);
                backdrop.getShader().setLocalMatrix(transform);
            }
            c.drawRoundRect(rect, r, r, backdrop);
        }
        if (source != null && getCallback() instanceof View) {
            View host = (View) getCallback();
            host.getLocationInWindow(location);
            int x = location[0], y = location[1];
            source.getLocationInWindow(location);
            Bitmap wall = source.wallpaper();
            if (wall != null) {
                if (wallpaper != wall) {
                    wallpaper = wall;
                    frost.setShader(new BitmapShader(wall, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
                }
                transform.setScale((float) source.getWidth() / wall.getWidth(), (float) source.getHeight() / wall.getHeight());
                transform.postTranslate(location[0] - x, location[1] - y);
                frost.getShader().setLocalMatrix(transform);
                frost.setAlpha(alpha);
                c.drawRoundRect(rect, r, r, frost);
            }
            Bitmap frame = source.frame();
            if (frame != null) drawBanner(c, b, r, host, frame, location[0] - x, location[1] - y);
        }
        drawSurface(c, r);
    }

    private void drawBanner(Canvas c, Rect b, float r, View host, Bitmap frame, int x, int y) {
        if (frame != bitmap) {
            bitmap = frame;
            lens.setShader(new BitmapShader(frame, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        }
        float scale = Math.max((float) source.getWidth() / frame.getWidth(),
                (float) source.getHeight() / frame.getHeight());
        float dx = x + (source.getWidth() - frame.getWidth() * scale) / 2f;
        float dy = y + (source.getHeight() - frame.getHeight() * scale) / 2f;
        // The banner frame is pre-blurred. Cover the entire pane on Canvas TVs too.
        transform.setScale(scale, scale);
        transform.postTranslate(dx, dy);
        lens.getShader().setLocalMatrix(transform);
        lens.setAlpha(Math.round(source.getAlpha() * alpha * .50f));
        c.drawRoundRect(rect, r, r, lens);
        boolean rendered = false;
        if (useShader && c.isHardwareAccelerated()) {
            try {
                if (effect == null) effect = new GlassShader(host.getContext(), unit);
                effect.draw(c, rect, r, lens.getShader(), alpha * opacity / 300);
                rendered = true;
            } catch (RuntimeException unsupported) {
                useShader = false;
                android.util.Log.w("LiquidGlass", "Using Canvas fallback", unsupported);
            }
        }
        if (!rendered) {
            float bend = 16 * unit;
            transform.postScale(1 + bend * 2 / b.width(), 1 + bend * 2 / b.height(),
                    b.exactCenterX(), b.exactCenterY());
            lens.getShader().setLocalMatrix(transform);
            lens.setAlpha((10 + opacity / 6) * alpha / 255);
            c.drawBitmap(edge(b, r), null, rect, lens);
        }
    }

    private void drawSurface(Canvas c, float r) {
        // Keep enough contrast for text over bright artwork at maximum transparency.
        int tint = light ? 98 + opacity * 157 / 100 : source == null ? 92 + opacity * 158 / 100
                : 22 + opacity * 212 / 100;
        body.setAlpha(tint * alpha / 255);
        c.drawRoundRect(rect, r, r, body);
        rect.inset(rim.getStrokeWidth() * .5f, rim.getStrokeWidth() * .5f);
        float inner = Math.max(0, r - rim.getStrokeWidth() * .5f);
        c.drawRoundRect(rect, inner, inner, rim);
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
