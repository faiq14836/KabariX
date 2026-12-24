package com.example.kabarix;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class KabariXDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "kabarix.db";
    private static final int DB_VERSION = 3;

    public KabariXDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "phone TEXT UNIQUE," +
                "email TEXT," +
                "password TEXT," +
                "role TEXT," +
                "address TEXT," +
                "vehicle_no TEXT," +
                "is_approved INTEGER DEFAULT 1," +
                "eco_points INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE scrap_rates (" +
                "scrap_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "emoji TEXT," +
                "rate_per_kg INTEGER," +
                "unit TEXT," +
                "trend_text TEXT)");

        db.execSQL("CREATE TABLE vouchers (" +
                "voucher_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "brand TEXT," +
                "discount_text TEXT," +
                "title TEXT," +
                "cost_points INTEGER," +
                "code TEXT," +
                "is_redeemed INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE cart_items (" +
                "scrap_id INTEGER PRIMARY KEY," +
                "scrap_name TEXT," +
                "emoji TEXT," +
                "rate_per_kg INTEGER," +
                "weight_kg REAL)");

        db.execSQL("CREATE TABLE pickups (" +
                "request_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_id INTEGER," +
                "customer_name TEXT," +
                "customer_phone TEXT," +
                "pickup_address TEXT," +
                "items_summary TEXT," +
                "est_weight_kg REAL," +
                "est_amount INTEGER," +
                "actual_weight_kg REAL," +
                "final_amount INTEGER," +
                "status TEXT," +
                "rider_name TEXT," +
                "rider_vehicle TEXT," +
                "factory_name TEXT," +
                "payment_method TEXT," +
                "txn_ref TEXT," +
                "date_time TEXT)");

        db.execSQL("CREATE TABLE session (id INTEGER PRIMARY KEY, user_id INTEGER)");
        db.execSQL("INSERT OR REPLACE INTO session (id, user_id) VALUES (1, -1)");

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        upsertSeedUser(db, "Admin", "03000000000", "admin@kabarix.pk", "admin123", "Admin", "Karachi HQ", "", 1, 0);
        upsertSeedUser(db, "Ahmed Khan", "03009876543", "ahmed@kabarix.pk", "rider123", "Rider", "Gulistan-e-Johar, Karachi", "Suzuki Loader - KHI-4821", 1, 150);
        upsertSeedUser(db, "Bilal Raza", "03214445566", "bilal@kabarix.pk", "rider123", "Rider", "North Nazimabad, Karachi", "Loader Rickshaw - KHI-9912", 1, 80);
        upsertSeedUser(db, "Urooj Tasleem", "03001234567", "urooj@example.com", "123456", "Customer", "House 12, Block 5, Gulshan-e-Iqbal, Karachi", "", 1, 240);

        insertScrap(db, "Newspaper / Raddi", "📰", 55, "kg", "+3%");
        insertScrap(db, "Cardboard / Carton", "📦", 38, "kg", "Stable");
        insertScrap(db, "PET Plastic Bottles", "🧴", 65, "kg", "+5%");
        insertScrap(db, "Copper Wire", "🔌", 1850, "kg", "+8%");
        insertScrap(db, "Aluminum Cans", "🥫", 420, "kg", "+2%");
        insertScrap(db, "Iron / Loha", "⚙️", 145, "kg", "-1%");
        insertScrap(db, "Glass / Sheesha", "🍾", 35, "kg", "+2%");
        insertScrap(db, "E-Waste / Electronics", "💻", 320, "kg", "+6%");

        insertVoucher(db, "Foodpanda", "Rs. 250 OFF", "Grocery & Food Voucher", 120, "KBX-FP250", 0);
        insertVoucher(db, "Daraz", "15% OFF", "Home Essentials Coupon", 200, "KBX-DRZ15", 0);
        insertVoucher(db, "Bykea", "Rs. 150 OFF", "Ride Discount Code", 100, "KBX-BYK150", 0);
    }

    private void upsertSeedUser(SQLiteDatabase db, String name, String phone, String email, String pass,
                                String role, String address, String vehicle, int approved, int points) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("phone", phone);
        cv.put("email", email);
        cv.put("password", pass);
        cv.put("role", role);
        cv.put("address", address);
        cv.put("vehicle_no", vehicle);
        cv.put("is_approved", approved);
        cv.put("eco_points", points);
        db.insertWithOnConflict("users", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private void insertScrap(SQLiteDatabase db, String name, String emoji, int rate, String unit, String trend) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("emoji", emoji);
        cv.put("rate_per_kg", rate);
        cv.put("unit", unit);
        cv.put("trend_text", trend);
        db.insert("scrap_rates", null, cv);
    }

    private void insertVoucher(SQLiteDatabase db, String brand, String discount, String title,
                               int cost, String code, int redeemed) {
        ContentValues cv = new ContentValues();
        cv.put("brand", brand);
        cv.put("discount_text", discount);
        cv.put("title", title);
        cv.put("cost_points", cost);
        cv.put("code", code);
        cv.put("is_redeemed", redeemed);
        db.insert("vouchers", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS scrap_rates");
        db.execSQL("DROP TABLE IF EXISTS vouchers");
        db.execSQL("DROP TABLE IF EXISTS cart_items");
        db.execSQL("DROP TABLE IF EXISTS pickups");
        db.execSQL("DROP TABLE IF EXISTS session");
        onCreate(db);
    }

    public int getLoggedInUserId() {
        Cursor c = getReadableDatabase().rawQuery("SELECT user_id FROM session WHERE id = 1", null);
        try {
            if (c.moveToFirst()) return c.getInt(0);
            return -1;
        } finally {
            c.close();
        }
    }

    public void setLoggedInUserId(int userId) {
        ContentValues cv = new ContentValues();
        cv.put("id", 1);
        cv.put("user_id", userId);
        getWritableDatabase().insertWithOnConflict("session", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public KabariXDataStore.UserModel mapUserCursor(Cursor c) {
        return new KabariXDataStore.UserModel(
                c.getInt(0),
                c.getString(1),
                c.getString(2),
                c.getString(3),
                c.getString(4),
                c.getString(5),
                c.getString(6),
                c.getString(7),
                c.getInt(8) == 1,
                c.getInt(9)
        );
    }

    public KabariXDataStore.UserModel getUserById(int userId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM users WHERE user_id = ? LIMIT 1",
                new String[]{String.valueOf(userId)});
        try {
            if (c.moveToFirst()) return mapUserCursor(c);
            return null;
        } finally {
            c.close();
        }
    }

    // Phone ya Email dono se login support karta hai (case-insensitive email, trimmed input)
    public KabariXDataStore.UserModel loginUser(String identifier, String password) {
        KabariXDataStore.lastAuthError = "";
        String idTrim = identifier == null ? "" : identifier.trim();
        String passTrim = password == null ? "" : password.trim();

        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM users WHERE (phone = ? OR LOWER(email) = LOWER(?)) AND password = ? LIMIT 1",
                new String[]{idTrim, idTrim, passTrim});
        try {
            if (c.moveToFirst()) {
                KabariXDataStore.UserModel u = mapUserCursor(c);
                if ("Rider".equalsIgnoreCase(u.role) && !u.isApproved) {
                    KabariXDataStore.lastAuthError = "Apka account admin ki taraf se block hai, aap uss se contact karein.";
                    return null;
                }
                return u;
            }
            KabariXDataStore.lastAuthError = "Incorrect phone/email or password.";
            return null;
        } finally {
            c.close();
        }
    }

    public KabariXDataStore.UserModel registerCustomer(String name, String phone, String password, String address) {
        SQLiteDatabase db = getWritableDatabase();
        String p = phone == null ? "" : phone.trim();
        Cursor exists = db.rawQuery("SELECT user_id FROM users WHERE phone = ? LIMIT 1", new String[]{p});
        try {
            if (exists.moveToFirst()) return null;
        } finally {
            exists.close();
        }

        ContentValues cv = new ContentValues();
        cv.put("name", name != null ? name.trim() : "");
        cv.put("phone", p);
        cv.put("email", "");
        cv.put("password", password != null ? password.trim() : "");
        cv.put("role", "Customer");
        cv.put("address", address != null ? address.trim() : "");
        cv.put("vehicle_no", "");
        cv.put("is_approved", 1);
        cv.put("eco_points", 50);

        long id = db.insert("users", null, cv);
        if (id == -1) return null;
        return getUserById((int) id);
    }

    public void updateUser(KabariXDataStore.UserModel u) {
        ContentValues cv = new ContentValues();
        cv.put("name", u.name);
        cv.put("phone", u.phone);
        cv.put("email", u.email);
        cv.put("password", u.password);
        cv.put("role", u.role);
        cv.put("address", u.address);
        cv.put("vehicle_no", u.vehicleNo);
        cv.put("is_approved", u.isApproved ? 1 : 0);
        cv.put("eco_points", u.ecoPoints);
        getWritableDatabase().update("users", cv, "user_id = ?", new String[]{String.valueOf(u.userId)});
    }

    public List<KabariXDataStore.UserModel> getAllUsers() {
        List<KabariXDataStore.UserModel> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM users ORDER BY user_id ASC", null);
        try {
            while (c.moveToNext()) out.add(mapUserCursor(c));
        } finally {
            c.close();
        }
        return out;
    }

    private void ensureDefaultScrapTypes() {
        try {
            SQLiteDatabase db = getWritableDatabase();
            Cursor c1 = db.rawQuery("SELECT COUNT(*) FROM scrap_rates WHERE LOWER(name) LIKE '%glass%' OR LOWER(name) LIKE '%sheesha%'", null);
            boolean hasGlass = false;
            try {
                if (c1.moveToFirst()) hasGlass = c1.getInt(0) > 0;
            } finally {
                c1.close();
            }
            if (!hasGlass) {
                insertScrap(db, "Glass / Sheesha", "🍾", 35, "kg", "+2%");
            }

            Cursor c2 = db.rawQuery("SELECT COUNT(*) FROM scrap_rates WHERE LOWER(name) LIKE '%e-waste%' OR LOWER(name) LIKE '%ewaste%' OR LOWER(name) LIKE '%electronic%'", null);
            boolean hasEwaste = false;
            try {
                if (c2.moveToFirst()) hasEwaste = c2.getInt(0) > 0;
            } finally {
                c2.close();
            }
            if (!hasEwaste) {
                insertScrap(db, "E-Waste / Electronics", "💻", 320, "kg", "+6%");
            }
        } catch (Exception ignored) {
        }
    }

    public List<KabariXDataStore.ScrapTypeModel> getAllScrapTypes() {
        ensureDefaultScrapTypes();
        List<KabariXDataStore.ScrapTypeModel> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM scrap_rates ORDER BY scrap_id ASC", null);
        try {
            while (c.moveToNext()) {
                out.add(new KabariXDataStore.ScrapTypeModel(
                        c.getInt(0), c.getString(1), c.getString(2),
                        c.getInt(3), c.getString(4), c.getString(5)
                ));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public void updateScrapRate(int scrapId, int newRate) {
        ContentValues cv = new ContentValues();
        cv.put("rate_per_kg", newRate);
        getWritableDatabase().update("scrap_rates", cv, "scrap_id = ?", new String[]{String.valueOf(scrapId)});
    }

    public long addScrapType(String name, String emoji, int ratePerKg, String unit, String trendText) {
        ContentValues cv = new ContentValues();
        cv.put("name", name != null ? name.trim() : "");
        cv.put("emoji", (emoji != null && !emoji.trim().isEmpty()) ? emoji.trim() : "♻️");
        cv.put("rate_per_kg", ratePerKg);
        cv.put("unit", (unit != null && !unit.trim().isEmpty()) ? unit.trim() : "kg");
        cv.put("trend_text", (trendText != null && !trendText.trim().isEmpty()) ? trendText.trim() : "Stable");
        return getWritableDatabase().insert("scrap_rates", null, cv);
    }

    public void updateScrapType(KabariXDataStore.ScrapTypeModel s) {
        ContentValues cv = new ContentValues();
        cv.put("name", s.name);
        cv.put("emoji", s.emoji);
        cv.put("rate_per_kg", s.ratePerKg);
        cv.put("unit", s.unit);
        cv.put("trend_text", s.trendText);
        getWritableDatabase().update("scrap_rates", cv, "scrap_id = ?", new String[]{String.valueOf(s.scrapId)});
    }

    public void deleteScrapType(int scrapId) {
        getWritableDatabase().delete("scrap_rates", "scrap_id = ?", new String[]{String.valueOf(scrapId)});
    }

    public List<KabariXDataStore.VoucherModel> getAllVouchers() {
        List<KabariXDataStore.VoucherModel> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM vouchers ORDER BY voucher_id ASC", null);
        try {
            while (c.moveToNext()) {
                out.add(new KabariXDataStore.VoucherModel(
                        c.getInt(0), c.getString(1), c.getString(2), c.getString(3),
                        c.getInt(4), c.getString(5), c.getInt(6) == 1
                ));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public void markVoucherRedeemed(int voucherId) {
        ContentValues cv = new ContentValues();
        cv.put("is_redeemed", 1);
        getWritableDatabase().update("vouchers", cv, "voucher_id = ?", new String[]{String.valueOf(voucherId)});
    }

    public long addVoucher(String brand, String discountText, String title, int costPoints, String code) {
        ContentValues cv = new ContentValues();
        cv.put("brand", brand != null ? brand.trim() : "");
        cv.put("discount_text", discountText != null ? discountText.trim() : "");
        cv.put("title", title != null ? title.trim() : "");
        cv.put("cost_points", costPoints);
        cv.put("code", code != null ? code.trim().toUpperCase(java.util.Locale.US) : "");
        cv.put("is_redeemed", 0);
        return getWritableDatabase().insert("vouchers", null, cv);
    }

    public void updateVoucher(KabariXDataStore.VoucherModel v) {
        ContentValues cv = new ContentValues();
        cv.put("brand", v.brand);
        cv.put("discount_text", v.discountText);
        cv.put("title", v.title);
        cv.put("cost_points", v.costPoints);
        cv.put("code", v.code);
        cv.put("is_redeemed", v.isRedeemed ? 1 : 0);
        getWritableDatabase().update("vouchers", cv, "voucher_id = ?", new String[]{String.valueOf(v.voucherId)});
    }

    public void deleteVoucher(int voucherId) {
        getWritableDatabase().delete("vouchers", "voucher_id = ?", new String[]{String.valueOf(voucherId)});
    }

    public List<KabariXDataStore.CartItem> getCartItems() {
        List<KabariXDataStore.CartItem> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cart_items", null);
        try {
            while (c.moveToNext()) {
                out.add(new KabariXDataStore.CartItem(
                        c.getInt(0), c.getString(1), c.getString(2), c.getInt(3), c.getDouble(4)
                ));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public void upsertCartItem(KabariXDataStore.CartItem item) {
        String resolvedName = (item.scrapName != null && !item.scrapName.isEmpty()) ? item.scrapName : item.name;
        ContentValues cv = new ContentValues();
        cv.put("scrap_id", item.scrapId);
        cv.put("scrap_name", resolvedName);
        cv.put("emoji", item.emoji);
        cv.put("rate_per_kg", item.ratePerKg);
        cv.put("weight_kg", item.weightKg);
        getWritableDatabase().insertWithOnConflict("cart_items", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void removeCartItem(int scrapId) {
        getWritableDatabase().delete("cart_items", "scrap_id = ?", new String[]{String.valueOf(scrapId)});
    }

    public void deleteCartItem(int scrapId) {
        removeCartItem(scrapId);
    }

    public void clearCart() {
        getWritableDatabase().delete("cart_items", null, null);
    }

    public int nextPickupId() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(MAX(request_id), 0) + 1 FROM pickups", null);
        try {
            if (c.moveToFirst()) return c.getInt(0);
            return 1;
        } finally {
            c.close();
        }
    }

    public long insertPickup(KabariXDataStore.PickupRequestModel req) {
        ContentValues cv = new ContentValues();
        cv.put("customer_id", req.customerId);
        cv.put("customer_name", req.customerName);
        cv.put("customer_phone", req.customerPhone);
        cv.put("pickup_address", req.pickupAddress);
        cv.put("items_summary", req.itemsSummary);
        cv.put("est_weight_kg", req.estWeightKg);
        cv.put("est_amount", req.estAmount);
        cv.put("actual_weight_kg", req.actualWeightKg);
        cv.put("final_amount", req.finalAmount);
        cv.put("status", req.status);
        cv.put("rider_name", req.riderName);
        cv.put("rider_vehicle", req.riderVehicle);
        cv.put("factory_name", req.factoryName);
        cv.put("payment_method", req.paymentMethod);
        cv.put("txn_ref", req.txnRef);
        cv.put("date_time", req.dateTime);
        return getWritableDatabase().insert("pickups", null, cv);
    }

    public void updatePickupStatus(int requestId, String status) {
        ContentValues cv = new ContentValues();
        cv.put("status", status);
        getWritableDatabase().update("pickups", cv, "request_id = ?", new String[]{String.valueOf(requestId)});
    }

    public void completePickup(KabariXDataStore.PickupRequestModel req) {
        ContentValues cv = new ContentValues();
        cv.put("actual_weight_kg", req.actualWeightKg);
        cv.put("final_amount", req.finalAmount);
        cv.put("status", req.status);
        cv.put("rider_name", req.riderName);
        cv.put("rider_vehicle", req.riderVehicle);
        cv.put("factory_name", req.factoryName);
        cv.put("txn_ref", req.txnRef);
        getWritableDatabase().update("pickups", cv, "request_id = ?", new String[]{String.valueOf(req.requestId)});
    }

    private void normalizeLegacyPickups() {
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.execSQL("UPDATE pickups SET payment_method = status, status = 'Pending', " +
                    "rider_name = CASE WHEN rider_name = 'Pending' THEN '' ELSE rider_name END, " +
                    "rider_vehicle = CASE WHEN rider_vehicle = 'Waiting for Rider' THEN '' ELSE rider_vehicle END " +
                    "WHERE status IN ('Cash', 'JazzCash', 'EasyPaisa')");
        } catch (Exception ignored) {
        }
    }

    public List<KabariXDataStore.PickupRequestModel> getAllPickups() {
        normalizeLegacyPickups();
        List<KabariXDataStore.PickupRequestModel> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM pickups ORDER BY request_id DESC", null);
        try {
            while (c.moveToNext()) {
                KabariXDataStore.PickupRequestModel p = new KabariXDataStore.PickupRequestModel(
                        c.getInt(1), c.getString(2), c.getString(3), c.getString(4),
                        c.getString(5), c.getDouble(6), c.getInt(7), c.getString(10),
                        c.getString(11), c.getString(12), c.getString(13), c.getString(14),
                        c.getString(16)
                );
                p.requestId = c.getInt(0);
                p.actualWeightKg = c.getDouble(8);
                p.finalAmount = c.getInt(9);
                p.txnRef = c.getString(15);
                out.add(p);
            }
        } finally {
            c.close();
        }
        return out;
    }
}