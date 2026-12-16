package com.example.laundrypro;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
/** 6. Order Booking -> 7. Add Address -> 8. Order Summary & Payment */
public class BookingActivity extends AppCompatActivity {
    private DB db;
    private long uid;
    private FrameLayout body;
    private int step = 0;
    private String serviceKey = "washing";
    private String weight = "5";
    private DB.Address address;
    private boolean showForm = false;
    private String method = "UPI";
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = DB.get(this);
        uid = Session.uid(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(UI.topBar(this, "Book Laundry Service"));
        body = new FrameLayout(this);
        root.addView(body, new LinearLayout.LayoutParams(UI.MATCH, 0, 1f));
        setContentView(root);
        List<DB.Address> saved = db.addresses(uid);
        if (!saved.isEmpty()) address = saved.get(0);
        render();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (step > 0) {
                    step--;
                    showForm = false;
                    render();
                } else {
                }
            }
        });
    }
    private void render() {
        body.removeAllViews();
        LinearLayout l = UI.vbox(this, 16);
        l.addView(stepIndicator());
        if (step == 0) stepService(l);
        else if (step == 1) stepAddress(l);
        else stepPayment(l);
        body.addView(UI.scroll(this, l));
    }
    private LinearLayout stepIndicator() {
        LinearLayout row = new LinearLayout(this);
        String[] names = {"Service", "Address", "Payment"};
        for (int i = 0; i < 3; i++) {
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView c = UI.text(this, "" + (i + 1), 13, i <= step ? UI.WHITE : UI.GRAY, true);
            c.setGravity(Gravity.CENTER);
            c.setBackground(UI.circle(i <= step ? UI.PRIMARY : 0xFFE5E7EB));
            col.addView(c, new LinearLayout.LayoutParams(UI.dp(this, 28), UI.dp(this, 28)));
            col.addView(UI.text(this, names[i], 12, i <= step ? UI.PRIMARY : UI.GRAY, false));
            row.addView(col, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        }
        return row;
    }
    // ------------------------------------------------ step 1: service + weight
    private void stepService(LinearLayout l) {
        UI.add(l, UI.text(this, "Select Service Type", 16, UI.TEXT, true), 16);
        for (String[] s : DB.SERVICES) {
            LinearLayout card = UI.card(this);
            LinearLayout row = UI.hbox(this);
            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.addView(UI.text(this, s[1], 15, UI.TEXT, true));
            info.addView(UI.text(this, s[2], 12, UI.GRAY, false));
            info.addView(UI.text(this, UI.RS + s[3] + " / kg", 13, UI.TEXT, false));
            row.addView(info, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
            RadioButton rb = new RadioButton(this);
            rb.setChecked(s[0].equals(serviceKey));
            rb.setClickable(false);
            row.addView(rb);
            card.addView(row);
            card.setOnClickListener(v -> {
                serviceKey = s[0];
                render();
            });
            UI.add(l, card, 8);
        }
        EditText w = UI.field(this, "Weight (kg)", InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);
        w.setText(weight);
        UI.add(l, w, 16);
        UI.add(l, UI.button(this, "Next", UI.PRIMARY, UI.WHITE, v -> {
            double kg;
            try {
                kg = Double.parseDouble(w.getText().toString());
            } catch (NumberFormatException e) {
                kg = 0;
            }
            if (kg <= 0) {
                UI.toast(this, "Enter weight in kg");
                return;
            }
            weight = UI.kg(kg);
            step = 1;
            render();
        }), 16);
    }
    // ------------------------------------------------------ step 2: address
    private void stepAddress(LinearLayout l) {
        UI.add(l, UI.text(this, "Delivery Address", 16, UI.TEXT, true), 16);
        List<DB.Address> list = db.addresses(uid);
        if (!list.isEmpty() && !showForm) {
            for (DB.Address a : list) {
                LinearLayout card = UI.card(this);
                LinearLayout row = UI.hbox(this);
                RadioButton rb = new RadioButton(this);
                rb.setChecked(address != null && address.id == a.id);
                rb.setClickable(false);
                row.addView(rb);
                LinearLayout info = new LinearLayout(this);
                info.setOrientation(LinearLayout.VERTICAL);
                info.addView(UI.text(this, a.fullName, 15, UI.TEXT, true));
                info.addView(UI.text(this, a.line + ", " + a.city + " - " + a.pincode, 13, UI.TEXT, false));
                info.addView(UI.text(this, a.phone, 12, UI.GRAY, false));
                row.addView(info, new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
                card.addView(row);
                card.setOnClickListener(v -> {
                    address = a;
                    render();
                });
                UI.add(l, card, 8);
            }
            UI.add(l, UI.outline(this, "+ Add new address", v -> {
                showForm = true;
                render();
            }), 12);
            UI.add(l, UI.button(this, "Next", UI.PRIMARY, UI.WHITE, v -> {
                if (address == null) {
                    UI.toast(this, "Select an address");
                    return;
                }
                step = 2;
                render();
            }), 12);
            return;
        }
        // Add Address form
        DB.User u = db.getUser(uid);
        EditText name = UI.field(this, "Full Name", InputType.TYPE_CLASS_TEXT);
        EditText phone = UI.field(this, "Phone Number", InputType.TYPE_CLASS_PHONE);
        EditText line = UI.field(this, "Address (House No., Street, Area)", InputType.TYPE_CLASS_TEXT);
        EditText city = UI.field(this, "City", InputType.TYPE_CLASS_TEXT);
        EditText pin = UI.field(this, "Pin Code", InputType.TYPE_CLASS_NUMBER);
        name.setText(u.name);
        phone.setText(u.phone);
        UI.add(l, name, 8);
        UI.add(l, phone, 10);
        UI.add(l, line, 10);
        UI.add(l, city, 10);
        UI.add(l, pin, 10);
        UI.add(l, UI.button(this, "Save Address", UI.PRIMARY, UI.WHITE, v -> {
            String n = name.getText().toString().trim(), p = phone.getText().toString().trim(),
                    a = line.getText().toString().trim(), c = city.getText().toString().trim(),
                    z = pin.getText().toString().trim();
            if (n.isEmpty() || p.isEmpty() || a.isEmpty() || c.isEmpty() || z.isEmpty()) {
                UI.toast(this, "Fill all address fields");
                return;
            }
            address = db.addAddress(uid, n, p, a, c, z);
            showForm = false;
            render();
        }), 16);
        if (!list.isEmpty()) {
            UI.add(l, UI.outline(this, "Cancel", v -> {
                showForm = false;
                render();
            }), 8);
        }
    }
    // ------------------------------------------- step 3: summary + payment
    private void stepPayment(LinearLayout l) {
        String[] svc = DB.service(serviceKey);
        double w = Double.parseDouble(weight);
        double sub = Double.parseDouble(svc[3]) * w;
        double total = sub + DB.DELIVERY;
        UI.add(l, UI.text(this, "Order Summary", 16, UI.TEXT, true), 16);
        LinearLayout card = UI.card(this);
        card.addView(summaryRow(svc[1] + " (" + weight + " kg)", UI.rs(sub), false));
        card.addView(summaryRow("Delivery Charge", UI.rs(DB.DELIVERY), false));
        card.addView(summaryRow("Total Amount", UI.rs(total), true));
        card.addView(UI.text(this, "Deliver to: " + address.line + ", " + address.city, 12, UI.GRAY, false));
        UI.add(l, card, 8);
        UI.add(l, UI.text(this, "Select Payment Method", 16, UI.TEXT, true), 20);
        String[][] methods = {
                {"UPI", "UPI (Google Pay, PhonePe, etc.)"},
                {"Card", "Credit / Debit Card"},
                {"Wallet", "Wallet (Balance: " + UI.rs(db.getUser(uid).wallet) + ")"},
                {"COD", "Cash on Delivery"}};
        for (String[] m : methods) {
            LinearLayout row = UI.hbox(this);
            RadioButton rb = new RadioButton(this);
            rb.setChecked(m[0].equals(method));
            rb.setClickable(false);
            row.addView(rb);
            row.addView(UI.text(this, m[1], 14, UI.TEXT, false));
            row.setOnClickListener(v -> {
                method = m[0];
                render();
            });
            UI.add(l, row, 4);
        }
        TextView err = UI.text(this, "", 13, UI.DANGER, false);
        UI.add(l, err, 8);
        UI.add(l, UI.button(this, "Pay Now", UI.PRIMARY, UI.WHITE, v -> {
            try {
                DB.Order o = db.createOrder(uid, serviceKey, w, address, method);
                UI.toast(this, "Order placed: #" + o.code);
                MainActivity.pendingTab = 1;
                finish();
            } catch (IllegalArgumentException e) {
                err.setText(e.getMessage());
            }
        }), 12);
    }
    private LinearLayout summaryRow(String label, String value, boolean bold) {
        LinearLayout row = new LinearLayout(this);
        row.setPadding(0, UI.dp(this, 4), 0, UI.dp(this, 4));
        row.addView(UI.text(this, label, 14, UI.TEXT, bold), new LinearLayout.LayoutParams(0, UI.WRAP, 1f));
        row.addView(UI.text(this, value, 14, UI.TEXT, bold));
        return row;
    }
}



