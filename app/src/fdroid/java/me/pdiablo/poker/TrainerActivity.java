// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public final class TrainerActivity extends Activity {
    private static final int CREAM = 0xffffedcb, GOLD = 0xffffbf37, INK = 0xff241a17,
            MUTED = 0xffd5bba4, PANEL = 0xff382723, RED = 0xffc42f1b, MINT = 0xff82edc4;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int[] QUESTIONS = {R.string.straight, R.string.flush, R.string.trips, R.string.full, R.string.quads};
    private final Random random = new Random();
    private long seed;
    private Deal deal;
    private int answer, right, total;
    private LinearLayout root;
    private ScrollView scroll;
    private boolean wide, light;
    private int text, panel, subdued, accent;
    private static final String LIGHT = "lightTheme";

    private void updatePalette() {
        light = getPreferences(MODE_PRIVATE).getBoolean(LIGHT, false);
        text = light ? INK : CREAM;
        panel = light ? 0xffffe3b2 : PANEL;
        subdued = light ? 0xff694433 : MUTED;
        accent = light ? 0xffa52514 : GOLD;
        scroll.setBackgroundColor(light ? 0xfffff1d2 : INK);
        if (android.os.Build.VERSION.SDK_INT >= 30 && getWindow().getInsetsController() != null) {
            int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            getWindow().getInsetsController().setSystemBarsAppearance(light ? mask : 0, mask);
        }
    }

    private ImageButton themeSwitch() {
        ImageButton toggle = new ImageButton(this);
        toggle.setImageResource(light ? R.drawable.moon : R.drawable.sun);
        toggle.setBackground(box(panel, light ? INK : GOLD, 9));
        toggle.setContentDescription(getString(light ? R.string.dark_theme : R.string.light_theme));
        toggle.setOnClickListener(v -> {
            getPreferences(MODE_PRIVATE).edit().putBoolean(LIGHT, !light).apply();
            render();
        });
        return toggle;
    }

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (saved != null) {
            seed = saved.getLong("seed");
            answer = saved.getInt("answer");
            right = saved.getInt("right");
            total = saved.getInt("total");
        } else {
            seed = random.nextLong();
        }
        deal = new Deal(seed);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(INK);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets edges = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(edges.left, edges.top, edges.right, edges.bottom);
            }
            return insets;
        });
        root = column();
        root.setGravity(Gravity.CENTER);
        scroll.addView(root, MATCH, WRAP);
        setContentView(scroll);
        render();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putLong("seed", seed);
        state.putInt("answer", answer);
        state.putInt("right", right);
        state.putInt("total", total);
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        return l;
    }
    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER);
        return l;
    }
    private void add(LinearLayout parent, View v, int width, int height, float weight, int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height, weight);
        lp.topMargin = dp(top);
        parent.addView(v, lp);
    }
    private GradientDrawable box(int fill, int edge, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(radius));
        d.setColor(fill);
        if (edge != 0) d.setStroke(dp(1.5f), edge);
        return d;
    }
    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        return t;
    }
    private TextView button(String value, int size, int fill, int color, View.OnClickListener action) {
        TextView t = label(value, size, color);
        t.setBackground(box(fill, fill == panel ? subdued : 0, 9));
        t.setPadding(dp(10), dp(8), dp(10), dp(8));
        t.setMinHeight(dp(48));
        t.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
            }
        });
        t.setOnClickListener(action);
        t.setForeground(getDrawable(android.R.drawable.list_selector_background));
        return t;
    }
    private void openOnline() {
        String lang = getResources().getConfiguration().getLocales().get(0).getLanguage();
        String path = Arrays.asList("ru","fr","de","pt","es","zh","ja","ko").contains(lang) ? lang + "/" : "";
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://pdiablo.me/" + path + "poker/"))
                    .addCategory(Intent.CATEGORY_BROWSABLE));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.browser_missing, Toast.LENGTH_LONG).show();
        }
    }

    private void render() {
        root.removeAllViews();
        updatePalette();
        int width = getResources().getConfiguration().screenWidthDp;
        wide = width >= 600 && width > getResources().getConfiguration().screenHeightDp;
        int pad = wide ? 18 : 16;
        root.setPadding(dp(pad), dp(wide ? 10 : 18), dp(pad), dp(wide ? 10 : 18));
        int max = wide ? 920 : 460;
        int limit = width > max + pad * 2 ? dp(max) : MATCH;
        LinearLayout bar = row();
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.mark);
        mark.setScaleX(1.55f);
        mark.setScaleY(1.55f);
        add(bar, mark, dp(36), dp(40), 0, 0);
        TextView name = label("pDiablo", width < 360 ? 19 : 26, text);
        name.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        name.setPadding(dp(6),0,0,0);
        add(bar, name, 0, WRAP, 1, 0);
        add(bar, themeSwitch(), dp(48), dp(48), 0, 0);
        add(bar, new View(this), dp(8), 1, 0, 0);
        TextView online = button(getString(R.string.online), width < 360 ? 14 : 16, GOLD, INK, v -> openOnline());
        online.setContentDescription(getString(R.string.online) + ". " + getString(R.string.open_web));
        online.setMaxWidth(dp(Math.max(104, Math.min(205, width - 210))));
        add(bar, online, WRAP, WRAP, 0, 0);
        add(root, bar, limit, WRAP, 0, 0);

        LinearLayout body = wide ? row() : column();
        LinearLayout table = column(), quiz = column();
        add(body, table, wide ? 0 : MATCH, WRAP, wide ? 1 : 0, 0);
        if (wide) add(body, new View(this), dp(24), 1, 0, 0);
        add(body, quiz, wide ? 0 : MATCH, WRAP, wide ? 1 : 0, wide ? 0 : 20);
        add(root, body, limit, WRAP, 0, wide ? 10 : 25);

        LinearLayout title = row();
        TextView heading = label(getString(R.string.heading), 23, text);
        heading.setGravity(Gravity.START);
        add(title, heading, 0, WRAP, 1, 0);
        TextView score = label(getString(R.string.score, right, total), 15, accent);
        score.setBackground(box(panel, 0, 20));
        score.setPadding(dp(10),dp(6),dp(10),dp(6));
        add(title, score, WRAP, WRAP, 0, 0);
        add(table, title, MATCH, WRAP, 0, 0);

        LinearLayout felt = column();
        felt.setBackground(box(0xffad2a1c, 0xffe59967, 25));
        felt.setPadding(dp(13),dp(13),dp(13),dp(14));
        add(felt, label(getString(deal.cards.length == 5 ? R.string.flop : R.string.turn)
                .toUpperCase(Locale.getDefault()), 14, CREAM), MATCH, WRAP, 0, 0);
        LinearLayout board = row();
        for (int i = 2; i < 7; i++) {
            add(board, new Card(i < deal.cards.length ? deal.cards[i] : -1), 0, dp(wide ? 74 : 89), 1, 0);
        }
        add(felt, board, MATCH, WRAP, 0, 6);
        LinearLayout hand = row();
        add(hand, label(getString(R.string.hand), 17, CREAM), 0, WRAP, 1.65f, 0);
        for (int i = 0; i < 2; i++) {
            View card = new Card(deal.cards[i]);
            card.setRotation(i == 0 ? -5 : 5);
            add(hand, card, 0, dp(wide ? 70 : 83), 1, 0);
        }
        add(hand, new View(this), 0, 1, 0.6f, 0);
        add(felt, hand, MATCH, WRAP, 0, 9);
        add(table, felt, MATCH, WRAP, 0, 12);

        add(quiz, label(getString(QUESTIONS[deal.goal]), wide ? 21 : 24, text), MATCH, WRAP, 0, 0);
        if (answer == 0) {
            TextView hint = label(getString(R.string.hint), 16, subdued);
            hint.setTypeface(Typeface.DEFAULT);
            add(quiz, hint, MATCH, WRAP, 0, 9);
        }
        LinearLayout answers = row();
        for (int value : deal.choices) {
            int fill = answer == 0 ? panel : value == deal.outs.length ? MINT : value == answer ? RED : panel;
            TextView option = button(Integer.toString(value), 26, fill, fill == MINT ? INK : fill == RED ? CREAM : text, v -> {
                if (answer != 0) return;
                answer = value;
                total++;
                if (value == deal.outs.length) right++;
                render();
                scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
            });
            if (answer != 0) { option.setClickable(false); option.setFocusable(false); }
            if (answers.getChildCount() != 0) add(answers, new View(this), dp(9), 1, 0, 0);
            add(answers, option, 0, WRAP, 1, 0);
        }
        add(quiz, answers, MATCH, WRAP, 0, wide ? 10 : 17);
        if (answer != 0) {
            LinearLayout result = row();
            int unseen = 52 - deal.cards.length;
            NumberFormat percent = NumberFormat.getPercentInstance();
            percent.setMaximumFractionDigits(1);
            TextView message = label(getString(answer == deal.outs.length ? R.string.correct : R.string.wrong)
                    + "\n" + getString(R.string.count, deal.outs.length, unseen), 16, text);
            message.setGravity(Gravity.START);
            message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            add(result, message, 0, WRAP, 1, 0);
            add(result, label(percent.format((double) deal.outs.length / unseen), 25, accent), WRAP, WRAP, 0, 0);
            add(quiz, result, MATCH, WRAP, 0, 11);
            LinearLayout outs = row();
            for (int c : deal.outs) add(outs, new Card(c), 0, dp(52), 1, 0);
            add(quiz, outs, MATCH, WRAP, 0, 4);
            add(quiz, button(getString(R.string.next), 19, RED, CREAM, v -> {
                seed = random.nextLong();
                deal = new Deal(seed);
                answer = 0;
                render();
                scroll.post(() -> scroll.scrollTo(0,0));
            }), MATCH, WRAP, 0, 11);
        }
    }

    private final class Card extends View {
        private final int card;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String rank, suit;
        Card(int c) {
            super(TrainerActivity.this);
            card = c;
            rank = c < 0 ? "" : "2 3 4 5 6 7 8 9 10 J Q K A".split(" ")[c % 13];
            suit = c < 0 ? "" : "♠ ♥ ♦ ♣".split(" ")[c / 13];
            if (c >= 0) setContentDescription(rank + " " + getString(R.string.suits).split("\\|")[c / 13]);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        }
        @Override protected void onDraw(Canvas canvas) {
            float w = Math.min(getWidth() - dp(4), (getHeight() - dp(5)) * .72f);
            float h = w / .72f;
            canvas.translate((getWidth() - w) / 2f, (getHeight() - h) / 2f);
            p.setColor(card < 0 ? 0x88ffdeb9 : INK);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1.4f));
            canvas.drawRoundRect(0,0,w,h,w*.10f,w*.10f,p);
            if (card < 0) return;
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xfffff2da);
            canvas.drawRoundRect(0,0,w,h,w*.10f,w*.10f,p);
            p.setColor(card >= 13 && card < 39 ? RED : INK);
            p.setTextSize(w * .54f);
            canvas.drawText(rank, w/2, h*.44f, p);
            p.setTextSize(w * .56f);
            canvas.drawText(suit, w/2, h*.85f, p);
        }
    }
}
