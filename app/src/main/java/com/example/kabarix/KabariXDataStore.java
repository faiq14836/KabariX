package com.example.kabarix;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KabariXDataStore {

    public static String lastAuthError = "";
    public static UserModel currentUser = null;

    public static List<UserModel> users = new ArrayList<>();
    public static List<ScrapTypeModel> scrapTypes = new ArrayList<>();
    public static List<VoucherModel> vouchers = new ArrayList<>();
    public static List<PickupRequestModel> pickupRequests = new ArrayList<>();
    public static List<String> factories = new ArrayList<>(Arrays.asList(
            "Karachi Paper & Board Mill",
            "Korangi Metal & Copper Smelter",
            "SITE Polymer & PET Recycler",
            "Landhi E-Waste & Battery Hub"
    ));

    private static KabariXDbHelper dbHelper;

    public static KabariXDbHelper db(Context context) {
        if (dbHelper == null) {
            dbHelper = new KabariXDbHelper(context.getApplicationContext());
        }
        return dbHelper;
    }

    public static void init() {
        if (factories == null || factories.isEmpty()) {
            factories = new ArrayList<>(Arrays.asList(
                    "Karachi Paper & Board Mill",
                    "Korangi Metal & Copper Smelter",
                    "SITE Polymer & PET Recycler",
                    "Landhi E-Waste & Battery Hub"
            ));
        }
    }

    public static void init(Context context) {
        init();
        syncFromDb(context);
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    private static final String PREFS_NAME = "kabarix_prefs";

    public static int getCommissionPercent(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt("commission_percent", 10);
    }

    public static void setCommissionPercent(Context context, int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("commission_percent", clamped)
                .apply();
    }

    public static boolean isRiderOnline(Context context, int userId) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean("rider_online_" + userId, true);
    }

    public static void setRiderOnline(Context context, int userId, boolean online) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("rider_online_" + userId, online)
                .apply();
    }

    public static boolean isRiderPrefEnabled(Context context, int userId, String key, boolean defValue) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean("rider_" + key + "_" + userId, defValue);
    }

    public static void setRiderPrefEnabled(Context context, int userId, String key, boolean value) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("rider_" + key + "_" + userId, value)
                .apply();
    }

    public static int getRiderRadiusKm(Context context, int userId) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt("rider_radius_" + userId, 10);
    }

    public static void setRiderRadiusKm(Context context, int userId, int radiusKm) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("rider_radius_" + userId, radiusKm)
                .apply();
    }

    public static int getMinPickupKg(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt("min_pickup_kg", 2);
    }

    public static void setMinPickupKg(Context context, int kg) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("min_pickup_kg", Math.max(1, kg))
                .apply();
    }

    public static int getEcoPointsPerKg(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt("eco_points_per_kg", 10);
    }

    public static void setEcoPointsPerKg(Context context, int pts) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("eco_points_per_kg", Math.max(1, pts))
                .apply();
    }

    public static String getSupportPhone(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString("support_phone", "0300-0000000");
    }

    public static void setSupportPhone(Context context, String phone) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("support_phone", phone != null ? phone.trim() : "0300-0000000")
                .apply();
    }

    public static String getSupportEmail(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString("support_email", "support@kabarix.pk");
    }

    public static void setSupportEmail(Context context, String email) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("support_email", email != null ? email.trim() : "support@kabarix.pk")
                .apply();
    }

    public static boolean isAutoApproveRiders(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean("auto_approve_riders", false);
    }

    public static void setAutoApproveRiders(Context context, boolean enabled) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("auto_approve_riders", enabled)
                .apply();
    }

    public static boolean isMaintenanceMode(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean("maintenance_mode", false);
    }

    public static void setMaintenanceMode(Context context, boolean enabled) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("maintenance_mode", enabled)
                .apply();
    }

    public static void syncFromDb(Context context) {
        init();
        KabariXDbHelper helper = db(context);
        users = helper.getAllUsers();
        scrapTypes = helper.getAllScrapTypes();
        vouchers = helper.getAllVouchers();
        pickupRequests = helper.getAllPickups();
        int loggedId = helper.getLoggedInUserId();
        if (loggedId != -1) {
            currentUser = helper.getUserById(loggedId);
        }
    }

    public static class UserModel {
        public int userId;
        public String name = "";
        public String phone = "";
        public String email = "";
        public String password = "";
        public String role = "Customer";
        public String address = "";
        public String vehicleNo = "";
        public boolean isApproved = true;
        public int ecoPoints = 0;

        public UserModel() {
        }

        public UserModel(int userId, String name, String phone, String email, String password,
                         String role, String address, String vehicleNo, boolean isApproved, int ecoPoints) {
            this.userId = userId;
            this.name = name != null ? name : "";
            this.phone = phone != null ? phone : "";
            this.email = email != null ? email : "";
            this.password = password != null ? password : "";
            this.role = role != null ? role : "Customer";
            this.address = address != null ? address : "";
            this.vehicleNo = vehicleNo != null ? vehicleNo : "";
            this.isApproved = isApproved;
            this.ecoPoints = ecoPoints;
        }
    }

    public static class ScrapTypeModel {
        public int scrapId;
        public String name = "";
        public String emoji = "♻️";
        public int ratePerKg;
        public String unit = "kg";
        public String trendText = "Stable";

        public ScrapTypeModel() {
        }

        public ScrapTypeModel(int scrapId, String name, String emoji, int ratePerKg, String unit) {
            this.scrapId = scrapId;
            this.name = name != null ? name : "";
            this.emoji = emoji != null ? emoji : "♻️";
            this.ratePerKg = ratePerKg;
            this.unit = unit != null ? unit : "kg";
        }

        public ScrapTypeModel(int scrapId, String name, String emoji, int ratePerKg, String unit, String trendText) {
            this(scrapId, name, emoji, ratePerKg, unit);
            this.trendText = trendText != null ? trendText : "Stable";
        }
    }

    public static class VoucherModel {
        public int voucherId;
        public int id;
        public String brand = "";
        public String discountText = "";
        public String title = "";
        public int costPoints;
        public String code = "";
        public boolean isRedeemed;

        public VoucherModel() {
        }

        public VoucherModel(int voucherId, String brand, String discountText, String title,
                            int costPoints, String code, boolean isRedeemed) {
            this.voucherId = voucherId;
            this.id = voucherId;
            this.brand = brand != null ? brand : "";
            this.discountText = discountText != null ? discountText : "";
            this.title = title != null ? title : "";
            this.costPoints = costPoints;
            this.code = code != null ? code : "";
            this.isRedeemed = isRedeemed;
        }
    }

    public static class CartItem {
        public int scrapId;
        public String name = "";
        public String scrapName = "";
        public String emoji = "♻️";
        public int ratePerKg;
        public double weightKg;

        public CartItem() {
        }

        public CartItem(int scrapId, String name, String emoji, int ratePerKg, double weightKg) {
            this.scrapId = scrapId;
            this.name = name != null ? name : "";
            this.scrapName = this.name;
            this.emoji = emoji != null ? emoji : "♻️";
            this.ratePerKg = ratePerKg;
            this.weightKg = weightKg;
        }

        public double getSubtotal() {
            return ratePerKg * weightKg;
        }
    }

    public static class PickupRequestModel {
        public int requestId;
        public int customerId;
        public String customerName = "";
        public String customerPhone = "";
        public String pickupAddress = "";
        public String itemsSummary = "";
        public double estWeightKg;
        public int estAmount;
        public double actualWeightKg;
        public int finalAmount;
        public String status = "Pending";
        public String riderName = "";
        public String riderVehicle = "";
        public String factoryName = "";
        public String paymentMethod = "Cash";
        public String txnRef = "";
        public String dateTime = "";
        public String createdAt = "";

        public PickupRequestModel() {
        }

        public PickupRequestModel(int customerId, String customerName, String customerPhone,
                                  String pickupAddress, String itemsSummary, double estWeightKg,
                                  int estAmount, String status, String riderName, String riderVehicle,
                                  String factoryName, String paymentMethod, String dateTime) {
            this.customerId = customerId;
            this.customerName = customerName != null ? customerName : "";
            this.customerPhone = customerPhone != null ? customerPhone : "";
            this.pickupAddress = pickupAddress != null ? pickupAddress : "";
            this.itemsSummary = itemsSummary != null ? itemsSummary : "";
            this.estWeightKg = estWeightKg;
            this.estAmount = estAmount;
            this.finalAmount = estAmount;
            this.status = status != null ? status : "Pending";
            this.riderName = riderName != null ? riderName : "";
            this.riderVehicle = riderVehicle != null ? riderVehicle : "";
            this.factoryName = factoryName != null ? factoryName : "";
            this.paymentMethod = paymentMethod != null ? paymentMethod : "Cash";
            this.dateTime = dateTime != null ? dateTime : "";
            this.createdAt = this.dateTime;
        }
    }
}