package com.edges.home;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * The two screens this project exists for: the chats home and the status page.
 *
 * Switch with the left panel. Everything is drawn from {@link Tokens}, so a fix here is a fix
 * that ports back to the app one to one.
 */
public class HomeActivity extends Activity implements HomeChrome.Callbacks, HomeBars.Callbacks {

    private FrameLayout root;
    private FrameLayout homeScreen;
    private FrameLayout statusScreen;
    private boolean showingStatus;
    private HomeChrome.Header headerRef;
    private HomeChrome.Filters filtersRef;
    private HomeBars.BottomBar bottomRef;
    private HomeBars.Strip stripRef;
    private StatusScreen statusRef;

    private final String[] storyNames = {"You", "8Bit Times", "Penelope", "Roberto", "Emma", "Hana"};
    private final int[] storyColors = {0xFF2AABEE, 0xFF7A4CFF, 0xFF9BE15D, 0xFFFFB36B, 0xFF4AD0FF, 0xFFFF9AD5};
    private final boolean[] storyLive = {false, true, false, false, false, false};
    private final boolean[] storyMine = {true, false, false, false, false, false};

    private final String[] chatNames = {"Saved Messages", "Emma Torreaux", "Roberto", "8Bit Times",
            "Digital Nomads", "Penelope", "James"};
    private final String[] chatPreviews = {"IMG_420.png", "Bob says hi.", "Say hello to Emma.",
            "8Bit Times started a Live Stream", "We just reached 2,500 members! WOO!",
            "Table for four, 2 PM. Be there.", "Check these out!"};
    private final String[] chatTimes = {"Fri", "9:41", "9:41", "9:41", "9:22", "9:12", "8:28"};
    private final int[] chatBadges = {0, 0, 1, 1, 0, 1, 1};
    private final boolean[] chatMuted = {false, false, false, true, true, false, false};
    private final boolean[] chatThreeLine = {false, false, false, false, true, false, false};
    private final int[] chatColors = {0xFF2AABEE, 0xFFE0507A, 0xFF25F4EE, 0xFF7A4CFF, 0xFF00A98F, 0xFFFFB36B, 0xFFFF9AD5};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        root = new FrameLayout(this);
        root.setBackgroundColor(Tokens.surface());

        homeScreen = buildHome();
        statusRef = new StatusScreen(this, this);
        statusScreen = statusRef;
        statusScreen.setVisibility(View.GONE);
        root.addView(homeScreen);
        root.addView(statusScreen);

