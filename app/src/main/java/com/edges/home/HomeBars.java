package com.edges.home;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Bottom pill, music strip and the movable left panel. */
final class HomeBars {

    interface Callbacks {
        void onTab(int index);

        void onPlay();

        void onNext();

        void onCloseStrip();

        void onMode(String mode);
    }

    private HomeBars() {
    }

    static final class BottomBar extends LinearLayout {
        private final List<LinearLayout> cells = new ArrayList<>();
        private final String[] names = {"Chats", "Updates", "Communities", "Calls"};

        BottomBar(Context c, Callbacks callbacks) {
            super(c);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER);
            setPadding(Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4));
            setBackground(Tokens.round(c, Tokens.BOTTOM_H / 2f,
                    Tokens.surfaceContainerHigh(), Tokens.outlineVariant()));

            for (int i = 0; i < names.length; i++) {
                final LinearLayout cell = new LinearLayout(c);
                cell.setOrientation(VERTICAL);
                cell.setGravity(Gravity.CENTER);
                final ImageView icon = new ImageView(c);
                icon.setImageResource(R.drawable.ic_dot);
                cell.addView(icon, Tokens.lp(c, 22, 22, 0, 0, 0, 0));
                final TextView text = Tokens.text(c, names[i], 10, Tokens.onSurfaceVariant());
                cell.addView(text, Tokens.lp(c, -2, -2, 0, 3, 0, 0));
                final int index = i;
                cell.setOnClickListener(v -> {
                    select(index);
                    callbacks.onTab(index);
                });
                cells.add(cell);
                addView(cell, new LinearLayout.LayoutParams(0, -1, 1f));
            }
            select(0);
        }

        void select(int index) {
            for (int i = 0; i < cells.size(); i++) {
                final LinearLayout cell = cells.get(i);
                final boolean on = i == index;
                cell.setBackground(on ? Tokens.round(getContext(), 24, Tokens.primaryContainer(), 0) : null);
                ((TextView) cell.getChildAt(1)).setTextColor(on ? Tokens.primary() : Tokens.onSurfaceVariant());
                ((ImageView) cell.getChildAt(0)).setColorFilter(on ? Tokens.primary() : Tokens.onSurfaceVariant());
            }
        }
    }

    static final class Strip extends LinearLayout {
        void paint() {
            setBackground(Tokens.round(getContext(), Tokens.SHAPE_SM,
                    Tokens.surfaceContainerHigh(), Tokens.outlineVariant()));
        }

        Strip(Context c, Callbacks callbacks) {
            super(c);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(Tokens.dp(c, 8), Tokens.dp(c, 8), Tokens.dp(c, 8), Tokens.dp(c, 8));
            setBackground(Tokens.round(c, Tokens.SHAPE_SM,
                    Tokens.surfaceContainerHigh(), Tokens.outlineVariant()));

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
