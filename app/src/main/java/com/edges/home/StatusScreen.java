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
import android.widget.ScrollView;
import android.widget.TextView;

/** The Updates page: header, status cards, channels, bottom bar. */
final class StatusScreen extends FrameLayout {

    private final HomeBars.BottomBar bottom;
    private final LinearLayout column;
    private final TextView title;
    private final TextView statusTitle;
    private final TextView channelsTitle;
    private final TextView explore;

    StatusScreen(Context c, HomeBars.Callbacks callbacks) {
        super(c);
        setBackgroundColor(Tokens.surface());

        final ScrollView scroll = new ScrollView(c);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(0, Tokens.dp(c, 56), 0, Tokens.dp(c, 150));
        scroll.addView(column);
        addView(scroll, new LayoutParams(-1, -1));

        title = Tokens.text(c, "Updates", 30, Tokens.onSurface());
        title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        title.setPadding(Tokens.dp(c, 20), Tokens.dp(c, 8), 0, Tokens.dp(c, 8));

        final LinearLayout header = new LinearLayout(c);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Tokens.dp(c, 8), Tokens.dp(c, 4), Tokens.dp(c, 8), 0);
        header.addView(title, Tokens.lp(c, -1, -2, 12, 0, 0, 0));
        header.addView(icon(c, R.drawable.ic_scan, "Scan"), Tokens.lp(c, 44, 44, 0, 0, 0, 0));
        header.addView(icon(c, R.drawable.ic_search, "Search"), Tokens.lp(c, 44, 44, 0, 0, 0, 0));
        header.addView(icon(c, R.drawable.ic_more, "More"), Tokens.lp(c, 44, 44, 0, 0, 0, 0));
        column.addView(header);

        statusTitle = Tokens.text(c, "Status", 22, Tokens.onSurface());
        statusTitle.setPadding(Tokens.dp(c, 20), Tokens.dp(c, 12), 0, Tokens.dp(c, 10));
        column.addView(statusTitle);

        column.addView(statusCards(c));

        final LinearLayout channelsHeader = new LinearLayout(c);
        channelsHeader.setGravity(Gravity.CENTER_VERTICAL);
        channelsHeader.setPadding(Tokens.dp(c, 20), Tokens.dp(c, 22), Tokens.dp(c, 16), Tokens.dp(c, 6));
        channelsTitle = Tokens.text(c, "Channels", 22, Tokens.onSurface());
        channelsHeader.addView(channelsTitle, Tokens.lp(c, -1, -2, 0, 0, 0, 0));
        explore = Tokens.text(c, "Explore  ›", 16, Tokens.primary());
        channelsHeader.addView(explore);
        column.addView(channelsHeader);

        column.addView(channel("Behind Talkies", "Tamil news and talk", "8:20 pm", 66, 0xFF141A17));
        column.addView(channel("Firstpost", "Stat Alert | India endured a ra...", "7:06 pm", 118, 0xFFF4F4F4));
        column.addView(channel("WhatsApp", "How would you say \"let's meet\"?", "28/02/2025", 11, 0xFF25D366));

        final TextView find = Tokens.text(c, "Find channels to follow", 16, Tokens.onSurfaceVariant());
        find.setPadding(Tokens.dp(c, 20), Tokens.dp(c, 26), 0, Tokens.dp(c, 18));
        column.addView(find);

        column.addView(channel("Dainik Jagran", "4.8M followers", "", 0, 0xFFF5C518));

