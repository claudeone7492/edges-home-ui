package com.edges.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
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

/** Header pills, avatars, stories row and folder capsule. */
final class HomeChrome {

    interface Callbacks {
        void onMenu();

        void onStory();

        void onCompose();

        void onFilter(int index);
    }

    private HomeChrome() {
    }

    /** "Edit" pill, centred title with the star, and the two-button capsule. */
    static final class Header extends FrameLayout {
        private final LinearLayout left;
        private final LinearLayout right;
        private final TextView edit;
        private final TextView title;
        private final Star star;
        private final List<ImageView> icons = new ArrayList<>();

        Header(Context c, Callbacks callbacks) {
            super(c);
            setClipChildren(false);

            left = new LinearLayout(c);
            left.setGravity(Gravity.CENTER);
            left.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);
            edit = Tokens.text(c, "Edit", 17, Tokens.onSurface());
            edit.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(edit);
            left.setOnClickListener(v -> callbacks.onMenu());
            addView(left, Tokens.frame(c, -2, Tokens.HEADER_H, Gravity.START | Gravity.CENTER_VERTICAL,
                    Tokens.EDGE, 0, 0, 0));

            final LinearLayout centre = new LinearLayout(c);
            centre.setGravity(Gravity.CENTER_VERTICAL);
            title = Tokens.text(c, "Chats", 17, Tokens.onSurface());
            title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            centre.addView(title);
            star = new Star(c);
            centre.addView(star, Tokens.lp(c, 16, 16, 5, 0, 0, 0));
            addView(centre, Tokens.frame(c, -2, Tokens.HEADER_H, Gravity.CENTER, 0, 0, 0, 0));

            right = new LinearLayout(c);
            right.setGravity(Gravity.CENTER);
            right.addView(button(c, R.drawable.ic_add_circle, v -> callbacks.onStory()),
                    Tokens.lp(c, 44, Tokens.HEADER_H, 0, 0, 0, 0));
            right.addView(button(c, R.drawable.ic_compose_square, v -> callbacks.onCompose()),
                    Tokens.lp(c, 44, Tokens.HEADER_H, 0, 0, 0, 0));
            addView(right, Tokens.frame(c, -2, Tokens.HEADER_H, Gravity.END | Gravity.CENTER_VERTICAL,
                    0, 0, Tokens.EDGE, 0));

            paint();
        }

        private ImageView button(Context c, int icon, View.OnClickListener click) {
            final ImageView view = new ImageView(c);
            view.setImageResource(icon);
            view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            view.setPadding(Tokens.dp(c, 10), Tokens.dp(c, 10), Tokens.dp(c, 10), Tokens.dp(c, 10));
            view.setOnClickListener(click);
            icons.add(view);
            return view;
        }

