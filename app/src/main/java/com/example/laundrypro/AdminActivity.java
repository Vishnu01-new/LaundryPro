package com.example.laundrypro;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
// 13. Admin Panel (Dashboard) - login with admin@laundrypro.com / admin123
public class AdminActivity extends AppCompatActivity {
    private DB db;
    private LinearLayout root;
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = DB.get(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        setContentView(root);
        render();
    }
    private void render() {
        root.removeAllViews();
        LinearLayout bar = UI.hbox(this);
        bar.setBackgroundColor(UI.TEXT);
        int p = UI.dp(this, 14);
        bar.setPadding(p, p, p, p);
        bar.addView(UI.text(this, "LaundryPro Admin", 18, UI.WHITE, true), new LinearLayout.LayoutParams(0,
                UI.WRAP, 1f));
        TextView out = UI.text(this, "Logout", 14, UI.WHITE, true);
        out.setOnClickListener(v -> {
            Session.clear(this);
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
        bar.addView(out);
        root.addView(bar);
        LinearLayout l = UI.vbox(this, 16);
        UI.add(l, UI.text(this, "Dashboard", 22, UI.TEXT, true), 0);
        // stat cards
        int[] s = db.stats();
        String[] names = {"Total Orders", "In Progress", "Completed", "Cancelled"};
        int[] cols = {UI.TEXT, UI.WARNING, UI.SUCCESS, UI.DANGER};
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < 2; c++) {
                int i = r * 2 + c;
                LinearLayout card = UI.card(this);
                card.addView(UI.text(this, names[i], 12, UI.GRAY, false));
                card.addView(UI.text(this, "" + s[i], 28, cols[i], true));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, UI.WRAP, 1f);
                lp.rightMargin = UI.dp(this, c == 0 ? 8 : 0);
                row.addView(card, lp);
            }
            UI.add(l, row, 8);
        }
        // 7-day chart
        UI.add(l, UI.text(this, "Orders Overview (last 7 days)", 16, UI.TEXT, true), 20);
        int[] w = db.week();
        int max = 1;
        for (int v : w) max = Math.max(max, v);
        LinearLayout chart = UI.card(this);
        LinearLayout bars = new LinearLayout(this);
        bars.setGravity(Gravity.BOTTOM);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -6);
        SimpleDateFormat day = new SimpleDateFormat("EEE", Locale.US);
        for (int i = 0; i < 7; i++) {
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            col.addView(UI.text(this, "" + w[i], 11, UI.GRAY, false));
            View bar2 = new View(this);
            bar2.setBackground(UI.round(this, UI.PRIMARY, 4));
            col.addView(bar2, new LinearLayout.LayoutParams(UI.dp(this, 20),
                    Math.max(UI.dp(this, 4), UI.dp(this, 100f * w[i] / max))));
            col.addView(UI.text(this, day.format(cal.getTime()), 10, UI.GRAY, false));
            bars.addView(col, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        chart.addView(bars);
        UI.add(l, chart, 8);
        // recent orders with status dropdown
        UI.add(l, UI.text(this, "Recent Orders", 16, UI.TEXT, true), 20);
        for (DB.Order o : db.orders(-1)) {
            LinearLayout card = UI.card(this);
            LinearLayout top = UI.hbox(this);
            top.addView(UI.text(this, "#" + o.code + " " + o.customer, 14, UI.TEXT, true),
                    new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
            top.addView(UI.text(this, UI.rs(o.amount), 14, UI.TEXT, true));
            card.addView(top);
            card.addView(UI.text(this, o.service + " (" + UI.kg(o.weight) + " kg) - " + o.createdAt, 12,
                    UI.GRAY, false));
            Spinner sp = new Spinner(this);
            sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, DB.STATUS));
            int sel = 0;
            for (int i = 0; i < DB.STATUS.length; i++) if (DB.STATUS[i].equals(o.status)) sel = i;
            sp.setSelection(sel);
            final int[] first = {1}; // ignore the initial selection callback
            sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
                    if (first[0] > 0) {
                        first[0]--;
                        return;
                    }
                    if (!DB.STATUS[pos].equals(o.status)) {
                        db.setStatus(o.id, DB.STATUS[pos]);
                        UI.toast(AdminActivity.this, "Status updated");
                        render();
                    }
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
            card.addView(sp);
            UI.add(l, card, 8);
        }
        root.addView(UI.scroll(this, l), new LinearLayout.LayoutParams(UI.MATCH, 0, 1f));
    }
}