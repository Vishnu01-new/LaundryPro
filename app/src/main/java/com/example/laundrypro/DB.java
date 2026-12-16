package com.example.laundrypro;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Local SQLite database (file: laundrypro.db). All app data lives here. */
public class DB extends SQLiteOpenHelper {
    public static final int DELIVERY = 30;
    public static final String[] STATUS = {"Booked", "Picked Up", "In Process", "Delivered", "Cancelled"};

    // key, name, description, rate per kg
    public static final String[][] SERVICES = {
            {"washing", "Washing", "Clean & Fresh", "60"},
            {"drycleaning", "Dry Cleaning", "For Delicate Clothes", "120"},
            {"ironing", "Ironing", "Crisp & Neat", "40"},
            {"premium", "Premium Wash", "Special Care", "150"}
    };

    public static class User {
        public long id;
        public String name, email, phone, role;
        public double wallet;
    }

    public static class Address {
        public long id;
        public String fullName, phone, line, city, pincode;

        public String text() {
            return fullName + ", " + line + ", " + city + " - " + pincode + ", " + phone;
        }
    }

    public static class Order {
        public long id, userId;
        public String code, service, status, method, address, createdAt, customer;
        public double weight, amount;
    }

    public static class Txn {
        public String title, createdAt;
        public double amount;
    }

    private static DB inst;

    public static synchronized DB get(Context c) {
        if (inst == null) inst = new DB(c.getApplicationContext());
        return inst;
    }

