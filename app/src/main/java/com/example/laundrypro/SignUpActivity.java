package com.example.laundrypro;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
// 4. Sign Up
public class SignUpActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        DB db = DB.get(this);
        LinearLayout root = UI.vbox(this, 24);
        UI.add(root, UI.text(this, "Create Your Account", 26, UI.TEXT, true), 24);
        UI.add(root, UI.text(this, "Join LaundryPro and enjoy hassle-free laundry services.", 14, UI.GRAY,
                false), 4);
        EditText name = UI.field(this, "Full Name", InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText email = UI.field(this, "Email", InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText phone = UI.field(this, "Phone Number", InputType.TYPE_CLASS_PHONE);
        EditText pw = UI.field(this, "Password (min 6 characters)",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        UI.add(root, name, 20);
        UI.add(root, email, 12);
        UI.add(root, phone, 12);
        UI.add(root, pw, 12);
        TextView err = UI.text(this, "", 13, UI.DANGER, false);
        UI.add(root, err, 8);
        UI.add(root, UI.button(this, "Sign Up", UI.PRIMARY, UI.WHITE, v -> {
            String n = name.getText().toString().trim();
            String e = email.getText().toString().trim();
            String p = phone.getText().toString().trim();
            String w = pw.getText().toString();
            if (n.isEmpty() || e.isEmpty() || p.isEmpty() || w.isEmpty()) {
                err.setText("All fields are required");
                return;
            }
            if (!e.contains("@")) {
                err.setText("Enter a valid email");
                return;
            }
            if (w.length() < 6) {
                err.setText("Password must be at least 6 characters");
                return;
            }
            try {
                long uid = db.signup(n, e, p, w);
                Session.set(this, uid);
                Session.openHome(this, uid);
            } catch (IllegalArgumentException ex) {
                err.setText(ex.getMessage());
            }
        }), 8);
        UI.add(root, UI.text(this, "OR", 13, UI.GRAY, false), 16);
        UI.socialButtons(root);
        UI.add(root, UI.outline(this, "Already have an account? Login",
                v -> startActivity(new Intent(this, LoginActivity.class))), 16);
        setContentView(UI.scroll(this, root));
    }
}

