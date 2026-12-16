package com.example.laundrypro;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
public class Session {
    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("laundrypro", Context.MODE_PRIVATE);
    }
    public static long uid(Context c) {
        return p(c).getLong("uid", -1);
    }
    public static void set(Context c, long id) {
        p(c).edit().putLong("uid", id).apply();
    }
    public static void clear(Context c) {
        p(c).edit().clear().apply();
    }
    /** Opens the customer app or the admin dashboard depending on the user's role. */
    public static void openHome(Activity a, long uid) {
        DB.User u = DB.get(a).getUser(uid);
        Class<?> target = (u != null && "admin".equals(u.role)) ? AdminActivity.class : MainActivity.class;
        Intent i = new Intent(a, target);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(i);
        a.finish();
    }
}