        void paint() {
            final Context c = getContext();
            left.setBackground(Tokens.ripple(Tokens.round(c, Tokens.HEADER_H / 2f,
                    Tokens.glass(), Tokens.outlineVariant())));
            right.setBackground(Tokens.ripple(Tokens.round(c, Tokens.HEADER_H / 2f,
                    Tokens.glass(), Tokens.outlineVariant())));
            edit.setTextColor(Tokens.onSurface());
            title.setTextColor(Tokens.onSurface());
            star.setColor(Tokens.primary());
            for (ImageView icon : icons) {
                icon.setColorFilter(Tokens.onSurface());
            }
        }
    }

    /** Five-point star drawn as a path so it needs no asset. */
    static final class Star extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Star(Context c) {
            super(c);
            paint.setStyle(Paint.Style.FILL);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(Tokens.dp(c, 1));
        }

        void setColor(int color) {
            paint.setColor(color);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final float cx = getWidth() / 2f;
            final float cy = getHeight() / 2f + getHeight() * 0.03f;
            final float outer = Math.min(getWidth(), getHeight()) / 2f;
            final float inner = outer * 0.46f;
            path.reset();
            for (int i = 0; i < 10; i++) {
                final double a = Math.PI / 5 * i - Math.PI / 2;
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
            paint.setStyle(Paint.Style.FILL_AND_STROKE);
            canvas.drawPath(path, paint);
        }
    }

    /**
     * Round avatar. A story ring (green to blue) for unseen stories, a red ring with a LIVE pill for
     * live ones, an optional online dot or a "+" badge. {@code cutout} is the colour behind the avatar,
     * used for the thin gap around badges.
     */
    static final class Avatar extends FrameLayout {
        static final int NONE = 0;
        static final int UNSEEN = 1;
        static final int LIVE = 2;

        static final int BADGE_NONE = 0;
        static final int BADGE_PLUS = 1;
        static final int BADGE_ONLINE = 2;

        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int state;
        private int solidRing;
        private View plusBackground;
        private ImageView plusIcon;

        Avatar(Context c, int sizeDp, int color, int state, String initial, int icon, int badge, int cutout) {
            super(c);
            this.state = state;
            setWillNotDraw(false);
            setClipChildren(false);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(Tokens.dp(c, 2.2f));

            final int inset = state == NONE ? 0 : Tokens.dp(c, 4.5f);
            final int disc = Tokens.dp(c, sizeDp) - 2 * inset;
            final FrameLayout face = new FrameLayout(c);
            face.setBackground(Tokens.oval(color));
            final int on = Tokens.onColor(color);
            if (icon != 0) {
                final ImageView glyph = new ImageView(c);
                glyph.setImageResource(icon);
                glyph.setColorFilter(Tokens.LOGO_WHITE);
                face.addView(glyph, Tokens.frame(c, Math.round(sizeDp * 0.46f),
                        Math.round(sizeDp * 0.46f), Gravity.CENTER, 0, 0, 0, 0));
            } else if (initial != null && initial.length() > 0) {
                final TextView letter = Tokens.text(c, initial, sizeDp * 0.36f, on);
                letter.setGravity(Gravity.CENTER);
                face.addView(letter, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
            }
            addView(face, new FrameLayout.LayoutParams(disc, disc, Gravity.CENTER));

            if (state == LIVE) {
                final TextView pill = Tokens.text(c, "LIVE", 8, Tokens.LOGO_WHITE);
                pill.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
                pill.setGravity(Gravity.CENTER);
                pill.setIncludeFontPadding(false);
                pill.setBackground(Tokens.round(c, 7, Tokens.live(), cutout));
                addView(pill, Tokens.frame(c, 30, 14, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 0));
            }
            if (badge == BADGE_PLUS) {
                final FrameLayout plus = new FrameLayout(c);
                plusBackground = new View(c);
                plusBackground.setBackground(Tokens.ovalStroke(c, Tokens.primary(), cutout, 2));
                plus.addView(plusBackground, new FrameLayout.LayoutParams(-1, -1));
                plusIcon = new ImageView(c);
                plusIcon.setImageResource(R.drawable.ic_plus);
                plusIcon.setColorFilter(Tokens.onPrimary());
                plus.addView(plusIcon, Tokens.frame(c, 12, 12, Gravity.CENTER, 0, 0, 0, 0));
                addView(plus, Tokens.frame(c, 20, 20, Gravity.BOTTOM | Gravity.END, 0, 0, 0, 0));
            } else if (badge == BADGE_ONLINE) {
                final View dot = new View(c);
                dot.setBackground(Tokens.ovalStroke(c, Tokens.success(), cutout, 2));
                addView(dot, Tokens.frame(c, 15, 15, Gravity.BOTTOM | Gravity.END, 0, 0, 3, 3));
            }
        }

        /** Use one flat colour for the ring instead of the green to blue gradient. */
        void useSolidRing(int color) {
            solidRing = color;
            invalidate();
        }

        /** Recolour the "+" badge, for pages that have their own accent. */
        void setPlusStyle(int fill, int glyph, int cutout) {
            if (plusBackground != null) {
                plusBackground.setBackground(Tokens.ovalStroke(getContext(), fill, cutout, 2));
                plusIcon.setColorFilter(glyph);
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (state == UNSEEN) {
                ring.setShader(new LinearGradient(0, 0, 0, h, Tokens.ringStart(), Tokens.primary(),
                        Shader.TileMode.CLAMP));
            } else if (state == LIVE) {
                ring.setShader(new LinearGradient(0, 0, w, h, Tokens.liveRingStart(), Tokens.liveRingEnd(),
                        Shader.TileMode.CLAMP));
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (state == NONE) {
                return;
            }
            if (solidRing != 0) {
                ring.setShader(null);
                ring.setColor(solidRing);
            }
            final float r = Math.min(getWidth(), getHeight()) / 2f - ring.getStrokeWidth() / 2f;
            canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, r, ring);
        }
    }

    static final class Stories extends HorizontalScrollView {
        Stories(Context c, String[] names, int[] colors, boolean[] live, boolean[] mine) {
            super(c);
            setHorizontalScrollBarEnabled(false);
            setClipToPadding(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setPadding(Tokens.dp(c, 8), Tokens.dp(c, 4), Tokens.dp(c, 8), 0);

            final LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < names.length; i++) {
                final LinearLayout item = new LinearLayout(c);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setGravity(Gravity.CENTER_HORIZONTAL);

                final int state = mine[i] ? Avatar.NONE : live[i] ? Avatar.LIVE : Avatar.UNSEEN;
                final Avatar avatar = new Avatar(c, Tokens.STORY_AVATAR, colors[i], state,
                        names[i].substring(0, 1), 0, mine[i] ? Avatar.BADGE_PLUS : Avatar.BADGE_NONE,
                        Tokens.surface());
                item.addView(avatar, Tokens.lp(c, Tokens.STORY_AVATAR, Tokens.STORY_AVATAR, 0, 0, 0, 0));

                final TextView name = Tokens.text(c, names[i], 11, Tokens.onSurface());
                name.setGravity(Gravity.CENTER);
                item.addView(name, Tokens.lp(c, Tokens.STORY_W, 16, 0, 5, 0, 0));
                row.addView(item, Tokens.lp(c, Tokens.STORY_W, Tokens.STORIES_H - 4, 0, 0, 0, 0));
            }
            addView(row);
        }
    }

    /**
     * The folder capsule: folders are spread across the full width, the selected one sits in its own
     * pill. A counter can follow the label, and one folder can be drawn as a wordmark.
     */
    static final class Filters extends HorizontalScrollView {
        private final List<TextView> labels = new ArrayList<>();
        private final List<LinearLayout> tabs = new ArrayList<>();
        private final int wordmark;

        Filters(Context c, String[] names, int[] counts, int wordmark, Callbacks callbacks) {
            super(c);
            this.wordmark = wordmark;
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setFillViewport(true);
            setPadding(Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4), Tokens.dp(c, 4));
            setBackground(Tokens.round(c, Tokens.FILTER_H / 2f, Tokens.glass(), Tokens.outlineVariant()));

            final LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int i = 0; i < names.length; i++) {
                if (i > 0) {
                    row.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
                }
                final LinearLayout tab = new LinearLayout(c);
                tab.setGravity(Gravity.CENTER);
                tab.setPadding(Tokens.dp(c, 16), 0, Tokens.dp(c, 16), 0);

                final boolean mark = i == wordmark;
                final TextView label = Tokens.text(c, names[i], mark ? 20 : 15, mark ? Tokens.primary() : Tokens.onSurface());
                if (mark) {
                    label.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD_ITALIC));
                    label.setLetterSpacing(0.08f);
                } else {
                    label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                }
                tab.addView(label);
                if (counts[i] > 0) {
                    final TextView badge = Tokens.text(c, String.valueOf(counts[i]), 12, Tokens.LOGO_WHITE);
                    badge.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
                    badge.setGravity(Gravity.CENTER);
                    badge.setMinWidth(Tokens.dp(c, 20));
                    badge.setPadding(Tokens.dp(c, 5), 0, Tokens.dp(c, 5), 0);
                    badge.setBackground(Tokens.round(c, 10, mark ? Tokens.primary() : Tokens.badgeMuted(), 0));
                    tab.addView(badge, Tokens.lp(c, -2, 20, 6, 0, 0, 0));
                }

                final int index = i;
                tab.setOnClickListener(v -> {
                    select(index);
                    callbacks.onFilter(index);
                });
                labels.add(label);
                tabs.add(tab);
                row.addView(tab, Tokens.lp(c, -2, Tokens.FILTER_H - 8, 0, 0, 0, 0));
            }
            addView(row, new FrameLayout.LayoutParams(-1, -1));
            select(0);
        }

        void select(int index) {
            for (int i = 0; i < tabs.size(); i++) {
                final boolean on = i == index;
                final TextView label = labels.get(i);
                if (i != wordmark) {
                    label.setTextColor(on ? Tokens.onSurface() : Tokens.alpha(Tokens.onSurface(), 0.72f));
                }
                tabs.get(i).setBackground(on
                        ? Tokens.round(getContext(), (Tokens.FILTER_H - 8) / 2f, Tokens.segmentSelected(),
                        Tokens.outlineVariant())
                        : null);
            }
        }
    }
}