    private DB(Context c) {
        super(c, "laundrypro.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, "
                + "email TEXT UNIQUE NOT NULL, phone TEXT UNIQUE NOT NULL, password TEXT NOT NULL, "
                + "wallet REAL DEFAULT 0, role TEXT DEFAULT 'user')");
        d.execSQL("CREATE TABLE addresses(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, "
                + "full_name TEXT, phone TEXT, line TEXT, city TEXT, pincode TEXT)");
        d.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT, order_code TEXT UNIQUE, "
                + "user_id INTEGER, service TEXT, weight REAL, amount REAL, status TEXT, "
                + "payment_method TEXT, address_text TEXT, created_at TEXT)");
        d.execSQL("CREATE TABLE order_timeline(id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, "
                + "status TEXT, at TEXT)");
        d.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, "
                + "user_id INTEGER, amount REAL, method TEXT, status TEXT, txn_id TEXT, created_at TEXT)");
        d.execSQL("CREATE TABLE wallet_txn(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, "
                + "title TEXT, amount REAL, created_at TEXT)");

        // Default admin account
        ContentValues v = new ContentValues();
        v.put("name", "Admin");
        v.put("email", "admin@laundrypro.com");
        v.put("phone", "9999999999");
        v.put("password", hash("admin123"));
        v.put("role", "admin");
        d.insert("users", null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase d, int oldV, int newV) {
        // Add migrations here when you change the schema.
    }

    // ---------------------------------------------------------------- helpers
    private static String hash(String s) {
        try {
            byte[] b = MessageDigest.getInstance("SHA-256").digest(("lp_salt_" + s).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    public static String[] service(String key) {
        for (String[] s : SERVICES) if (s[0].equals(key)) return s;
        return null;
    }

    // ------------------------------------------------------------------ users
    public long signup(String name, String email, String phone, String pw) {
        SQLiteDatabase d = getWritableDatabase();
        email = email.toLowerCase(Locale.ROOT);
        if (DatabaseUtils.queryNumEntries(d, "users", "email=? OR phone=?", new String[]{email, phone}) > 0) {
            throw new IllegalArgumentException("Email or phone already registered");
        }
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("phone", phone);
        v.put("password", hash(pw));
        return d.insert("users", null, v);
    }

    /** returns user id, or -1 when credentials are wrong */
    public long login(String id, String pw) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE (email=? OR phone=?) AND password=?",
                new String[]{id.toLowerCase(Locale.ROOT), id, hash(pw)});
        try {
            return c.moveToFirst() ? c.getLong(0) : -1;
        } finally {
            c.close();
        }
    }

    public User getUser(long id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,name,email,phone,wallet,role FROM users WHERE id=?", new String[]{"" + id});
        try {
            if (!c.moveToFirst()) return null;
            User u = new User();
            u.id = c.getLong(0);
            u.name = c.getString(1);
            u.email = c.getString(2);
            u.phone = c.getString(3);
            u.wallet = c.getDouble(4);
            u.role = c.getString(5);
            return u;
        } finally {
            c.close();
        }
    }

    public void updateProfile(long id, String name, String phone) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("phone", phone);
        getWritableDatabase().update("users", v, "id=?", new String[]{"" + id});
    }

    // -------------------------------------------------------------- addresses
    public List<Address> addresses(long uid) {
        List<Address> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,full_name,phone,line,city,pincode FROM addresses WHERE user_id=? ORDER BY id",
                new String[]{"" + uid});
        while (c.moveToNext()) {
            Address a = new Address();
            a.id = c.getLong(0);
            a.fullName = c.getString(1);
            a.phone = c.getString(2);
            a.line = c.getString(3);
            a.city = c.getString(4);
            a.pincode = c.getString(5);
            list.add(a);
        }
        c.close();
        return list;
    }

    public Address addAddress(long uid, String name, String phone, String line, String city, String pin) {
        ContentValues v = new ContentValues();
        v.put("user_id", uid);
        v.put("full_name", name);
        v.put("phone", phone);
        v.put("line", line);
        v.put("city", city);
        v.put("pincode", pin);
        long id = getWritableDatabase().insert("addresses", null, v);
        Address a = new Address();
        a.id = id;
        a.fullName = name;
        a.phone = phone;
        a.line = line;
        a.city = city;
        a.pincode = pin;
        return a;
    }

    // ----------------------------------------------------------------- orders
    public Order createOrder(long uid, String key, double weight, Address a, String method) {
        String[] svc = service(key);
        if (svc == null || weight <= 0) throw new IllegalArgumentException("Invalid service or weight");
        if (a == null) throw new IllegalArgumentException("Select an address");
        double amount = Double.parseDouble(svc[3]) * weight + DELIVERY;
        SQLiteDatabase d = getWritableDatabase();
        long oid = -1;
        d.beginTransaction();
        try {
            if (method.equals("Wallet")) {
                if (getUser(uid).wallet < amount) {
                    throw new IllegalArgumentException("Insufficient wallet balance");
                }
                d.execSQL("UPDATE users SET wallet = wallet - ? WHERE id=?", new Object[]{amount, uid});
            }
            String code = "LD" + String.format(Locale.US, "%06d", DatabaseUtils.queryNumEntries(d, "orders") + 1001);
            String t = now();
            ContentValues v = new ContentValues();
            v.put("order_code", code);
            v.put("user_id", uid);
            v.put("service", svc[1]);
            v.put("weight", weight);
            v.put("amount", amount);
            v.put("status", "Booked");
            v.put("payment_method", method);
            v.put("address_text", a.text());
            v.put("created_at", t);
            oid = d.insert("orders", null, v);
            timeline(d, oid, "Booked");

            ContentValues p = new ContentValues();
            p.put("order_id", oid);
            p.put("user_id", uid);
            p.put("amount", amount);
            p.put("method", method);
            p.put("status", method.equals("COD") ? "Pending" : "Success");
            p.put("txn_id", "TXN" + System.currentTimeMillis());
            p.put("created_at", t);
            d.insert("payments", null, p);

            if (method.equals("Wallet")) walletTxn(d, uid, "Payment for Order #" + code, -amount);
            d.setTransactionSuccessful();
        } finally {
            d.endTransaction();
        }
        return getOrder(oid);
    }

    private void timeline(SQLiteDatabase d, long oid, String status) {
        ContentValues v = new ContentValues();
        v.put("order_id", oid);
        v.put("status", status);
        v.put("at", now());
        d.insert("order_timeline", null, v);
    }

    private void walletTxn(SQLiteDatabase d, long uid, String title, double amount) {
        ContentValues v = new ContentValues();
        v.put("user_id", uid);
        v.put("title", title);
        v.put("amount", amount);
        v.put("created_at", now());
        d.insert("wallet_txn", null, v);
    }

    private static final String ORDER_SQL =
            "SELECT o.id,o.order_code,o.service,o.weight,o.amount,o.status,o.payment_method,"
                    + "o.address_text,o.created_at,o.user_id,u.name FROM orders o JOIN users u ON "
                    + "u.id=o.user_id ";

    private Order mapOrder(Cursor c) {
        Order o = new Order();
        o.id = c.getLong(0);
        o.code = c.getString(1);
        o.service = c.getString(2);
        o.weight = c.getDouble(3);
        o.amount = c.getDouble(4);
        o.status = c.getString(5);
        o.method = c.getString(6);
        o.address = c.getString(7);
        o.createdAt = c.getString(8);
        o.userId = c.getLong(9);
        o.customer = c.getString(10);
        return o;
    }

    /** uid = -1 returns orders of all customers (admin) */
    public List<Order> orders(long uid) {
        List<Order> list = new ArrayList<>();
        String sql = ORDER_SQL + (uid >= 0 ? "WHERE o.user_id=" + uid + " " : "") + "ORDER BY o.id DESC";
        Cursor c = getReadableDatabase().rawQuery(sql, null);
        while (c.moveToNext()) list.add(mapOrder(c));
        c.close();
        return list;
    }

    public Order getOrder(long oid) {
        Cursor c = getReadableDatabase().rawQuery(ORDER_SQL + "WHERE o.id=?", new String[]{"" + oid});
        try {
            return c.moveToFirst() ? mapOrder(c) : null;
        } finally {
            c.close();
        }
    }

    /** each item: {status, time} */
    public List<String[]> timeline(long oid) {
        List<String[]> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT status,at FROM order_timeline WHERE order_id=? ORDER BY id", new String[]{"" + oid});
        while (c.moveToNext()) list.add(new String[]{c.getString(0), c.getString(1)});
        c.close();
        return list;
    }

    public void setStatus(long oid, String status) {
        SQLiteDatabase d = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("status", status);
        d.update("orders", v, "id=?", new String[]{"" + oid});
        timeline(d, oid, status);
    }

    public void cancelOrder(long uid, long oid) {
        Order o = getOrder(oid);
        if (o == null || o.userId != uid) throw new IllegalArgumentException("Order not found");
        if (!o.status.equals("Booked")) throw new IllegalArgumentException("Order can no longer be cancelled");
        SQLiteDatabase d = getWritableDatabase();
        d.beginTransaction();
        try {
            setStatus(oid, "Cancelled");
            if (o.method.equals("Wallet")) {
                d.execSQL("UPDATE users SET wallet = wallet + ? WHERE id=?", new Object[]{o.amount, uid});
                walletTxn(d, uid, "Refund for Order #" + o.code, o.amount);
            }
            d.setTransactionSuccessful();
        } finally {
            d.endTransaction();
        }
    }

    // ----------------------------------------------------------------- wallet
    public List<Txn> txns(long uid) {
        List<Txn> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT title,amount,created_at FROM wallet_txn WHERE user_id=? ORDER BY id DESC",
                new String[]{"" + uid});
        while (c.moveToNext()) {
            Txn t = new Txn();
            t.title = c.getString(0);
            t.amount = c.getDouble(1);
            t.createdAt = c.getString(2);
            list.add(t);
        }
        c.close();
        return list;
    }

    public void addMoney(long uid, double amount) {
        if (amount <= 0 || amount > 50000) {
            throw new IllegalArgumentException("Enter amount between 1 and 50000");
        }
        SQLiteDatabase d = getWritableDatabase();
        d.execSQL("UPDATE users SET wallet = wallet + ? WHERE id=?", new Object[]{amount, uid});
        walletTxn(d, uid, "Wallet Top-up", amount);
    }

    // ------------------------------------------------------------------ admin
    /** {total, inProgress, completed, cancelled} */
    public int[] stats() {
        SQLiteDatabase d = getReadableDatabase();
        long total = DatabaseUtils.queryNumEntries(d, "orders");
        long done = DatabaseUtils.queryNumEntries(d, "orders", "status=?", new String[]{"Delivered"});
        long canc = DatabaseUtils.queryNumEntries(d, "orders", "status=?", new String[]{"Cancelled"});
        return new int[]{(int) total, (int) (total - done - canc), (int) done, (int) canc};
    }

    /** order counts for the last 7 days (oldest first) */
    public int[] week() {
        SQLiteDatabase d = getReadableDatabase();
        int[] r = new int[7];
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -6);
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        for (int i = 0; i < 7; i++) {
            r[i] = (int) DatabaseUtils.queryNumEntries(d, "orders", "created_at LIKE ?",
                    new String[]{f.format(cal.getTime()) + "%"});
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return r;
    }
}