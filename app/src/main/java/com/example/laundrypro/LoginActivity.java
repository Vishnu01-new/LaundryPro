package com.example.laundrypro;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
// 3. Login
public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        DB db = DB.get(this);
        LinearLayout root = UI.vbox(this, 24);
        UI.add(root, UI.text(this, "Welcome Back", 28, UI.TEXT, true), 40);
        UI.add(root, UI.text(this, "Login to continue to LaundryPro", 14, UI.GRAY, false), 4);
        EditText id = UI.field(this, "Email or Phone Number", InputType.TYPE_CLASS_TEXT);
        EditText pw = UI.field(this, "Password", InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD);
        UI.add(root, id, 24);
        UI.add(root, pw, 12);
        TextView err = UI.text(this, "", 13, UI.DANGER, false);
        UI.add(root, err, 8);
        UI.add(root, UI.button(this, "Login", UI.PRIMARY, UI.WHITE, v -> {
            String user = id.getText().toString().trim();
            String pass = pw.getText().toString();
            if (user.isEmpty() || pass.isEmpty()) {
                err.setText("Enter email/phone and password");
                return;
            }
            long uid = db.login(user, pass);
            if (uid < 0) {
                err.setText("Invalid credentials");
                return;
            }
            Session.set(this, uid);
            Session.openHome(this, uid);
        }), 8);
        UI.add(root, UI.text(this, "OR", 13, UI.GRAY, false), 16);
        UI.socialButtons(root);
        UI.add(root, UI.outline(this, "Don't have an account? Sign Up",
                v -> startActivity(new Intent(this, SignUpActivity.class))), 16);
        setContentView(UI.scroll(this, root));
    }
}
