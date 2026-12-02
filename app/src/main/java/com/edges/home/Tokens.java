package com.edges.home;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.util.TypedValue;

/**
 * The single source of shape, spacing, type and colour for the home.
 *
 * Every value here is one the app already uses, so a fix made in this project ports back
 * without translation. Set {@link #DARK} to false to see the light scheme.
 */
public final class Tokens {

    public static boolean DARK = true;

    // seed for the palette; the app takes this from the artwork or the user's theme
    public static int seed = 0xFF2ECC71;

    // spacing
    public static final int XS = 4, SM = 8, MD = 16, LG = 24, XL = 32;

    // shape
    public static final int SHAPE_XS = 8, SHAPE_SM = 20, SHAPE_MD = 24, SHAPE_LG = 28, SHAPE_XL = 32;

    // home metrics
    public static final int HEADER_H = 44;
    public static final int STORIES_H = 92;
    public static final int FILTER_H = 40;
    public static final int ROW_H = 76;
    public static final int ROW_H_THREE = 94;
    public static final int BOTTOM_H = 64;
    public static final int SEARCH_FAB = 52;
    public static final int STRIP_H = 56;

    private Tokens() {}

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    public static int surface() { return DARK ? 0xFF0E1512 : 0xFFFFFFFF; }

    public static int surfaceContainer() { return DARK ? 0xFF161D19 : 0xFFF2F2F7; }

    public static int surfaceContainerHigh() { return DARK ? 0xFF1E2621 : 0xFFE9E9EE; }

    public static int onSurface() { return DARK ? 0xFFE9EFEA : 0xFF0B0B0D; }

    public static int onSurfaceVariant() { return DARK ? 0xFF9AA79F : 0xFF6B7280; }

    public static int outlineVariant() { return DARK ? 0x1FFFFFFF : 0xFFE0E0E6; }

    public static int primary() { return DARK ? lighten(seed, 0.10f) : seed; }

    public static int onPrimary() { return DARK ? 0xFF06121A : Color.WHITE; }

    public static int primaryContainer() { return DARK ? blend(seed, 0.20f, surface()) : 0x1A2ECC71; }

    public static int onPrimaryContainer() { return DARK ? lighten(seed, 0.55f) : seed; }

    public static int tertiary() { return DARK ? 0xFF7BE0C4 : 0xFF00796B; }

    public static int error() { return DARK ? 0xFFFF6B6B : 0xFFB3261E; }

    public static int lighten(int color, float amount) {
        final int r = Math.min(255, Math.round(Color.red(color) + (255 - Color.red(color)) * amount));
        final int g = Math.min(255, Math.round(Color.green(color) + (255 - Color.green(color)) * amount));
        final int b = Math.min(255, Math.round(Color.blue(color) + (255 - Color.blue(color)) * amount));
        return Color.rgb(r, g, b);
    }

    public static int blend(int color, float alpha, int over) {
        final float a = alpha;
        final int r = Math.round(Color.red(color) * a + Color.red(over) * (1 - a));
        final int g = Math.round(Color.green(color) * a + Color.green(over) * (1 - a));
        final int b = Math.round(Color.blue(color) * a + Color.blue(over) * (1 - a));
        return Color.rgb(r, g, b);
    }

    public static GradientDrawable round(Context c, float radiusDp, int color, int strokeColor) {
        final GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(dp(c, radiusDp));
        shape.setColor(color);
        if (strokeColor != 0) {
            shape.setStroke(Math.max(1, dp(c, 1)), strokeColor);
        }
        return shape;
    }

    public static GradientDrawable oval(int color) {
        final GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        return shape;
    }

    private static final java.util.List<Runnable> listeners = new java.util.ArrayList<>();

    public static void addListener(Runnable listener) {
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    private static void notifyChanged() {
        for (int i = 0; i < listeners.size(); i++) listeners.get(i).run();
    }

    /** Metrolist animates its scheme when the source colour changes; the app does the same. */
    public static void animateSeed(int target, long durationMs) {
        final android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofObject(
                new android.animation.ArgbEvaluator(), seed, target);
        animator.setDuration(durationMs);
        animator.addUpdateListener(a -> {
            seed = (int) a.getAnimatedValue();
            notifyChanged();
        });
        animator.start();
    }

    public static Drawable ripple(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(0x1FFFFFFF), content, null);
    }

    public static android.widget.FrameLayout.LayoutParams frame(Context c, int w, int h,
                                                                int gravity, int l, int t, int r, int b) {
        final android.widget.FrameLayout.LayoutParams p = new android.widget.FrameLayout.LayoutParams(
                w < 0 ? android.widget.FrameLayout.LayoutParams.MATCH_PARENT : dp(c, w),
                h < 0 ? android.widget.FrameLayout.LayoutParams.WRAP_CONTENT : dp(c, h));
        p.gravity = gravity;
        p.leftMargin = dp(c, l);
        p.topMargin = dp(c, t);
        p.rightMargin = dp(c, r);
        p.bottomMargin = dp(c, b);
        return p;
    }

    public static android.widget.LinearLayout.LayoutParams lp(Context c, int w, int h,
                                                              int l, int t, int r, int b) {
        final android.widget.LinearLayout.LayoutParams p = new android.widget.LinearLayout.LayoutParams(
                w == -1 ? android.widget.LinearLayout.LayoutParams.MATCH_PARENT
                        : w < 0 ? android.widget.LinearLayout.LayoutParams.WRAP_CONTENT : dp(c, w),
                h == -1 ? android.widget.LinearLayout.LayoutParams.MATCH_PARENT
                        : h < 0 ? android.widget.LinearLayout.LayoutParams.WRAP_CONTENT : dp(c, h));
        p.leftMargin = dp(c, l);
        p.topMargin = dp(c, t);
        p.rightMargin = dp(c, r);
        p.bottomMargin = dp(c, b);
        return p;
    }

    public static android.widget.TextView text(Context c, String s, float sp, int color) {
        final android.widget.TextView v = new android.widget.TextView(c);
        v.setText(s);
        v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, sp);
        v.setTextColor(color);
        v.setSingleLine(true);
        v.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return v;
    }
}
