package com.edges.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Header pills, stories row and folder capsule. */
final class HomeChrome {

    interface Callbacks {
        void onMenu();

        void onStory();

        void onCompose();

        void onFilter(int index);
    }

    private HomeChrome() {
    }

    static final class Header extends FrameLayout {
        private final LinearLayout left;
        private final LinearLayout right;
        private final TextView title;
        private final Star star;

        Header(Context c, Callbacks callbacks) {
            super(c);
            setClipChildren(false);

            left = new LinearLayout(c);
            left.setOrientation(LinearLayout.HORIZONTAL);
            left.setGravity(Gravity.CENTER);
            left.setPadding(Tokens.dp(c, 12), 0, Tokens.dp(c, 14), 0);
            final ImageView menuIcon = new ImageView(c);
            menuIcon.setImageResource(R.drawable.ic_menu);
            menuIcon.setColorFilter(Tokens.onSurface());
            left.addView(menuIcon, Tokens.lp(c, 18, 18, 0, 0, 6, 0));
            final TextView menu = Tokens.text(c, "Menu", 15, Tokens.onSurface());
            menu.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(menu);
            left.setOnClickListener(v -> callbacks.onMenu());
            addView(left, Tokens.frame(c, -2, Tokens.HEADER_H, Gravity.START | Gravity.CENTER_VERTICAL, 12, 0, 0, 0));

            final LinearLayout centre = new LinearLayout(c);
            centre.setGravity(Gravity.CENTER_VERTICAL);
            title = Tokens.text(c, "Chats", 20, Tokens.onSurface());
            title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            centre.addView(title);
            star = new Star(c);
            centre.addView(star, Tokens.lp(c, 14, 14, 6, 0, 0, 0));
            addView(centre, Tokens.frame(c, -2, Tokens.HEADER_H, Gravity.CENTER, 0, 0, 0, 0));

            right = new LinearLayout(c);
            right.setGravity(Gravity.CENTER);
            final ImageView story = new ImageView(c);
            story.setImageResource(R.drawable.ic_story);
            story.setColorFilter(Tokens.onSurface());
            story.setOnClickListener(v -> callbacks.onStory());
            right.addView(story, Tokens.lp(c, 44, Tokens.HEADER_H, 0, 0, 0, 0));
            final ImageView compose = new ImageView(c);
            compose.setImageResource(R.drawable.ic_compose);
            compose.setColorFilter(Tokens.onSurface());
            compose.setOnClickListener(v -> callbacks.onCompose());
            right.addView(compose, Tokens.lp(c, 44, Tokens.HEADER_H, 0, 0, 0, 0));
            addView(right, Tokens.frame(c, -2, Tokens.HEADER_H, Gravity.END | Gravity.CENTER_VERTICAL, 0, 0, 12, 0));

            paint();
        }

        void paint() {
            left.setBackground(Tokens.ripple(Tokens.round(getContext(), Tokens.HEADER_H / 2f,
                    Tokens.surfaceContainerHigh(), Tokens.outlineVariant())));
            right.setBackground(Tokens.ripple(Tokens.round(getContext(), Tokens.HEADER_H / 2f,
                    Tokens.surfaceContainerHigh(), Tokens.outlineVariant())));
            title.setTextColor(Tokens.onSurface());
            star.setColor(Tokens.primary());
        }
    }

    /** Four-point star drawn as a path so it needs no asset. */
    static final class Star extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Star(Context c) {
            super(c);
            paint.setStyle(Paint.Style.FILL);
        }

        void setColor(int color) {
            paint.setColor(color);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final float cx = getWidth() / 2f;
            final float cy = getHeight() / 2f;
            final float outer = Math.min(getWidth(), getHeight()) / 2f;
            final float inner = outer * 0.34f;
            path.reset();
            for (int i = 0; i < 8; i++) {
                final double a = Math.PI / 4 * i - Math.PI / 2;
                final float r = i % 2 == 0 ? outer : inner;
                final float x = cx + (float) Math.cos(a) * r;
                final float y = cy + (float) Math.sin(a) * r;
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.close();
            canvas.drawPath(path, paint);
        }
    }

