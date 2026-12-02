package com.edges.home;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Bottom pill, music strip and the movable left panel. */
final class HomeBars {

    interface Callbacks {
        void onTab(int index);

        void onUpdatesTab(int index);

        void onPlay();

        void onNext();

        void onCloseStrip();

        void onMode(String mode);
    }

    private HomeBars() {
    }

    /** Floating pill: four tabs, the selected one in its own capsule, unread count on Chats. */
    static final class BottomBar extends LinearLayout {
        private final List<LinearLayout> cells = new ArrayList<>();
        private final List<ImageView> icons = new ArrayList<>();
        private final List<TextView> labels = new ArrayList<>();
        private final String[] names = {"Contacts", "Calls", "Chats", "Settings"};
        private final int[] glyphs = {R.drawable.ic_person_circle, R.drawable.ic_phone,
                R.drawable.ic_chats, R.drawable.ic_gear};
        private final int[] counts = {0, 0, 8, 0};

        BottomBar(Context c, Callbacks callbacks) {
            super(c);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER);
            setClipChildren(false);
            setPadding(Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4));
            setBackground(Tokens.round(c, Tokens.BOTTOM_H / 2f, Tokens.bar(), Tokens.outlineVariant()));
            setElevation(Tokens.dp(c, 6));

            for (int i = 0; i < names.length; i++) {
                final LinearLayout cell = new LinearLayout(c);
                cell.setOrientation(VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setClipChildren(false);

                final FrameLayout holder = new FrameLayout(c);
                holder.setClipChildren(false);
                final ImageView icon = new ImageView(c);
                icon.setImageResource(glyphs[i]);
                holder.addView(icon, Tokens.frame(c, 24, 24, Gravity.CENTER, 0, 0, 0, 0));
                if (counts[i] > 0) {
                    final TextView badge = Tokens.text(c, String.valueOf(counts[i]), 11, Tokens.LOGO_WHITE);
                    badge.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
                    badge.setGravity(Gravity.CENTER);
                    badge.setIncludeFontPadding(false);
                    badge.setBackground(Tokens.ovalStroke(c, Tokens.live(), Tokens.bar(), 1.5f));
                    holder.addView(badge, Tokens.frame(c, 19, 19, Gravity.TOP | Gravity.END, 0, -3, 0, 0));
                }
                cell.addView(holder, Tokens.lp(c, 44, 26, 0, 0, 0, 0));

                final TextView text = Tokens.text(c, names[i], 10, Tokens.onSurface());
                text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                cell.addView(text, Tokens.lp(c, -2, -2, 0, 2, 0, 0));

                final int index = i;
                cell.setOnClickListener(v -> {
                    select(index);
                    callbacks.onTab(index);
                });
                cells.add(cell);
                icons.add(icon);
                labels.add(text);
                addView(cell, new LinearLayout.LayoutParams(0, -1, 1f));
            }
            select(2);
        }