        setContentView(root);
        applyInsets();
        Tokens.addListener(this::repaintChrome);
    }

    private void applyInsets() {
        final View content = root;
        content.setOnApplyWindowInsetsListener((v, insets) -> {
            final int top = insets.getSystemWindowInsetTop();
            final int bottom = insets.getSystemWindowInsetBottom();
            final View header = homeScreen.findViewWithTag("header");
            if (header != null) {
                header.setTranslationY(top);
            }
            final View bar = homeScreen.findViewWithTag("bottom");
            if (bar != null) {
                bar.setTranslationY(-bottom);
            }
            final View fab = homeScreen.findViewWithTag("search");
            if (fab != null) {
                fab.setTranslationY(-bottom);
            }
            final View strip = homeScreen.findViewWithTag("strip");
            if (strip != null) {
                strip.setTranslationY(-bottom);
            }
            final View panel = homeScreen.findViewWithTag("panel");
            if (panel != null) {
                panel.setTranslationY(top);
            }
            return insets;
        });
    }

    // --------------------------------------------------------------- home

    private FrameLayout buildHome() {
        final FrameLayout screen = new FrameLayout(this);
        final ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        final LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(0, Tokens.dp(this, 100), 0, Tokens.dp(this, 140));
        scroll.addView(column);

        final HomeChrome.Stories stories = new HomeChrome.Stories(this, storyNames, storyColors, storyLive, storyMine);
        column.addView(stories, new LinearLayout.LayoutParams(-1, Tokens.dp(this, Tokens.STORIES_H)));

        final LinearLayout filtersHolder = new LinearLayout(this);
        filtersHolder.setPadding(Tokens.dp(this, 12), 0, Tokens.dp(this, 12), 0);
        final HomeChrome.Filters filters = new HomeChrome.Filters(this,
                new String[]{"All", "Groups", "Work", "Bots"}, new int[]{0, 6, 2, 0}, this);
        filtersRef = filters;
        filtersHolder.addView(filters, new LinearLayout.LayoutParams(-1, Tokens.dp(this, Tokens.FILTER_H)));
        column.addView(filtersHolder);

        column.addView(pinnedBlock());
        for (int i = 2; i < chatNames.length; i++) {
            column.addView(row(i, false, i == chatNames.length - 1));
        }
        screen.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        final HomeChrome.Header header = new HomeChrome.Header(this, this);
        headerRef = header;
        header.setTag("header");
        screen.addView(header, Tokens.frame(this, -1, Tokens.HEADER_H, Gravity.TOP, 0, 48, 0, 0));

        final HomeBars.Strip strip = new HomeBars.Strip(this, this);
        stripRef = strip;
        strip.setTag("strip");
        screen.addView(strip, Tokens.frame(this, -1, Tokens.STRIP_H, Gravity.BOTTOM, 12, 0, 12, 90));

        final HomeBars.BottomBar bottom = new HomeBars.BottomBar(this, this);
        bottomRef = bottom;
        bottom.setTag("bottom");
        screen.addView(bottom, Tokens.frame(this, -1, Tokens.BOTTOM_H, Gravity.BOTTOM, 12, 0, 76, 12));

        final FrameLayout search = new FrameLayout(this);
        search.setTag("search");
        search.setBackground(Tokens.ripple(Tokens.oval(Tokens.surfaceContainerHigh())));
        final ImageView searchIcon = new ImageView(this);
        searchIcon.setImageResource(R.drawable.ic_menu);
        searchIcon.setColorFilter(Tokens.onSurface());
        search.addView(searchIcon, Tokens.frame(this, 22, 22, Gravity.CENTER, 0, 0, 0, 0));
        search.setOnClickListener(v -> toast("Search"));
        screen.addView(search, Tokens.frame(this, Tokens.SEARCH_FAB, Tokens.SEARCH_FAB,
                Gravity.BOTTOM | Gravity.END, 0, 0, 12, 20));

        final HomeBars.LeftPanel panel = new HomeBars.LeftPanel(this, this);
        panel.setTag("panel");
        screen.addView(panel, Tokens.frame(this, -2, -2, Gravity.START | Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
        return screen;
    }

    private View pinnedBlock() {
        final LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setBackground(Tokens.round(this, Tokens.SHAPE_SM, Tokens.surfaceContainer(), Tokens.outlineVariant()));
        final LinearLayout.LayoutParams params = Tokens.lp(this, -1, -2, 8, 8, 8, 4);
        block.setLayoutParams(params);
        block.addView(row(0, true, false));
        block.addView(row(1, true, true));
        final LinearLayout holder = new LinearLayout(this);
        holder.addView(block);
        return holder;
    }

    private View row(int index, boolean pinned, boolean last) {
        final RowView row = new RowView(this);
        row.setMinimumHeight(Tokens.dp(this, chatThreeLine[index] ? Tokens.ROW_H_THREE : Tokens.ROW_H));
        row.setPadding(Tokens.dp(this, 16), Tokens.dp(this, 10), Tokens.dp(this, 16), Tokens.dp(this, 10));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setDivider(!pinned && !last);

        final View avatar = new View(this);
        avatar.setBackground(Tokens.oval(chatColors[index]));
        row.addView(avatar, Tokens.lp(this, 56, 56, 0, 0, 14, 0));

        final LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        final LinearLayout nameLine = new LinearLayout(this);
        nameLine.setGravity(Gravity.CENTER_VERTICAL);
        final TextView name = Tokens.text(this, chatNames[index], 17, Tokens.onSurface());
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        nameLine.addView(name);
        if (chatMuted[index]) {
            final TextView muted = Tokens.text(this, "  muted", 11, Tokens.onSurfaceVariant());
            nameLine.addView(muted);
        }
        texts.addView(nameLine);
        if (chatThreeLine[index]) {
            texts.addView(Tokens.text(this, "Jennie", 15, Tokens.onSurfaceVariant()));
        }
        texts.addView(Tokens.text(this, chatPreviews[index], 15, Tokens.onSurfaceVariant()));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        final LinearLayout meta = new LinearLayout(this);
        meta.setOrientation(LinearLayout.VERTICAL);
        meta.setGravity(Gravity.END);
        meta.addView(Tokens.text(this, chatTimes[index], 12, Tokens.onSurfaceVariant()));
        if (chatBadges[index] > 0) {
            final TextView badge = Tokens.text(this, String.valueOf(chatBadges[index]), 11,
                    chatMuted[index] ? Tokens.onSurfaceVariant() : Tokens.onPrimary());
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(Tokens.oval(chatMuted[index]
                    ? Tokens.surfaceContainerHigh() : Tokens.primary()));
            meta.addView(badge, Tokens.lp(this, 20, 20, 0, 4, 0, 0));
        }
        row.addView(meta);
        return row;
    }

    /** A row that draws its own inset hairline, like the reference list. */
    private static final class RowView extends LinearLayout {
        private final Paint hairline = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean divider;

        RowView(android.content.Context c) {
            super(c);
            setOrientation(HORIZONTAL);
            hairline.setColor(Tokens.outlineVariant());
        }

        void setDivider(boolean divider) {
            this.divider = divider;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (divider) {
                final float y = getHeight() - 1;
                canvas.drawRect(Tokens.dp(getContext(), 86), y, getWidth(), y + 1, hairline);
            }
        }
    }

    // -------------------------------------------------------------- wiring

    private void switchScreen(boolean status) {
        showingStatus = status;
        homeScreen.setVisibility(status ? View.GONE : View.VISIBLE);
        statusScreen.setVisibility(status ? View.VISIBLE : View.GONE);
    }

    private void toast(String text) {
        android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onMenu() {
        toast("Panel");
    }

    @Override
    public void onStory() {
        toast("New story");
    }

    @Override
    public void onCompose() {
        toast("New message");
    }

    @Override
    public void onFilter(int index) {
    }

    @Override
    public void onTab(int index) {
        switchScreen(index == 1);
        final int[] seeds = {0xFF2ECC71, 0xFF22D3A6, 0xFF6E8BFF, 0xFFFFB020};
        Tokens.animateSeed(seeds[Math.max(0, Math.min(seeds.length - 1, index))], 420);
    }

    /** Every surface repaints from the same seed, the way the music app animates its scheme. */
    private void repaintChrome() {
        if (headerRef != null) headerRef.paint();
        if (filtersRef != null) filtersRef.paint();
        if (bottomRef != null) bottomRef.select(1);
        if (stripRef != null) stripRef.paint();
        if (statusRef != null) statusRef.paint();
        if (root != null) root.setBackgroundColor(Tokens.surface());
    }

    @Override
    public void onPlay() {
        toast("Play / pause");
    }

    @Override
    public void onNext() {
        toast("Next");
    }

    @Override
    public void onCloseStrip() {
        toast("Close player");
    }

    @Override
    public void onMode(String mode) {
        if ("Status".equals(mode)) {
            switchScreen(true);
        } else {
            switchScreen(false);
            toast(mode);
        }
    }
}
