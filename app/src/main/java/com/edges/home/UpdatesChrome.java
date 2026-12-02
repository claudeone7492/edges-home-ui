package com.edges.home;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Building blocks of the status (Updates) page. Colours come from the {@code up*} tokens. */
final class UpdatesChrome {

    interface Tap {
        void on(String what);
    }

    private UpdatesChrome() {
    }

    private static final String[] CARD_NAMES = {"Trupti Mam Gk Gk", "Tirth Sanghani", "Tejpal", "Bhavik Patel"};
    private static final int[] CARD_COLORS = {0xFF6B5B73, 0xFF8A7A5E, 0xFF4F6B5E, 0xFF5E7A8A};
    private static final int[] AVATAR_COLORS = {0xFFE0507A, 0xFFFFB36B, 0xFFB04BFF, 0xFF4AD0FF};

    // ------------------------------------------------------------ title

    /** "Updates" with QR, search and overflow on the right. */
    static View title(Context c, Tap tap) {
        final LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Tokens.dp(c, 16), 0, 0, 0);

        final TextView title = Tokens.text(c, "Updates", 26, Tokens.upOn());
        row.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(action(c, R.drawable.ic_scan, "Scan", tap), Tokens.lp(c, 48, 48, 0, 0, 0, 0));
        row.addView(action(c, R.drawable.ic_search, "Search", tap), Tokens.lp(c, 48, 48, 0, 0, 0, 0));
        row.addView(action(c, R.drawable.ic_more, "More", tap), Tokens.lp(c, 48, 48, 0, 0, 0, 0));
        row.setLayoutParams(Tokens.lp(c, -1, Tokens.UP_TITLE_H, 0, 0, 0, 0));
        return row;
    }

    private static View action(Context c, int icon, String what, Tap tap) {
        final ImageView view = new ImageView(c);
        view.setImageResource(icon);
        view.setColorFilter(Tokens.upOn());
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        view.setPadding(Tokens.dp(c, 12), Tokens.dp(c, 12), Tokens.dp(c, 12), Tokens.dp(c, 12));
        view.setOnClickListener(v -> tap.on(what));
        return view;
    }

    static TextView heading(Context c, String label) {
        final TextView view = Tokens.text(c, label, 24, Tokens.upOn());
        view.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);
        return view;
    }

    // ----------------------------------------------------------- status

    /** The horizontal row of tall status cards, "Add status" first. */
    static View statusCards(Context c, Tap tap) {
        final HorizontalScrollView scroll = new HorizontalScrollView(c);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        scroll.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);

        final LinearLayout row = new LinearLayout(c);
        row.addView(card(c, "Add\nstatus", 0xFF2AABEE, true, false, tap),
                Tokens.lp(c, Tokens.UP_CARD_W, Tokens.UP_CARD_H, 0, 0, 7, 0));
        for (int i = 0; i < CARD_NAMES.length; i++) {
            row.addView(card(c, CARD_NAMES[i], CARD_COLORS[i], false, i == 1, tap),
                    Tokens.lp(c, Tokens.UP_CARD_W, Tokens.UP_CARD_H, 0, 0, 7, 0));
        }
        scroll.addView(row);
        return scroll;
    }

    private static View card(Context c, String name, int color, boolean mine, boolean video, Tap tap) {
        final FrameLayout card = new FrameLayout(c);
        final int fill;
        if (mine) {
            fill = Tokens.upCard();
            card.setBackground(Tokens.round(c, 20, fill, 0));
        } else {
            fill = color;
            final GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{color, Tokens.blend(0xFF000000, 0.55f, color)});
            shape.setCornerRadius(Tokens.dp(c, 20));
            card.setBackground(shape);
        }
        card.setOnClickListener(v -> tap.on(mine ? "Add status" : name));

        final int avatarColor = mine ? 0xFF8FA3B5 : AVATAR_COLORS[Math.abs(name.hashCode()) % AVATAR_COLORS.length];
        final String initial = mine ? "" : name.substring(0, 1);
        final HomeChrome.Avatar avatar = new HomeChrome.Avatar(c, Tokens.UP_CARD_AVATAR, avatarColor,
                mine ? HomeChrome.Avatar.NONE : HomeChrome.Avatar.UNSEEN, initial, 0,
                mine ? HomeChrome.Avatar.BADGE_PLUS : HomeChrome.Avatar.BADGE_NONE, fill);
        if (mine) {
            avatar.setPlusStyle(Tokens.upAccent(), Tokens.upOnAccent(), fill);
        } else {
            avatar.useSolidRing(Tokens.upAccent());
        }
        card.addView(avatar, Tokens.frame(c, Tokens.UP_CARD_AVATAR, Tokens.UP_CARD_AVATAR,
                Gravity.TOP | Gravity.START, 8, 8, 0, 0));

        if (video) {
            final ImageView play = new ImageView(c);
            play.setImageResource(R.drawable.ic_play);
            play.setColorFilter(Tokens.LOGO_WHITE);
            card.addView(play, Tokens.frame(c, 22, 22, Gravity.CENTER, 0, 0, 0, 0));
        }

        final TextView label = Tokens.text(c, name, 14, Tokens.LOGO_WHITE);
        label.setSingleLine(false);
        label.setMaxLines(2);
        card.addView(label, Tokens.frame(c, -2, -2, Gravity.BOTTOM | Gravity.START, 10, 0, 8, 10));
        return card;
    }

    // --------------------------------------------------------- channels

    /** "Channels" with the green Explore link. */
    static View channelsHeader(Context c, Tap tap) {
        final LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 12), 0);
        row.addView(Tokens.text(c, "Channels", 24, Tokens.upOn()), new LinearLayout.LayoutParams(0, -2, 1f));

        final LinearLayout explore = new LinearLayout(c);
        explore.setGravity(Gravity.CENTER_VERTICAL);
        explore.addView(Tokens.text(c, "Explore", 17, Tokens.upAccent()));
        final ImageView chevron = new ImageView(c);
        chevron.setImageResource(R.drawable.ic_chevron_right);
        chevron.setColorFilter(Tokens.upAccent());
        explore.addView(chevron, Tokens.lp(c, 24, 24, 4, 0, 0, 0));
        explore.setOnClickListener(v -> tap.on("Explore"));
        row.addView(explore);
        return row;
    }

    /** One followed channel: logo, name and time, preview line with its glyph and the unread count. */
    static View channelRow(Context c, int logo, String name, String time, String preview, int glyph,
                           int unread, Tap tap) {
        final LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);
        row.setMinimumHeight(Tokens.dp(c, Tokens.UP_ROW_H));
        row.setBackground(Tokens.ripple(new android.graphics.drawable.ColorDrawable(0), Tokens.alpha(Tokens.upOn(), 0.08f)));
        row.setOnClickListener(v -> tap.on(name));

        row.addView(logo(c, logo), Tokens.lp(c, Tokens.UP_LOGO, Tokens.UP_LOGO, 0, 0, 16, 0));

        final LinearLayout column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Tokens.text(c, name, 17, Tokens.upOn()), new LinearLayout.LayoutParams(0, -2, 1f));
        top.addView(Tokens.text(c, time, 12, unread > 0 ? Tokens.upAccent() : Tokens.upMuted()),
                Tokens.lp(c, -2, -2, 8, 0, 0, 0));
        column.addView(top);

        final LinearLayout bottom = new LinearLayout(c);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        final ImageView icon = new ImageView(c);
        icon.setImageResource(glyph);
        icon.setColorFilter(Tokens.upMuted());
        bottom.addView(icon, Tokens.lp(c, 18, 18, 0, 0, 6, 0));
        bottom.addView(Tokens.text(c, preview, 15, Tokens.upMuted()), new LinearLayout.LayoutParams(0, -2, 1f));
        if (unread > 0) {
            final TextView badge = Tokens.text(c, String.valueOf(unread), 12, Tokens.upOnAccent());
            badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            badge.setGravity(Gravity.CENTER);
            badge.setMinWidth(Tokens.dp(c, 22));
            badge.setPadding(Tokens.dp(c, 6), 0, Tokens.dp(c, 6), 0);
            badge.setBackground(Tokens.round(c, 11, Tokens.upAccent(), 0));
            bottom.addView(badge, Tokens.lp(c, -2, 22, 8, 0, 0, 0));
        }
        column.addView(bottom, Tokens.lp(c, -1, -2, 0, 2, 0, 0));
        row.addView(column, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    /** Grey label above the suggested channels. */
    static View sectionLabel(Context c, String label) {
        final TextView view = Tokens.text(c, label, 16, Tokens.upMuted());
        view.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);
        return view;
    }

    /** A suggested channel: verified tick, follower count and a Follow pill. */
    static View suggestion(Context c, int logo, String name, String followers, Tap tap) {
        final LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);
        row.setMinimumHeight(Tokens.dp(c, Tokens.UP_ROW_H));

        row.addView(logo(c, logo), Tokens.lp(c, Tokens.UP_LOGO, Tokens.UP_LOGO, 0, 0, 16, 0));

        final LinearLayout column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        final LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Tokens.text(c, name, 17, Tokens.upOn()));
        final ImageView tick = new ImageView(c);
        tick.setImageResource(R.drawable.ic_verified);
        tick.setColorFilter(Tokens.upVerified());
        top.addView(tick, Tokens.lp(c, 18, 18, 6, 0, 0, 0));
        column.addView(top);
        column.addView(Tokens.text(c, followers, 15, Tokens.upMuted()));
        row.addView(column, new LinearLayout.LayoutParams(0, -2, 1f));

        final TextView follow = Tokens.text(c, "Follow", 14, Tokens.upAccent());
        follow.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        follow.setGravity(Gravity.CENTER);
        follow.setPadding(Tokens.dp(c, 18), 0, Tokens.dp(c, 18), 0);
        follow.setBackground(Tokens.round(c, 18, Tokens.upIndicator(), 0));
        follow.setOnClickListener(v -> tap.on("Follow " + name));
        row.addView(follow, Tokens.lp(c, -2, 36, 8, 0, 0, 0));
        return row;
    }

    // ------------------------------------------------------------ logos

    static final int LOGO_TALKIES = 0;
    static final int LOGO_FIRSTPOST = 1;
    static final int LOGO_WHATSAPP = 2;
    static final int LOGO_JAGRAN = 3;

    private static View logo(Context c, int kind) {
        final FrameLayout disc = new FrameLayout(c);
        switch (kind) {
            case LOGO_TALKIES: {
                disc.setBackground(Tokens.oval(Tokens.LOGO_BLACK));
                final TextView mark = Tokens.text(c, "BEHIND\nTALKIES", 7.5f, Tokens.LOGO_WHITE);
                mark.setSingleLine(false);
                mark.setGravity(Gravity.CENTER);
                mark.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
                disc.addView(mark, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
                break;
            }
            case LOGO_FIRSTPOST: {
                disc.setBackground(Tokens.oval(Tokens.LOGO_WHITE));
                final TextView mark = Tokens.text(c, "F", 38, Tokens.LOGO_BLACK);
                mark.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
                disc.addView(mark, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
                final View dot = new View(c);
                dot.setBackground(Tokens.oval(Tokens.LOGO_ORANGE));
                disc.addView(dot, Tokens.frame(c, 9, 9, Gravity.BOTTOM | Gravity.END, 0, 0, 11, 11));
                break;
            }
            case LOGO_WHATSAPP: {
                disc.setBackground(Tokens.oval(Tokens.LOGO_GREEN));
                final ImageView glyph = new ImageView(c);
                glyph.setImageResource(R.drawable.ic_chats);
                glyph.setColorFilter(Tokens.LOGO_WHITE);
                disc.addView(glyph, Tokens.frame(c, 30, 30, Gravity.CENTER, 0, 0, 0, 0));
                break;
            }
            default: {
                disc.setBackground(Tokens.oval(Tokens.LOGO_WHITE));
                final TextView mark = Tokens.text(c, "\u091C\u093E\u0917\u0930\u0923", 14, Tokens.LOGO_RED);
                mark.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
                disc.addView(mark, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
                break;
            }
        }
        return disc;
    }

    // ------------------------------------------------------------- FABs

    /** Small pencil button stacked over the large camera button, centred on each other. */
    static View fabs(Context c, Tap tap) {
        final LinearLayout column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);

        column.addView(fab(c, Tokens.UP_FAB_SMALL, 14, Tokens.upFabSmall(), R.drawable.ic_compose,
                        Tokens.upOn(), "Write text status", tap),
                Tokens.lp(c, Tokens.UP_FAB_SMALL, Tokens.UP_FAB_SMALL, 0, 0, 0, 20));
        column.addView(fab(c, Tokens.UP_FAB, 18, Tokens.upAccent(), R.drawable.ic_camera_add,
                        Tokens.upOnAccent(), "Camera", tap),
                Tokens.lp(c, Tokens.UP_FAB, Tokens.UP_FAB, 0, 0, 0, 0));
        return column;
    }

    private static View fab(Context c, int size, float radius, int fill, int icon, int tint, String what, Tap tap) {
        final FrameLayout view = new FrameLayout(c);
        view.setBackground(Tokens.ripple(Tokens.round(c, radius, fill, 0), Tokens.alpha(Tokens.upOn(), 0.14f)));
        view.setElevation(Tokens.dp(c, 6));
        final ImageView glyph = new ImageView(c);
        glyph.setImageResource(icon);
        glyph.setColorFilter(tint);
        view.addView(glyph, Tokens.frame(c, Math.round(size * 0.42f), Math.round(size * 0.42f),
                Gravity.CENTER, 0, 0, 0, 0));
        view.setOnClickListener(v -> tap.on(what));
        return view;
    }
}
