package com.example.laundrypro;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
// 2. Onboarding / Welcome
public class OnboardingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = UI.vbox(this, 24);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(UI.WHITE);
        TextView t = UI.text(this, "Your Laundry,\nOur Priority", 30, UI.TEXT, true);
        t.setGravity(Gravity.CENTER);
        UI.add(root, t, 0);
        TextView s = UI.text(this, "Clean clothes, fresh minds.\nWe make laundry easy for you.", 15, UI.GRAY,
                false);
        s.setGravity(Gravity.CENTER);
        UI.add(root, s, 12);
        UI.add(root, UI.button(this, "Get Started", UI.PRIMARY, UI.WHITE,
                v -> startActivity(new Intent(this, SignUpActivity.class))), 40);
        UI.add(root, UI.outline(this, "Already have an account? Login",
                v -> startActivity(new Intent(this, LoginActivity.class))), 10);
        setContentView(root);
    }
}