    static final class Stories extends HorizontalScrollView {
        Stories(Context c, String[] names, int[] colors, boolean[] live, boolean[] mine) {
            super(c);
            setHorizontalScrollBarEnabled(false);
            setClipToPadding(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setPadding(Tokens.dp(c, 16), Tokens.dp(c, 4), Tokens.dp(c, 16), 0);

            final LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < names.length; i++) {
                final LinearLayout item = new LinearLayout(c);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setGravity(Gravity.CENTER_HORIZONTAL);

                final Ring ring = new Ring(c, live[i], mine[i], colors[i]);
                final TextView initial = Tokens.text(c, names[i].substring(0, 1), 20, 0xFF101014);
                initial.setGravity(Gravity.CENTER);
                ring.addView(initial, Tokens.frame(c, 56, 56, Gravity.CENTER, 0, 0, 0, 0));
                item.addView(ring, Tokens.lp(c, 66, 66, 0, 0, 0, 0));

                final TextView name = Tokens.text(c, names[i], 11, Tokens.onSurfaceVariant());
                name.setGravity(Gravity.CENTER);
                item.addView(name, Tokens.lp(c, 74, 18, 0, 6, 0, 0));
                row.addView(item, Tokens.lp(c, 74, Tokens.STORIES_H, 0, 0, 12, 0));
            }
            addView(row);
        }
    }

    /** Avatar ring: accent for unseen, red for live, faint for your own. */
    static final class Ring extends FrameLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean live;
        private final boolean mine;
        private final int color;

        Ring(Context c, boolean live, boolean mine, int color) {
            super(c);
            this.live = live;
            this.mine = mine;
            this.color = color;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Tokens.dp(c, 3));
            final View disc = new View(c);
            disc.setBackground(Tokens.oval(color));
            addView(disc, Tokens.frame(c, 56, 56, Gravity.CENTER, 0, 0, 0, 0));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final float r = Math.min(getWidth(), getHeight()) / 2f - Tokens.dp(getContext(), 2);
            paint.setColor(live ? 0xFFFF4D6D : mine ? Tokens.primary() : Tokens.tertiary());
            paint.setAlpha(mine ? 90 : 255);
            canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, r, paint);
        }

    }

    static final class Filters extends HorizontalScrollView {
        private final List<TextView> labels = new ArrayList<>();
        private int selected;

        Filters(Context c, String[] names, int[] counts, Callbacks callbacks) {
            super(c);
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setPadding(Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4));
            setBackground(Tokens.round(c, Tokens.FILTER_H / 2f,
                    Tokens.surfaceContainer(), Tokens.outlineVariant()));

            final LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int i = 0; i < names.length; i++) {
                final TextView tab = Tokens.text(c, counts[i] > 0 ? names[i] + "  " + counts[i] : names[i],
                        14, Tokens.onSurfaceVariant());
                tab.setGravity(Gravity.CENTER);
                tab.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);
                tab.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                final int index = i;
                tab.setOnClickListener(v -> {
                    select(index);
                    callbacks.onFilter(index);
                });
                labels.add(tab);
                row.addView(tab, Tokens.lp(c, -2, Tokens.FILTER_H - 8, 0, 0, 4, 0));
            }
            addView(row);
            select(0);
        }

        void select(int index) {
            selected = index;
            for (int i = 0; i < labels.size(); i++) {
                final TextView tab = labels.get(i);
                final boolean on = i == index;
                tab.setTextColor(on ? Tokens.onSurface() : Tokens.onSurfaceVariant());
                tab.setBackground(on
                        ? Tokens.ripple(Tokens.round(getContext(), (Tokens.FILTER_H - 8) / 2f,
                        Tokens.surfaceContainerHigh(), 0))
                        : null);
                tab.invalidate();
            }
        }

        void paint() {
            setBackground(Tokens.round(getContext(), Tokens.FILTER_H / 2f,
                    Tokens.surfaceContainer(), Tokens.outlineVariant()));
            select(selected);
        }
    }
}
