package com.example.laundrypro;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
/** Home (5), My Orders (9), Wallet (11), Profile (12) with bottom navigation */
public class MainActivity extends AppCompatActivity {
    static int pendingTab = -1; // set by BookingActivity to open the Orders tab
    private final String[] labels = {"Home", "Orders", "Wallet", "Profile"};
    private final TextView[] tabViews = new TextView[4];
    private int tab = 0;
    private String filter = "All";
    private FrameLayout content;
    private DB db;
    private long uid;
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = DB.get(this);
        uid = Session.uid(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(UI.MATCH, 0, 1f));
        LinearLayout bar = new LinearLayout(this);
        bar.setBackgroundColor(UI.WHITE);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView t = UI.text(this, labels[i], 13, UI.GRAY, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, UI.dp(this, 16), 0, UI.dp(this, 16));
            t.setOnClickListener(v -> {
                tab = idx;
                render();
            });
            tabViews[i] = t;
            bar.addView(t, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        }
        root.addView(bar);
        setContentView(root);
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (pendingTab >= 0) {
            tab = pendingTab;
            pendingTab = -1;
        }
        render();
    }
    private void render() {
        for (int i = 0; i < 4; i++) tabViews[i].setTextColor(i == tab ? UI.PRIMARY : UI.GRAY);
        content.removeAllViews();
        View v;
        switch (tab) {
            case 0: v = homeView(); break;
            case 1: v = ordersView(); break;
            case 2: v = walletView(); break;
            default: v = profileView();
        }
        content.addView(v);
    }
    // ------------------------------------------------------------ 5. Home
    private View homeView() {
        DB.User u = db.getUser(uid);
        String first = u.name.contains(" ") ? u.name.substring(0, u.name.indexOf(' ')) : u.name;
        LinearLayout l = UI.vbox(this, 16);
        UI.add(l, UI.text(this, "Hello, " + first, 22, UI.TEXT, true), 0);
        UI.add(l, UI.text(this, "Good Morning", 14, UI.GRAY, false), 0);
        LinearLayout banner = UI.vbox(this, 20);
        banner.setBackground(UI.round(this, UI.PRIMARY, 16));
        banner.addView(UI.text(this, "Fresh Clothes", 22, UI.WHITE, true));
        banner.addView(UI.text(this, "Delivered At Your Doorstep", 14, UI.WHITE, false));
        banner.addView(UI.button(this, "Book Now", UI.WHITE, UI.PRIMARY,
                v -> startActivity(new Intent(this, BookingActivity.class))), UI.lp(this, UI.WRAP, UI.WRAP,
                12));
        UI.add(l, banner, 16);
        LinearLayout quick = new LinearLayout(this);
        String[] q = {"Book Laundry", "My Orders", "Offers", "Wallet"};
        for (int i = 0; i < q.length; i++) {
            final int idx = i;
            TextView p = UI.pill(this, q[i], false, v -> {
                if (idx == 0) startActivity(new Intent(this, BookingActivity.class));
                else if (idx == 1) { tab = 1; render(); }
                else if (idx == 2) UI.toast(this, "Use code WELCOME20 on your first order");
                else { tab = 2; render(); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, UI.WRAP, 1f);
            lp.rightMargin = UI.dp(this, 6);
            quick.addView(p, lp);
        }
        UI.add(l, quick, 16);
        UI.add(l, UI.text(this, "Service Categories", 16, UI.TEXT, true), 20);
        LinearLayout cats = new LinearLayout(this);
        for (String[] s : DB.SERVICES) {
            TextView p = UI.pill(this, s[1].split(" ")[0], true,
                    v -> startActivity(new Intent(this, BookingActivity.class)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, UI.WRAP, 1f);
            lp.rightMargin = UI.dp(this, 6);
            cats.addView(p, lp);
        }
        UI.add(l, cats, 8);
        LinearLayout offer = UI.vbox(this, 18);
        offer.setBackground(UI.round(this, 0xFFFFF3D6, 16));
        offer.addView(UI.text(this, "Flat 20% OFF", 20, UI.TEXT, true));
        offer.addView(UI.text(this, "on First Order", 14, UI.TEXT, false));
        offer.addView(UI.text(this, "Use Code: WELCOME20", 12, UI.DANGER, true));
        UI.add(l, offer, 20);
        return UI.scroll(this, l);
    }
    // ------------------------------------------------------- 9. My Orders
    private View ordersView() {
        LinearLayout l = UI.vbox(this, 16);
        UI.add(l, UI.text(this, "My Orders", 22, UI.TEXT, true), 0);
        LinearLayout chips = new LinearLayout(this);
        for (String f : new String[]{"All", "Ongoing", "Completed", "Cancelled"}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, UI.WRAP, 1f);
            lp.rightMargin = UI.dp(this, 6);
            chips.addView(UI.pill(this, f, f.equals(filter), v -> {
                filter = f;
                render();
            }), lp);
        }
        UI.add(l, chips, 12);
        int shown = 0;
        for (DB.Order o : db.orders(uid)) {
            boolean ongoing = !o.status.equals("Delivered") && !o.status.equals("Cancelled");
            boolean ok = filter.equals("All")
                    || (filter.equals("Ongoing") && ongoing)
                    || (filter.equals("Completed") && o.status.equals("Delivered"))
                    || (filter.equals("Cancelled") && o.status.equals("Cancelled"));
            if (!ok) continue;
            shown++;
            UI.add(l, UI.orderCard(this, o, v -> {
                Intent i = new Intent(this, TrackActivity.class);
                i.putExtra("oid", o.id);
                startActivity(i);
            }), 10);
        }
        if (shown == 0) UI.add(l, UI.text(this, "No orders found", 14, UI.GRAY, false), 16);
        return UI.scroll(this, l);
    }
    // --------------------------------------------------------- 11. Wallet
    private View walletView() {
        DB.User u = db.getUser(uid);
        LinearLayout l = UI.vbox(this, 16);
        UI.add(l, UI.text(this, "My Wallet", 22, UI.TEXT, true), 0);
        LinearLayout card = UI.vbox(this, 20);
        card.setBackground(UI.round(this, UI.PRIMARY, 16));
        card.addView(UI.text(this, "Available Balance", 13, 0xCCFFFFFF, false));
        card.addView(UI.text(this, UI.RS + " " + (long) u.wallet, 34, UI.WHITE, true));
        card.addView(UI.button(this, "Add Money", UI.WHITE, UI.PRIMARY, v -> addMoneyDialog()),
                UI.lp(this, UI.WRAP, UI.WRAP, 8));
        UI.add(l, card, 12);
        UI.add(l, UI.text(this, "Transaction History", 16, UI.TEXT, true), 20);
        List<DB.Txn> list = db.txns(uid);
        if (list.isEmpty()) UI.add(l, UI.text(this, "No transactions yet", 14, UI.GRAY, false), 8);
        for (DB.Txn t : list) {
            LinearLayout c = UI.card(this);
            LinearLayout row = UI.hbox(this);
            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            left.addView(UI.text(this, t.title, 14, UI.TEXT, false));
            left.addView(UI.text(this, t.createdAt, 12, UI.GRAY, false));
            row.addView(left, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
            boolean credit = t.amount >= 0;
            row.addView(UI.text(this, (credit ? "+ " : "- ") + UI.RS + " " + (long) Math.abs(t.amount),
                    15, credit ? UI.SUCCESS : UI.DANGER, true));
            c.addView(row);
            UI.add(l, c, 8);
        }
        return UI.scroll(this, l);
    }
    private void addMoneyDialog() {
        EditText amt = UI.field(this, "Amount", InputType.TYPE_CLASS_NUMBER);
        LinearLayout wrap = UI.vbox(this, 20);
        wrap.addView(amt);
        new AlertDialog.Builder(this).setTitle("Add Money").setView(wrap)
                .setPositiveButton("Add", (d, w) -> {
                    try {
                        db.addMoney(uid, Double.parseDouble(amt.getText().toString()));
                        render();
                    } catch (NumberFormatException e) {
                        UI.toast(this, "Enter a valid amount");
                    } catch (IllegalArgumentException e) {
                        UI.toast(this, e.getMessage());
                    }
                })
                .setNegativeButton("Cancel", null).show();
    }
    // --------------------------------------------------------- 12. Profile
    private View profileView() {
        DB.User u = db.getUser(uid);
        LinearLayout l = UI.vbox(this, 16);
        UI.add(l, UI.text(this, "Profile", 22, UI.TEXT, true), 0);
        LinearLayout head = UI.card(this);
        head.addView(UI.text(this, u.name, 18, UI.TEXT, true));
        head.addView(UI.text(this, u.email, 13, UI.GRAY, false));
        head.addView(UI.text(this, u.phone, 13, UI.GRAY, false));
        UI.add(l, head, 12);
        String[] items = {"Edit Profile", "My Addresses", "Payment Methods", "Order History",
                "Notifications", "Help & Support", "About Us"};
        for (String it : items) {
            TextView t = UI.text(this, it + " >", 15, UI.TEXT, false);
            t.setPadding(0, UI.dp(this, 14), 0, UI.dp(this, 14));
            t.setOnClickListener(v -> {
                switch (it) {
                    case "Edit Profile": editProfileDialog(); break;
                    case "My Addresses": addressesDialog(); break;
                    case "Order History": tab = 1; render(); break;
                    default: UI.toast(this, "Coming soon");
                }
            });
            UI.add(l, t, 0);
        }
        TextView logout = UI.text(this, "Logout", 15, UI.DANGER, true);
        logout.setPadding(0, UI.dp(this, 18), 0, UI.dp(this, 14));
        logout.setOnClickListener(v -> {
            Session.clear(this);
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
        UI.add(l, logout, 8);
        return UI.scroll(this, l);
    }
    private void editProfileDialog() {
        DB.User u = db.getUser(uid);
        EditText name = UI.field(this, "Full Name", InputType.TYPE_CLASS_TEXT);
        EditText phone = UI.field(this, "Phone Number", InputType.TYPE_CLASS_PHONE);
        name.setText(u.name);
        phone.setText(u.phone);
        LinearLayout wrap = UI.vbox(this, 20);
        UI.add(wrap, name, 0);
        UI.add(wrap, phone, 10);
        new AlertDialog.Builder(this).setTitle("Edit Profile").setView(wrap)
                .setPositiveButton("Save", (d, w) -> {
                    String n = name.getText().toString().trim();
                    String p = phone.getText().toString().trim();
                    if (n.isEmpty() || p.isEmpty()) {
                        UI.toast(this, "Name and phone are required");
                        return;
                    }
                    try {
                        db.updateProfile(uid, n, p);
                        render();
                    } catch (Exception e) {
                        UI.toast(this, "Phone number already used");
                    }
                })
                .setNegativeButton("Cancel", null).show();
    }
    private void addressesDialog() {
        StringBuilder sb = new StringBuilder();
        for (DB.Address a : db.addresses(uid)) sb.append("- ").append(a.text()).append("\n\n");
        new AlertDialog.Builder(this).setTitle("My Addresses")
                .setMessage(sb.length() == 0 ? "No saved addresses yet. Add one while booking." : sb.toString())
                .setPositiveButton("OK", null).show();
    }
}

