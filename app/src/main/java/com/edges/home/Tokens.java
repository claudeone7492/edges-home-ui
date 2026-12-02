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

    /** Scheme of the chats home. The reference screenshot is the light scheme. */
    public static boolean DARK = false;

    /** Scheme of the status (Updates) page. The reference screenshot is the dark scheme. */
    public static boolean UPDATES_DARK = true;

    /** The music strip is not part of the reference home; keep it off unless a track is playing. */
    public static boolean SHOW_STRIP = false;

    // seed for the palette; the app takes this from the artwork or the user's theme
    public static final int SEED_HOME = 0xFF1D8CF6;
    public static final int SEED_UPDATES = 0xFF21C063;
    public static final int SEED_COMMUNITIES = 0xFF6E8BFF;
    public static final int SEED_CALLS = 0xFFFFB020;

    public static int seed = SEED_HOME;

    // spacing
    public static final int XS = 4, SM = 8, MD = 16, LG = 24, XL = 32;

    // shape
    public static final int SHAPE_XS = 8, SHAPE_SM = 20, SHAPE_MD = 24, SHAPE_LG = 28, SHAPE_XL = 32;

    // home metrics
    public static final int HEADER_H = 44;
    public static final int STORIES_H = 92;
    public static final int FILTER_H = 40;
    public static final int ROW_H = 76;
    public static final int ROW_H_THREE = ROW_H; // the three-line row is the same height in the reference
    public static final int BOTTOM_H = 64;
    public static final int SEARCH_FAB = BOTTOM_H; // round search button is as tall as the bar
    public static final int STRIP_H = 56;

    // chats home
    public static final int EDGE = 14;            // side inset of header, capsule and rows
    public static final int AVATAR = 58;
    public static final int STORY_AVATAR = 62;
    public static final int STORY_W = 73;
    public static final int ROW_INSET = EDGE + AVATAR + 10; // hairline starts under the text
    public static final int BAR_EDGE = 24;

    // status (Updates) page
    public static final int UP_TITLE_H = 56;
    public static final int UP_CARD_W = 84;
    public static final int UP_CARD_H = 148;
    public static final int UP_CARD_AVATAR = 42;
    public static final int UP_ROW_H = 84;
    public static final int UP_LOGO = 52;
    public static final int UP_NAV_H = 80;
    public static final int UP_FAB = 60;
    public static final int UP_FAB_SMALL = 44;

    private Tokens() {}

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    // Neutral surfaces come from the shared scheme; the accent follows the seed. Each value exists
    // per scheme so the home and the status page can sit in different schemes (see UPDATES_DARK).

    private static int surfaceOf(boolean d) { return d ? 0xFF101010 : 0xFFFFFFFF; }

    private static int containerOf(boolean d) { return d ? 0xFF1A1A1A : 0xFFF2F2F7; }

    private static int containerHighOf(boolean d) { return d ? 0xFF242424 : 0xFFE9E9EE; }

    private static int onSurfaceOf(boolean d) { return d ? 0xFFEFEFEF : 0xFF101010; }

    private static int onVariantOf(boolean d) { return d ? 0xFFA8A8A8 : 0xFF8A8A8E; }

    private static int outlineOf(boolean d) { return d ? 0x1FFFFFFF : 0xFFE0E0E6; }

    private static int primaryOf(boolean d) { return d ? lighten(seed, 0.10f) : seed; }

    private static int onPrimaryOf(boolean d) { return d ? 0xFF06121A : Color.WHITE; }

    private static int primaryContainerOf(boolean d) {
        return d ? blend(seed, 0.20f, surfaceOf(true)) : (seed & 0x00FFFFFF) | 0x1A000000;
    }

    private static int onPrimaryContainerOf(boolean d) { return d ? lighten(seed, 0.55f) : seed; }

    public static int surface() { return surfaceOf(DARK); }

    public static int surfaceContainer() { return containerOf(DARK); }

    public static int surfaceContainerHigh() { return containerHighOf(DARK); }

    public static int onSurface() { return onSurfaceOf(DARK); }

    public static int onSurfaceVariant() { return onVariantOf(DARK); }

    public static int outlineVariant() { return outlineOf(DARK); }

    public static int primary() { return primaryOf(DARK); }

    public static int onPrimary() { return onPrimaryOf(DARK); }

    public static int primaryContainer() { return primaryContainerOf(DARK); }

    public static int onPrimaryContainer() { return onPrimaryContainerOf(DARK); }

    public static int tertiary() { return DARK ? 0xFF7BE0C4 : 0xFF00796B; }

    public static int error() { return DARK ? 0xFFFF6B6B : 0xFFB3261E; }


    // ---- home extras

    /** Glass fill of the header pills and the folder capsule. */
    public static int glass() { return DARK ? 0xF2242424 : 0xFFF1F1F4; }

    /** Floating bottom bar and the round search button. */
    public static int bar() { return DARK ? 0xFF242424 : 0xFFFFFFFF; }

    /** Block behind the pinned chats. */
    public static int pinnedFill() { return DARK ? 0xFF1A1A1A : 0xFFF6F6F8; }

    /** Selected folder inside the capsule. */
    public static int segmentSelected() { return DARK ? 0xFF303030 : 0xFFFFFFFF; }

    /** Selected tab inside the bottom bar. */
    public static int tabSelectedFill() { return DARK ? 0xFF303030 : 0xFFEDEDF1; }

    /** Muted badge, folder counter and pin glyph. */
    public static int badgeMuted() { return DARK ? 0xFF5A5A5A : 0xFFB4B4BA; }

    public static int live() { return 0xFFFF3B30; }

    public static int liveRingStart() { return 0xFFFF3B6B; }

    public static int liveRingEnd() { return 0xFFB04BFF; }

    public static int ringStart() { return 0xFF4CD964; }

    public static int success() { return 0xFF34C759; }

    // ---- status (Updates) page. Own scheme, see UPDATES_DARK.

    public static int upSurface() { return surfaceOf(UPDATES_DARK); }

    public static int upCard() { return containerHighOf(UPDATES_DARK); }

    public static int upFabSmall() { return containerHighOf(UPDATES_DARK); }

    public static int upOn() { return onSurfaceOf(UPDATES_DARK); }

    public static int upMuted() { return onVariantOf(UPDATES_DARK); }

    public static int upAccent() { return primaryOf(UPDATES_DARK); }

    public static int upOnAccent() { return onPrimaryOf(UPDATES_DARK); }

    public static int upIndicator() { return primaryContainerOf(UPDATES_DARK); }

    public static int upOnIndicator() { return onPrimaryContainerOf(UPDATES_DARK); }

    public static int upDivider() { return outlineOf(UPDATES_DARK); }

    public static int upVerified() { return 0xFF2E90FA; }

    // brand marks of the sample channels
    public static final int LOGO_BLACK = 0xFF000000;
    public static final int LOGO_WHITE = 0xFFFFFFFF;
    public static final int LOGO_ORANGE = 0xFFF05A28;
    public static final int LOGO_RED = 0xFFD9232D;
    public static final int LOGO_GREEN = 0xFF25D366;

    /** Black or white, whichever reads better on the given fill. */
    public static int onColor(int bg) {
        final double l = (0.299 * Color.red(bg) + 0.587 * Color.green(bg) + 0.114 * Color.blue(bg)) / 255.0;
        return l > 0.62 ? 0xFF101014 : Color.WHITE;
    }

    public static int alpha(int color, float a) {
        return (Math.round(255 * a) << 24) | (color & 0x00FFFFFF);
    }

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

    public static void removeListener(Runnable listener) {
        listeners.remove(listener);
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

    public static GradientDrawable ovalStroke(Context c, int color, int strokeColor, float strokeDp) {
        final GradientDrawable shape = oval(color);
        shape.setStroke(Math.max(1, dp(c, strokeDp)), strokeColor);
        return shape;
    }

    public static Drawable ripple(Drawable content) {
        return ripple(content, DARK ? 0x1FFFFFFF : 0x14000000);
    }

    public static Drawable ripple(Drawable content, int color) {
        return new RippleDrawable(ColorStateList.valueOf(color), content, null);
    }

    public static android.widget.FrameLayout.LayoutParams frame(Context c, int w, int h,
                                                                int gravity, int l, int t, int r, int b) {
        final android.widget.FrameLayout.LayoutParams p = new android.widget.FrameLayout.LayoutParams(
                w == -1 ? android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                        : w < 0 ? android.widget.FrameLayout.LayoutParams.WRAP_CONTENT : dp(c, w),
                h == -1 ? android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                        : h < 0 ? android.widget.FrameLayout.LayoutParams.WRAP_CONTENT : dp(c, h));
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
