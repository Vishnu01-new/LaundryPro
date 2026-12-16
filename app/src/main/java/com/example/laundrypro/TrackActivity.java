package com.example.laundrypro;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
// 10. Order Tracking
public class TrackActivity extends AppCompatActivity {
    private DB db;
    private long oid;
    private LinearLayout root;
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = DB.get(this);
        oid = getIntent().getLongExtra("oid", -1);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        setContentView(root);
        render();
    }
    private void render() {
        root.removeAllViews();
        root.addView(UI.topBar(this, "Track Order"));
        DB.Order o = db.getOrder(oid);
        if (o == null) {
            root.addView(UI.text(this, "Order not found", 15, UI.GRAY, false));
            return;
        }
        String[] steps = {"Booked", "Picked Up", "In Process", "Delivered"};
        int cur = -1;
        for (int i = 0; i < steps.length; i++) if (steps[i].equals(o.status)) cur = i;
        boolean cancelled = o.status.equals("Cancelled");
        LinearLayout l = UI.vbox(this, 16);
        // progress stepper
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < steps.length; i++) {
            boolean done = i <= cur && !cancelled;
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView c = UI.text(this, done ? "\u2713" : "", 13, UI.WHITE, true);
            c.setGravity(Gravity.CENTER);
            c.setBackground(UI.circle(done ? UI.PRIMARY : 0xFFE5E7EB));
            col.addView(c, new LinearLayout.LayoutParams(UI.dp(this, 26), UI.dp(this, 26)));
            col.addView(UI.text(this, steps[i], 11, UI.TEXT, false));
            row.addView(col, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        }
        l.addView(row);
        // order card
        LinearLayout card = UI.card(this);
        LinearLayout r = UI.hbox(this);
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.addView(UI.text(this, "#" + o.code, 15, UI.TEXT, true));
        info.addView(UI.text(this, o.service + " (" + UI.kg(o.weight) + " kg)", 13, UI.GRAY, false));
        info.addView(UI.text(this, "Payment: " + o.method, 12, UI.GRAY, false));
        r.addView(info, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        r.addView(UI.text(this, UI.rs(o.amount), 16, UI.TEXT, true));
        card.addView(r);
        UI.add(l, card, 16);
        // current status
        UI.add(l, UI.text(this, "Current Status", 16, UI.TEXT, true), 16);
        LinearLayout st = UI.vbox(this, 14);
        st.setBackground(UI.round(this, 0x1A3B82F6, 12));
        st.addView(UI.text(this, o.status, 16, cancelled ? UI.DANGER : UI.PRIMARY, true));
        st.addView(UI.text(this, cancelled ? "This order was cancelled."
                : "Your order is at the '" + o.status + "' stage.", 12, UI.GRAY, false));
        UI.add(l, st, 6);
        // timeline
        List<String[]> tl = db.timeline(oid);
        UI.add(l, UI.text(this, "Timeline", 16, UI.TEXT, true), 16);
        for (String s : steps) {
            String time = "Pending";
            for (String[] t : tl) if (t[0].equals(s)) time = t[1];
            LinearLayout line = new LinearLayout(this);
            line.setPadding(0, UI.dp(this, 8), 0, UI.dp(this, 8));
            View dot = new View(this);
            dot.setBackground(UI.circle(time.equals("Pending") ? 0xFFD1D5DB : UI.PRIMARY));
            LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(UI.dp(this, 12), UI.dp(this, 12));
            dp.topMargin = UI.dp(this, 5);
            dp.rightMargin = UI.dp(this, 14);
            line.addView(dot, dp);
            LinearLayout txt = new LinearLayout(this);
            txt.setOrientation(LinearLayout.VERTICAL);
            txt.addView(UI.text(this, s.equals("Booked") ? "Order Placed" : s, 14, UI.TEXT, true));
            txt.addView(UI.text(this, time, 12, UI.GRAY, false));
            line.addView(txt);
            UI.add(l, line, 0);
        }
        if (o.status.equals("Booked") && o.userId == Session.uid(this)) {
            UI.add(l, UI.button(this, "Cancel Order", UI.DANGER, UI.WHITE, v -> {
                try {
                    db.cancelOrder(Session.uid(this), oid);
                    render();
                } catch (IllegalArgumentException e) {
                    UI.toast(this, e.getMessage());
                }
            }), 20);
        }
        root.addView(UI.scroll(this, l), new LinearLayout.LayoutParams(UI.MATCH, 0, 1f));
    }
}