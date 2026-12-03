package com.example.basicgrowth;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Small helpers so every screen uses the app's existing dark-green look. */
public final class Ui {
    public static final int BG = 0xFF07110B;
    public static final int CARD = 0xFF0E1E14;
    public static final int STROKE = 0xFF243E2D;
    public static final int ACCENT = 0xFF91C788;
    public static final int TEXT = 0xFFF5F7F5;
    public static final int MUTED = 0xFFA2ADA4;
    public static final int SEL = 0xFF1F4A2B;

    public static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    public static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Ui() {}

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable box(Context c, int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (stroke != 0) g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static TextView text(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(t.getTypeface(), Typeface.BOLD);
        return t;
    }

    public static LinearLayout vbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout hbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = vbox(c);
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        l.setBackground(box(c, CARD, STROKE, 16));
        return l;
    }

    public static LinearLayout.LayoutParams lp(Context c, int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
        return p;
    }

    public static LinearLayout.LayoutParams weight(Context c, float w) {
        return new LinearLayout.LayoutParams(0, WRAP, w);
    }

    public static Button button(Context c, String label) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(BG);
        b.setTextSize(14);
        b.setTypeface(b.getTypeface(), Typeface.BOLD);
        b.setBackground(box(c, ACCENT, 0, 12));
        b.setMinHeight(0);
        b.setMinimumHeight(dp(c, 46));
        return b;
    }

    /** Small outlined button-like label (used for < > Today, close, pickers). */
    public static TextView chip(Context c, String label) {
        TextView t = text(c, label, 13, TEXT, false);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 12), dp(c, 6), dp(c, 12), dp(c, 6));
        t.setBackground(box(c, CARD, STROKE, 8));
        t.setClickable(true);
        return t;
    }

    /** Field that looks like an input and opens a chooser when tapped. */
    public static TextView picker(Context c, String value) {
        TextView t = text(c, value + "  \u25BE", 14, TEXT, false);
        t.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        t.setBackground(box(c, BG, STROKE, 10));
        t.setClickable(true);
        return t;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(STROKE);
        v.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(c, 1)));
        return v;
    }

    /** A vertical scrolling page; the content column is the ScrollView's only child. */
    public static ScrollView scroll(Context c) {
        ScrollView sv = new ScrollView(c);
        sv.setFillViewport(true);
        LinearLayout col = vbox(c);
        int p = dp(c, 16);
        col.setPadding(p, dp(c, 8), p, p);
        sv.addView(col, new FrameLayout.LayoutParams(MATCH, WRAP));
        return sv;
    }

    public static LinearLayout column(ScrollView sv) {
        return (LinearLayout) sv.getChildAt(0);
    }

    /** "Name" + smaller muted second line; name is struck through when done. */
    public static CharSequence itemLabel(String name, String sub, boolean done) {
        SpannableStringBuilder sb = new SpannableStringBuilder(name);
        if (done) sb.setSpan(new StrikethroughSpan(), 0, name.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append("\n");
        int s = sb.length();
        sb.append(sub);
        sb.setSpan(new RelativeSizeSpan(0.8f), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(MUTED), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    public static String subtitle(ScheduleRepo.Item it) {
        return Data.muscleName(it.m) + " \u00B7 " + it.s + " sets \u00D7 " + it.r;
    }

    /** Dialog with a rounded dark card; put content into {@code body}. */
    public static Dialog shell(Context c, LinearLayout body) {
        Dialog d = new Dialog(c);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        body.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 20);
        body.setPadding(p, p, p, p);
        body.setBackground(box(c, CARD, STROKE, 16));
        ScrollView sv = new ScrollView(c);
        sv.addView(body, new FrameLayout.LayoutParams(MATCH, WRAP));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(dp(c, 16), dp(c, 24), dp(c, 16), dp(c, 24));
        wrap.addView(sv, new FrameLayout.LayoutParams(MATCH, WRAP));
        d.setContentView(wrap);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(MATCH, WRAP);
        }
        return d;
    }
}