        bottom = new HomeBars.BottomBar(c, callbacks);
        bottom.select(1);
        addView(bottom, Tokens.frame(c, -1, Tokens.BOTTOM_H, Gravity.BOTTOM, 12, 0, 76, 12));
    }

    private ImageView icon(Context c, int res, String description) {
        final ImageView view = new ImageView(c);
        view.setImageResource(res);
        view.setColorFilter(Tokens.onSurface());
        view.setContentDescription(description);
        view.setOnClickListener(v -> { });
        return view;
    }

    private View statusCards(Context c) {
        final HorizontalScrollView scroll = new HorizontalScrollView(c);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(OVER_SCROLL_NEVER);
        scroll.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);

        final LinearLayout row = new LinearLayout(c);
        row.addView(card(c, null, "Add\nstatus", true, false, 0xFF1E2621));
        row.addView(card(c, "Trupti", "Trupti\nMam Gk ...", false, true, 0xFF2B3B33));
        row.addView(card(c, "Tirth", "Tirth\nSanghani", false, true, 0xFF3A2F22));
        row.addView(card(c, "Tejpal", "Tejpal", false, false, 0xFF2A3340));
        row.addView(card(c, "Priya", "Priya", false, false, 0xFF3B2A38));
        scroll.addView(row);
        return scroll;
    }

    private View card(Context c, String initial, String name, boolean add, boolean video, int fill) {
        final FrameLayout card = new FrameLayout(c);
        final GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Tokens.lighten(fill, 0.10f), fill});
        bg.setCornerRadius(Tokens.dp(c, Tokens.SHAPE_SM));
        card.setBackground(bg);

        if (add) {
            final TextView plus = Tokens.text(c, "+", 20, 0xFF101614);
            plus.setGravity(Gravity.CENTER);
            plus.setBackground(Tokens.oval(Tokens.primary()));
            card.addView(plus, Tokens.frame(c, 30, 30, Gravity.START | Gravity.TOP, 10, 10, 0, 0));
        } else {
            final FrameLayout avatar = new FrameLayout(c);
            avatar.setBackground(Tokens.oval(0xFF8A6B57));
            final TextView letter = Tokens.text(c, initial.substring(0, 1), 18, 0xFF101614);
            letter.setGravity(Gravity.CENTER);
            avatar.addView(letter, Tokens.frame(c, -1, -1, Gravity.CENTER, 0, 0, 0, 0));
            card.addView(avatar, Tokens.frame(c, 44, 44, Gravity.START | Gravity.TOP, 10, 10, 0, 0));
            final View ring = new View(c);
            ring.setBackground(Tokens.oval(0x00000000));
            card.addView(ring, Tokens.frame(c, 52, 52, Gravity.START | Gravity.TOP, 6, 6, 0, 0));
        }

        if (video) {
            final ImageView play = new ImageView(c);
            play.setImageResource(R.drawable.ic_play);
            play.setColorFilter(0xFFFFFFFF);
            card.addView(play, Tokens.frame(c, 34, 34, Gravity.CENTER, 0, 0, 0, 0));
        }

        final TextView label = Tokens.text(c, name, 15, 0xFFFFFFFF);
        label.setMaxLines(2);
        label.setShadowLayer(6, 0, 1, 0x99000000);
        card.addView(label, Tokens.frame(c, -1, -2, Gravity.BOTTOM, 12, 0, 12, 12));

        final LinearLayout.LayoutParams params = Tokens.lp(c, 120, 160, 0, 0, 10, 0);
        card.setLayoutParams(params);
        return card;
    }

    private View channel(String name, String preview, String time, int badge, int avatarColor) {
        final LinearLayout holder = new LinearLayout(getContext());
        holder.setPadding(Tokens.dp(getContext(), 20), 0, Tokens.dp(getContext(), 16), 0);
        final LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Tokens.dp(getContext(), 10), 0, Tokens.dp(getContext(), 10));

        final View avatar = new View(getContext());
        avatar.setBackground(Tokens.oval(avatarColor));
        row.addView(avatar, Tokens.lp(getContext(), 52, 52, 0, 0, 16, 0));

        final LinearLayout texts = new LinearLayout(getContext());
        texts.setOrientation(LinearLayout.VERTICAL);
        final TextView nameView = Tokens.text(getContext(), name, 17, Tokens.onSurface());
        texts.addView(nameView);
        final TextView previewView = Tokens.text(getContext(), "  " + preview, 14, Tokens.onSurfaceVariant());
        texts.addView(previewView);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        final LinearLayout meta = new LinearLayout(getContext());
        meta.setOrientation(LinearLayout.VERTICAL);
        meta.setGravity(Gravity.END);
        final TextView timeView = Tokens.text(getContext(), time, 13, Tokens.primary());
        meta.addView(timeView);
        if (badge > 0) {
            final TextView count = Tokens.text(getContext(), String.valueOf(badge), 13, 0xFF0B1410);
            count.setGravity(Gravity.CENTER);
            count.setBackground(Tokens.oval(Tokens.primary()));
            meta.addView(count, Tokens.lp(getContext(), 28, 28, 0, 4, 0, 0));
        }
        row.addView(meta);
        holder.addView(row);
        return holder;
    }

    void paint() {
        setBackgroundColor(Tokens.surface());
        title.setTextColor(Tokens.onSurface());
        statusTitle.setTextColor(Tokens.onSurface());
        channelsTitle.setTextColor(Tokens.onSurface());
        explore.setTextColor(Tokens.primary());
        bottom.select(1);
    }
}
