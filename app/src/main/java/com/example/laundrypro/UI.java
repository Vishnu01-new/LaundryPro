package com.example.laundrypro;
import androidx.activity.ComponentActivity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
/** Small helpers to build screens in code (no XML layouts needed). */
public class UI {
    public static final int PRIMARY = 0xFF3B82F6, SECONDARY = 0xFF6366F1, SUCCESS = 0xFF10B981,
            WARNING = 0xFFF59E0B, DANGER = 0xFFEF4444, BG = 0xFFF8FAFC, TEXT = 0xFF1F2937,
            GRAY = 0xFF6B7280, LINE = 0xFFD1D5DB, WHITE = Color.WHITE;
    public static final int MATCH = -1, WRAP = -2;
    public static final String RS = "\u20B9";
    public static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }
    public static String rs(double v) {
        return RS + (long) v;
    }
    public static String kg(double w) {
        return w == Math.floor(w) ? String.valueOf((long) w) : String.valueOf(w);
    }
    public static GradientDrawable round(Context c, int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radius));
        return g;
    }
    public static GradientDrawable circle(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }
    public static LinearLayout.LayoutParams lp(Context c, int w, int h, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w < 0 ? w : dp(c, w), h < 0 ? h : dp(c, h));
        p.topMargin = dp(c, top);
        return p;
    }
    /** add child with match-width, wrap-height and a top margin (dp) */
    public static void add(LinearLayout parent, View child, int top) {
        parent.addView(child, lp(parent.getContext(), MATCH, WRAP, top));
    }
    public static TextView text(Context c, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    public static LinearLayout vbox(Context c, int pad) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, pad);
        l.setPadding(p, p, p, p);
        return l;
    }
    public static LinearLayout hbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    public static LinearLayout card(Context c) {
        LinearLayout l = vbox(c, 14);
        l.setBackground(round(c, WHITE, 14));
        return l;
    }
    public static ScrollView scroll(Context c, View child) {
        ScrollView s = new ScrollView(c);
        s.setFillViewport(true);
        s.setBackgroundColor(BG);
        s.addView(child);
        return s;
    }
    public static EditText field(Context c, String hint, int inputType) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setInputType(inputType);
        e.setSingleLine(true);
        GradientDrawable g = round(c, WHITE, 10);
        g.setStroke(dp(c, 1), LINE);
        e.setBackground(g);
        int p = dp(c, 12);
        e.setPadding(p, p, p, p);
        return e;
    }
    public static Button button(Context c, String s, int bg, int fg, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(round(c, bg, 10));
        b.setMinHeight(dp(c, 48));
        b.setOnClickListener(l);
        return b;
    }
    public static Button outline(Context c, String s, View.OnClickListener l) {
        Button b = button(c, s, WHITE, TEXT, l);
        GradientDrawable g = round(c, WHITE, 10);
        g.setStroke(dp(c, 1), LINE);
        b.setBackground(g);
        return b;
    }
    /** rounded label used for filters / quick actions */
    public static TextView pill(Context c, String s, boolean selected, View.OnClickListener l) {
        TextView t = text(c, s, 12, selected ? WHITE : PRIMARY, true);
        t.setGravity(Gravity.CENTER);
        int h = dp(c, 12), v = dp(c, 10);
        t.setPadding(h, v, h, v);
        t.setBackground(round(c, selected ? PRIMARY : 0x1A3B82F6, 20));
        t.setOnClickListener(l);
        return t;
    }
    public static TextView chip(Context c, String status) {
        int color = status.equals("Delivered") ? SUCCESS : status.equals("Cancelled") ? DANGER : WARNING;
        String label = status.equals("Delivered") ? "Completed" : status.equals("Cancelled") ? "Cancelled" :
                "Ongoing";
        TextView t = text(c, label, 11, color, true);
        int h = dp(c, 10), v = dp(c, 3);
        t.setPadding(h, v, h, v);
        t.setBackground(round(c, (color & 0x00FFFFFF) | 0x26000000, 20));
        return t;
    }
    public static View topBar(ComponentActivity a, String title) {
        LinearLayout bar = hbox(a);
        bar.setBackgroundColor(WHITE);
        int p = dp(a, 14);
        bar.setPadding(p, p, p, p);
        TextView back = text(a, "<", 22, TEXT, true);
        back.setPadding(0, 0, dp(a, 16), 0);
        back.setOnClickListener(v -> a.getOnBackPressedDispatcher().onBackPressed());
        bar.addView(back);
        bar.addView(text(a, title, 18, TEXT, true));
        return bar;
    }
    public static void toast(Context c, String m) {
        Toast.makeText(c, m, Toast.LENGTH_SHORT).show();
    }
    public static void socialButtons(LinearLayout parent) {
        Context c = parent.getContext();
        for (String p : new String[]{"Google", "Facebook"}) {
            add(parent, outline(c, "Continue with " + p, v -> toast(c, p + " login coming soon")), 8);
        }
    }
    /** One order row used in My Orders */
    public static View orderCard(Context c, DB.Order o, View.OnClickListener l) {
        LinearLayout card = card(c);
        card.setOnClickListener(l);
        LinearLayout row = hbox(c);
        LinearLayout left = new LinearLayout(c);
        left.setOrientation(LinearLayout.VERTICAL);
        left.addView(text(c, "#" + o.code, 15, TEXT, true));
        left.addView(text(c, o.service + " (" + kg(o.weight) + " kg)", 13, GRAY, false));
        left.addView(text(c, o.createdAt, 12, GRAY, false));
        row.addView(left, new LinearLayout.LayoutParams(0, WRAP, 1f));
        LinearLayout right = new LinearLayout(c);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);
        right.addView(text(c, rs(o.amount), 15, TEXT, true));
        right.addView(chip(c, o.status));
        row.addView(right);
        card.addView(row);
        return card;
    }
}

