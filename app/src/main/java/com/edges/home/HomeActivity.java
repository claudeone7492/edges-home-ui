package com.edges.home;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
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

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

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
    private LinearLayout homeColumn;
    private StatusScreen statusRef;
    private boolean showingStatus;
    private int homeTab = 2;      // Chats
    private int updatesTab = 1;   // Updates
    private int insetTop;
    private int insetBottom;
    private final Runnable repaint = this::repaintChrome;

    private final String[] storyNames = {"My Story", "8Bit Times", "Penelope", "Roberto", "Emma", "Hana"};
    private final int[] storyColors = {0xFFE0507A, 0xFF7A4CFF, 0xFFFFB36B, 0xFFE0507A, 0xFF4AD0FF, 0xFFFF9AD5};
    private final boolean[] storyLive = {false, true, false, false, false, false};
    private final boolean[] storyMine = {true, false, false, false, false, false};

    private final String[] chatNames = {"Saved Messages", "Emma Torreaux", "Roberto", "8Bit Times",
            "Digital Nomads", "Penelope", "James"};
    private final String[] chatPreviews = {"IMG_420.png", "Bob says hi.", "Say hello to Emma.",
            "8Bit Times started a Live Stream", "We just reached 2,500 members! WOO!",
            "Table for four, 2 PM. Be there.", "Check these out!"};
    private final String[] chatTimes = {"Fri", "9:41", "9:41", "9:41", "9:22", "9:12", "8:28"};
    private final int[] chatBadges = {0, 0, 1, 1, 0, 1, 1};
    private final boolean[] chatPinned = {true, true, false, false, false, false, false};
    private final boolean[] chatMuted = {false, false, false, true, true, false, false};
    private final boolean[] chatThreeLine = {false, false, false, false, true, false, false};
    private final boolean[] chatStar = {false, true, false, false, false, false, false};
    private final boolean[] chatRead = {false, true, false, false, false, false, false};
    private final boolean[] chatOnline = {false, true, false, false, false, false, false};
    private final boolean[] chatThumb = {true, false, false, false, false, false, false};
    private final int[] chatRing = {HomeChrome.Avatar.NONE, HomeChrome.Avatar.UNSEEN, HomeChrome.Avatar.UNSEEN,
            HomeChrome.Avatar.LIVE, HomeChrome.Avatar.NONE, HomeChrome.Avatar.UNSEEN, HomeChrome.Avatar.NONE};
    private final String[] chatEmoji = {"", "", "\uD83D\uDD7A", "", "", "\uD83D\uDC8D", ""};
    private final int[] chatColors = {0xFF1D8CF6, 0xFFE0507A, 0xFFE0507A, 0xFF7A4CFF, 0xFF2AB7A0, 0xFFFFB36B, 0xFF7A5CFF};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        root = new FrameLayout(this);
        root.setBackgroundColor(Tokens.surface());

        homeScreen = buildHome();
        statusRef = new StatusScreen(this, this, this::toast, updatesTab);
        statusScreen = statusRef;
        statusScreen.setVisibility(View.GONE);
        root.addView(homeScreen);
        root.addView(statusScreen);

        setContentView(root);
        applyInsets();
        applyBars();
        Tokens.addListener(repaint);
    }

    @Override
    protected void onDestroy() {
        Tokens.removeListener(repaint);
        super.onDestroy();
    }

    /** Dark icons on a light screen, light icons on a dark one. */
    private void applyBars() {
        final boolean light = showingStatus ? !Tokens.UPDATES_DARK : !Tokens.DARK;
        final WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), root);
        controller.setAppearanceLightStatusBars(light);
        controller.setAppearanceLightNavigationBars(light);
    }

    private void applyInsets() {
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            insetTop = insets.getSystemWindowInsetTop();
            insetBottom = insets.getSystemWindowInsetBottom();
            placeChrome();
            return insets;
        });
    }

    private void placeChrome() {
        final int top = insetTop;
        final int bottom = insetBottom;

        // home: content starts under the header pill, ends above the floating bar
        homeColumn.setPadding(0, top + Tokens.dp(this, 8 + Tokens.HEADER_H + 8), 0,
                Tokens.dp(this, 150) + bottom);
        final View header = homeScreen.findViewWithTag("header");
        if (header != null) {
            header.setTranslationY(top);
        }
        for (String tag : new String[]{"bottom", "search", "strip"}) {
            final View view = homeScreen.findViewWithTag(tag);
            if (view != null) {
                view.setTranslationY(-bottom);
            }
        }
        final View panel = homeScreen.findViewWithTag("panel");
        if (panel != null) {
            panel.setTranslationY(top);
        }

        statusRef.applyInsets(top, bottom);
    }

    // --------------------------------------------------------------- home

    private FrameLayout buildHome() {
        final FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(Tokens.surface());
        final ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        final LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        homeColumn = column;
        scroll.addView(column);

        final HomeChrome.Stories stories = new HomeChrome.Stories(this, storyNames, storyColors, storyLive, storyMine);
        column.addView(stories, new LinearLayout.LayoutParams(-1, Tokens.dp(this, Tokens.STORIES_H)));

        final LinearLayout filtersHolder = new LinearLayout(this);
        filtersHolder.setPadding(Tokens.dp(this, Tokens.EDGE), Tokens.dp(this, 2), Tokens.dp(this, Tokens.EDGE),
                Tokens.dp(this, 10));
        final HomeChrome.Filters filters = new HomeChrome.Filters(this,
                new String[]{"All", "Groups", "WORK", "Bots"}, new int[]{0, 6, 2, 0}, 2, this);
        filtersHolder.addView(filters, new LinearLayout.LayoutParams(-1, Tokens.dp(this, Tokens.FILTER_H)));
        column.addView(filtersHolder);

        column.addView(pinnedBlock());
        for (int i = 2; i < chatNames.length; i++) {
            column.addView(row(i, Tokens.surface(), i == chatNames.length - 1 ? -1 : Tokens.ROW_INSET));
        }
        screen.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        final HomeChrome.Header header = new HomeChrome.Header(this, this);
        header.setTag("header");
        screen.addView(header, Tokens.frame(this, -1, Tokens.HEADER_H, Gravity.TOP, 0, 8, 0, 0));

        final HomeBars.Strip strip = new HomeBars.Strip(this, this);
        strip.setTag("strip");
        strip.setVisibility(Tokens.SHOW_STRIP ? View.VISIBLE : View.GONE);
        screen.addView(strip, Tokens.frame(this, -1, Tokens.STRIP_H, Gravity.BOTTOM, 12, 0, 12, 90));

        final HomeBars.BottomBar bottom = new HomeBars.BottomBar(this, this);
        bottom.setTag("bottom");
        bottom.select(homeTab);
        screen.addView(bottom, Tokens.frame(this, -1, Tokens.BOTTOM_H, Gravity.BOTTOM,
                Tokens.BAR_EDGE, 0, Tokens.BAR_EDGE + Tokens.SEARCH_FAB + 9, 12));

        final FrameLayout search = new FrameLayout(this);
        search.setTag("search");
        search.setBackground(Tokens.ripple(Tokens.round(this, Tokens.SEARCH_FAB / 2f, Tokens.bar(),
                Tokens.outlineVariant())));
        search.setElevation(Tokens.dp(this, 6));
        final ImageView searchIcon = new ImageView(this);
        searchIcon.setImageResource(R.drawable.ic_search);
        searchIcon.setColorFilter(Tokens.onSurface());
        search.addView(searchIcon, Tokens.frame(this, 26, 26, Gravity.CENTER, 0, 0, 0, 0));
        search.setOnClickListener(v -> toast("Search"));
        screen.addView(search, Tokens.frame(this, Tokens.SEARCH_FAB, Tokens.SEARCH_FAB,
                Gravity.BOTTOM | Gravity.END, 0, 0, Tokens.BAR_EDGE, 12));

        final HomeBars.LeftPanel panel = new HomeBars.LeftPanel(this, this);
        panel.setTag("panel");
        screen.addView(panel, Tokens.frame(this, -2, -2, Gravity.START | Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
        return screen;
    }

    /** Pinned chats sit on a full-width tinted block that ends in a full-width hairline. */
    private View pinnedBlock() {
        final LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setBackgroundColor(Tokens.pinnedFill());
        block.addView(row(0, Tokens.pinnedFill(), Tokens.ROW_INSET));
        block.addView(row(1, Tokens.pinnedFill(), 0));
        return block;
    }

    /**
     * One chat row. {@code cutout} is the colour behind the avatar (for the badge gap) and
     * {@code dividerInset} the hairline's left inset in dp, or -1 for none.
     */
    private View row(int index, int cutout, int dividerInset) {
        final RowView row = new RowView(this);
        row.setMinimumHeight(Tokens.dp(this, chatThreeLine[index] ? Tokens.ROW_H_THREE : Tokens.ROW_H));
        row.setPadding(Tokens.dp(this, Tokens.EDGE), Tokens.dp(this, 8), Tokens.dp(this, Tokens.EDGE), Tokens.dp(this, 8));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setDivider(dividerInset);

        final boolean saved = index == 0;
        final HomeChrome.Avatar avatar = new HomeChrome.Avatar(this, Tokens.AVATAR, chatColors[index],
                chatRing[index], saved ? "" : chatNames[index].substring(0, 1),
                saved ? R.drawable.ic_bookmark : 0,
                chatOnline[index] ? HomeChrome.Avatar.BADGE_ONLINE : HomeChrome.Avatar.BADGE_NONE, cutout);
        row.addView(avatar, Tokens.lp(this, Tokens.AVATAR, Tokens.AVATAR, 0, 0, 10, 0));

        final LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout nameLine = new LinearLayout(this);
        nameLine.setGravity(Gravity.CENTER_VERTICAL);
        final TextView name = Tokens.text(this, chatNames[index], 17, Tokens.onSurface());
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        nameLine.addView(name);
        if (chatStar[index]) {
            final HomeChrome.Star star = new HomeChrome.Star(this);
            star.setColor(Tokens.primary());
            nameLine.addView(star, Tokens.lp(this, 14, 14, 5, 0, 0, 0));
        }
        if (chatEmoji[index].length() > 0) {
            nameLine.addView(Tokens.text(this, chatEmoji[index], 14, Tokens.onSurface()),
                    Tokens.lp(this, -2, -2, 4, 0, 0, 0));
        }
        if (chatMuted[index]) {
            final ImageView muted = new ImageView(this);
            muted.setImageResource(R.drawable.ic_muted);
            muted.setColorFilter(Tokens.badgeMuted());
            nameLine.addView(muted, Tokens.lp(this, 15, 15, 5, 0, 0, 0));
        }
        texts.addView(nameLine);

        if (chatThreeLine[index]) {
            final TextView sender = Tokens.text(this, "Jennie", 15, Tokens.onSurface());
            texts.addView(sender);
        }
        final LinearLayout previewLine = new LinearLayout(this);
        previewLine.setGravity(Gravity.CENTER_VERTICAL);
        if (chatThumb[index]) {
            final View thumb = new View(this);
            final GradientDrawable art = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFFFFB36B, 0xFFB04BFF});
            art.setCornerRadius(Tokens.dp(this, 3));
            thumb.setBackground(art);
            previewLine.addView(thumb, Tokens.lp(this, 18, 18, 0, 0, 6, 0));
        }
        previewLine.addView(Tokens.text(this, chatPreviews[index], 15, Tokens.onSurfaceVariant()),
                new LinearLayout.LayoutParams(0, -2, 1f));
        texts.addView(previewLine);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        final LinearLayout meta = new LinearLayout(this);
        meta.setOrientation(LinearLayout.VERTICAL);
        meta.setGravity(Gravity.END);
        final LinearLayout timeLine = new LinearLayout(this);
        timeLine.setGravity(Gravity.CENTER_VERTICAL);
        if (chatRead[index]) {
            final ImageView check = new ImageView(this);
            check.setImageResource(R.drawable.ic_check_double);
            check.setColorFilter(Tokens.success());
            timeLine.addView(check, Tokens.lp(this, 17, 17, 0, 0, 3, 0));
        }
        timeLine.addView(Tokens.text(this, chatTimes[index], 13, Tokens.onSurfaceVariant()));
        meta.addView(timeLine);
        if (chatBadges[index] > 0) {
            final TextView badge = Tokens.text(this, String.valueOf(chatBadges[index]), 12, Tokens.LOGO_WHITE);
            badge.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            badge.setGravity(Gravity.CENTER);
            badge.setMinWidth(Tokens.dp(this, 20));
            badge.setPadding(Tokens.dp(this, 5), 0, Tokens.dp(this, 5), 0);
            badge.setBackground(Tokens.round(this, 10, chatMuted[index] ? Tokens.badgeMuted() : Tokens.primary(), 0));
            meta.addView(badge, Tokens.lp(this, -2, 20, 0, 4, 0, 0));
        } else if (chatPinned[index]) {
            final ImageView pin = new ImageView(this);
            pin.setImageResource(R.drawable.ic_pin);
            pin.setColorFilter(Tokens.badgeMuted());
            meta.addView(pin, Tokens.lp(this, 18, 18, 0, 4, 0, 0));
        }
        final LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(-2, -2);
        if (chatThreeLine[index]) {
            metaParams.gravity = Gravity.TOP;
        }
        row.addView(meta, metaParams);
        return row;
    }

    /** A row that draws its own inset hairline, like the reference list. */
    private static final class RowView extends LinearLayout {
        private final Paint hairline = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int inset = -1;

        RowView(android.content.Context c) {
            super(c);
            setOrientation(HORIZONTAL);
            // a ViewGroup without a background skips onDraw unless told otherwise
            setWillNotDraw(false);
            hairline.setColor(Tokens.outlineVariant());
        }

        /** Left inset in dp, or -1 for no divider. */
        void setDivider(int insetDp) {
            this.inset = insetDp;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (inset >= 0) {
                final float thickness = Math.max(1f, Tokens.dp(getContext(), 0.5f));
                final float y = getHeight() - thickness;
                canvas.drawRect(Tokens.dp(getContext(), inset), y, getWidth(), getHeight(), hairline);
            }
        }
    }

    // -------------------------------------------------------------- wiring

    private void switchScreen(boolean status) {
        showingStatus = status;
        homeScreen.setVisibility(status ? View.GONE : View.VISIBLE);
        statusScreen.setVisibility(status ? View.VISIBLE : View.GONE);
        root.setBackgroundColor(status ? Tokens.upSurface() : Tokens.surface());
        applyBars();
    }

    /** Each screen pushes its own seed; the scheme animates there, like the music app does. */
    private void openStatus(boolean status) {
        switchScreen(status);
        Tokens.animateSeed(status ? Tokens.SEED_UPDATES : Tokens.SEED_HOME, 420);
    }

    /** The seed moved: both screens are rebuilt from the tokens so every surface follows it. */
    private void repaintChrome() {
        if (root == null) {
            return;
        }
        root.removeAllViews();
        homeScreen = buildHome();
        statusRef = new StatusScreen(this, this, this::toast, updatesTab);
        statusScreen = statusRef;
        root.addView(homeScreen);
        root.addView(statusScreen);
        homeScreen.setVisibility(showingStatus ? View.GONE : View.VISIBLE);
        statusScreen.setVisibility(showingStatus ? View.VISIBLE : View.GONE);
        root.setBackgroundColor(showingStatus ? Tokens.upSurface() : Tokens.surface());
        placeChrome();
    }

    @Override
    public void onBackPressed() {
        if (showingStatus) {
            updatesTab = 1;
            openStatus(false);
        } else {
            super.onBackPressed();
        }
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
        homeTab = index;
    }

    @Override
    public void onUpdatesTab(int index) {
        updatesTab = index;
        if (index == 0) {
            updatesTab = 1;
            openStatus(false);
            return;
        }
        final int[] seeds = {Tokens.SEED_HOME, Tokens.SEED_UPDATES, Tokens.SEED_COMMUNITIES, Tokens.SEED_CALLS};
        Tokens.animateSeed(seeds[Math.max(0, Math.min(seeds.length - 1, index))], 420);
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
            openStatus(true);
        } else {
            if (showingStatus) {
                openStatus(false);
            }
            toast(mode);
        }
    }
}
