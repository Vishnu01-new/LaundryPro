package com.example.laundrypro;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
// 1. Splash Screen
public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = UI.vbox(this, 24);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(UI.WHITE);
        TextView logo = UI.text(this, "LaundryPro", 34, UI.PRIMARY, true);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);
        TextView tag = UI.text(this, "Fresh Clothes \u2022 Happy You", 14, UI.GRAY, false);
        tag.setGravity(Gravity.CENTER);
        root.addView(tag);
        root.addView(new ProgressBar(this), UI.lp(this, 40, 40, 32));
        setContentView(root);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            long uid = Session.uid(this);
            if (uid > 0 && DB.get(this).getUser(uid) != null) {
                Session.openHome(this, uid);
            } else {
                startActivity(new Intent(this, OnboardingActivity.class));
                finish();
            }
        }, 1500);
    }
}
