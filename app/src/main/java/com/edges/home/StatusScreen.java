package com.edges.home;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * The Updates page: title row, status cards, channels, floating buttons and its own tab bar.
 * Pieces live in {@link UpdatesChrome}; colours come from the {@code up*} tokens, so the page
 * repaints from the seed like everything else (the activity rebuilds it when the seed moves).
 */
final class StatusScreen extends FrameLayout {

    private final LinearLayout column;
    private final HomeBars.UpdatesBar nav;
    private final View fabs;

    StatusScreen(Context c, HomeBars.Callbacks callbacks, UpdatesChrome.Tap tap, int selectedTab) {
        super(c);
        setBackgroundColor(Tokens.upSurface());

        final ScrollView scroll = new ScrollView(c);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);

        column.addView(UpdatesChrome.title(c, tap));

        final TextView status = UpdatesChrome.heading(c, "Status");
        column.addView(status, Tokens.lp(c, -1, -2, 0, 16, 0, 20));
        column.addView(UpdatesChrome.statusCards(c, tap), Tokens.lp(c, -1, Tokens.UP_CARD_H, 0, 0, 0, 0));

        column.addView(UpdatesChrome.channelsHeader(c, tap), Tokens.lp(c, -1, 32, 0, 28, 0, 8));
        column.addView(UpdatesChrome.channelRow(c, UpdatesChrome.LOGO_TALKIES, "Behind Talkies", "8:20 pm",
                "\u0BAE\u0BC7\u0BB2\u0BC1\u0BAE\u0BCD \u0BAA\u0B9F\u0BBF\u0B95\u0BCD\u0B95 : https://tamil.behindtalkies.com",
                R.drawable.ic_link, 66, tap));
        column.addView(UpdatesChrome.channelRow(c, UpdatesChrome.LOGO_FIRSTPOST, "Firstpost", "7:06 pm",
                "Stat Alert | India endured a rainfall deficit this monsoon",
                R.drawable.ic_link, 118, tap));
        column.addView(UpdatesChrome.channelRow(c, UpdatesChrome.LOGO_WHATSAPP, "WhatsApp", "28/02/2025",
                "How would you say \u201Clet\u2019s meet up\u201D in your language?",
                R.drawable.ic_poll, 11, tap));

        column.addView(UpdatesChrome.sectionLabel(c, "Find channels to follow"), Tokens.lp(c, -1, -2, 0, 16, 0, 4));
        column.addView(UpdatesChrome.suggestion(c, UpdatesChrome.LOGO_JAGRAN, "Dainik Jagran", "4.8M followers", tap));

        scroll.addView(column);
        addView(scroll, new LayoutParams(-1, -1));

        nav = new HomeBars.UpdatesBar(c, callbacks);
        nav.select(selectedTab);
        addView(nav, new LayoutParams(-1, -2, Gravity.BOTTOM));

        fabs = UpdatesChrome.fabs(c, tap);
        addView(fabs, Tokens.frame(c, -2, -2, Gravity.BOTTOM | Gravity.END, 0, 0, 16, Tokens.UP_NAV_H + 16));
        applyInsets(0, 0);
    }

    /** Title clears the status bar, the tab bar absorbs the gesture area, the buttons ride above it. */
    void applyInsets(int top, int bottom) {
        column.setPadding(0, top, 0, Tokens.dp(getContext(), Tokens.UP_NAV_H + 160) + bottom);
        nav.setPadding(0, 0, 0, bottom);
        fabs.setTranslationY(-bottom);
    }
}