        void select(int index) {
            for (int i = 0; i < cells.size(); i++) {
                final boolean on = i == index;
                final int color = on ? Tokens.primary() : Tokens.onSurface();
                cells.get(i).setBackground(on
                        ? Tokens.round(getContext(), (Tokens.BOTTOM_H - 8) / 2f, Tokens.tabSelectedFill(), 0)
                        : null);
                icons.get(i).setColorFilter(color);
                labels.get(i).setTextColor(color);
            }
        }
    }

    /**
     * Updates page tabs: flat bar with a hairline on top, icon over label, the selected icon sits in a
     * green capsule and its label turns bold. Bottom system inset is added by the caller as padding.
     */
    static final class UpdatesBar extends LinearLayout {
        private final List<FrameLayout> pills = new ArrayList<>();
        private final List<ImageView> icons = new ArrayList<>();
        private final List<TextView> labels = new ArrayList<>();
        private final String[] names = {"Chats", "Updates", "Communities", "Calls"};
        private final int[] glyphs = {R.drawable.ic_msg_box, R.drawable.ic_updates,
                R.drawable.ic_communities, R.drawable.ic_phone};

        UpdatesBar(Context c, Callbacks callbacks) {
            super(c);
            setOrientation(VERTICAL);
            setBackgroundColor(Tokens.upSurface());

            final View line = new View(c);
            line.setBackgroundColor(Tokens.upDivider());
            addView(line, new LinearLayout.LayoutParams(-1, Math.max(1, Tokens.dp(c, 0.5f))));

            final LinearLayout row = new LinearLayout(c);
            row.setPadding(Tokens.dp(c, 8), Tokens.dp(c, 12), Tokens.dp(c, 8), 0);
            for (int i = 0; i < names.length; i++) {
                final LinearLayout cell = new LinearLayout(c);
                cell.setOrientation(VERTICAL);
                cell.setGravity(Gravity.CENTER_HORIZONTAL);

                final FrameLayout pill = new FrameLayout(c);
                final ImageView icon = new ImageView(c);
                icon.setImageResource(glyphs[i]);
                pill.addView(icon, Tokens.frame(c, 24, 24, Gravity.CENTER, 0, 0, 0, 0));
                cell.addView(pill, Tokens.lp(c, 66, 32, 0, 0, 0, 0));

                final TextView text = Tokens.text(c, names[i], 12, Tokens.upOn());
                cell.addView(text, Tokens.lp(c, -2, -2, 0, 4, 0, 0));

                final int index = i;
                cell.setOnClickListener(v -> {
                    select(index);
                    callbacks.onUpdatesTab(index);
                });
                pills.add(pill);
                icons.add(icon);
                labels.add(text);
                row.addView(cell, new LinearLayout.LayoutParams(0, -1, 1f));
            }
            addView(row, new LinearLayout.LayoutParams(-1, Tokens.dp(c, Tokens.UP_NAV_H)));
            select(1);
        }

        void select(int index) {
            for (int i = 0; i < pills.size(); i++) {
                final boolean on = i == index;
                pills.get(i).setBackground(on
                        ? Tokens.round(getContext(), 16, Tokens.upIndicator(), 0) : null);
                icons.get(i).setColorFilter(on ? Tokens.upOnIndicator() : Tokens.upOn());
                labels.get(i).setTextColor(Tokens.upOn());
                labels.get(i).setTypeface(Typeface.create("sans-serif", on ? Typeface.BOLD : Typeface.NORMAL));
            }
        }
    }

    static final class Strip extends LinearLayout {
        Strip(Context c, Callbacks callbacks) {
            super(c);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(Tokens.dp(c, 8), Tokens.dp(c, 8), Tokens.dp(c, 8), Tokens.dp(c, 8));
            setBackground(Tokens.round(c, Tokens.SHAPE_SM,
                    Tokens.bar(), Tokens.outlineVariant()));
            setElevation(Tokens.dp(c, 4));

            final android.view.View art = new android.view.View(c);
            art.setBackground(Tokens.round(c, 12, Tokens.primaryContainer(), 0));
            addView(art, Tokens.lp(c, 40, 40, 0, 0, 12, 0));

            final LinearLayout text = new LinearLayout(c);
            text.setOrientation(VERTICAL);
            final TextView song = Tokens.text(c, "Playing now", 14, Tokens.onSurface());
            song.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.addView(song);
            text.addView(Tokens.text(c, "Edges Radio", 12, Tokens.onSurfaceVariant()));
            addView(text, new LinearLayout.LayoutParams(0, -2, 1f));

            final ImageView play = new ImageView(c);
            play.setImageResource(R.drawable.ic_play);
            play.setColorFilter(Tokens.onSurface());
            play.setOnClickListener(v -> callbacks.onPlay());
            addView(play, Tokens.lp(c, 36, 36, 0, 0, 4, 0));

            final ImageView next = new ImageView(c);
            next.setImageResource(R.drawable.ic_next);
            next.setColorFilter(Tokens.onSurface());
            next.setOnClickListener(v -> callbacks.onNext());
            addView(next, Tokens.lp(c, 36, 36, 0, 0, 4, 0));

            final ImageView close = new ImageView(c);
            close.setImageResource(R.drawable.ic_close);
            close.setColorFilter(Tokens.onSurfaceVariant());
            close.setOnClickListener(v -> callbacks.onCloseStrip());
            addView(close, Tokens.lp(c, 36, 36, 0, 0, 0, 0));
        }
    }

    /** Free vertical drag, no clamp to a box, and the touch never leaks to the list. */
    static final class LeftPanel extends LinearLayout {
        private final String[] modes = {"All", "Personal", "Work", "Unread", "Status"};
        private float downRawY;
        private float startY;
        private boolean dragging;
        private final int slop;

        LeftPanel(Context c, Callbacks callbacks) {
            super(c);
            setOrientation(VERTICAL);
            setPadding(Tokens.dp(c, 6), Tokens.dp(c, 6), Tokens.dp(c, 6), Tokens.dp(c, 6));
            setBackground(Tokens.round(c, 26, Tokens.surfaceContainerHigh(), Tokens.outlineVariant()));
            setElevation(Tokens.dp(c, 8));
            slop = ViewConfiguration.get(c).getScaledTouchSlop();

            for (String mode : modes) {
                final TextView item = Tokens.text(c, mode, 13, Tokens.onSurfaceVariant());
                item.setPadding(Tokens.dp(c, 12), 0, Tokens.dp(c, 12), 0);
                item.setGravity(Gravity.CENTER_VERTICAL);
                item.setOnClickListener(v -> callbacks.onMode(mode));
                addView(item, Tokens.lp(c, 72, 40, 0, 0, 0, 4));
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRawY = event.getRawY();
                    startY = getY();
                    dragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    final float dy = event.getRawY() - downRawY;
                    if (!dragging && Math.abs(dy) > slop) {
                        dragging = true;
                    }
                    if (dragging) {
                        final float max = ((android.view.View) getParent()).getHeight() - getHeight();
                        setY(Math.max(0f, Math.min(max, startY + dy)));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    if (!dragging) {
                        performClick();
                    }
                    dragging = false;
                    return true;
                default:
                    return super.onTouchEvent(event);
            }
        }
    }
}
