package com.example.kabarix;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RiderDashboardActivity extends AppCompatActivity {

    LinearLayout riderHeader, tabRiderActive, tabRiderHistory, containerRiderCommissionRides;
    LinearLayout rowRiderRadius, rowRiderChangePass, rowRiderSupport;
    ScrollView tabRiderCommission, tabRiderProfile;
    BottomNavigationView riderBottomNav;

    TextView txtRiderInitials, txtRiderHeaderSub, txtRiderOnlineChip;
    TextView txtActiveQueueCount, txtActiveCommLabel, txtActiveCommissionPreview, txtEmptyActivePickups;
    TextView txtRiderHistorySummary;
    TextView txtRiderCommissionTotal, txtRiderVolumeStat, txtRiderGrossPayouts, txtRiderCompletedOrders, txtRiderAvgCommission;
    TextView txtRiderProfileAvatar, txtRiderProfileName, txtRiderProfileMeta, txtRiderZone, txtRiderApprovalStatus;
    TextView txtRiderAvailabilitySub, txtRiderRadiusValue;

    MaterialCardView cardRiderOfflineBanner;
    MaterialButton btnQuickGoOnline, btnSetRiderOnline, btnSetRiderOffline, btnEditRiderProfile, btnSwitchRoleRider;
    MaterialSwitch swRiderOnline, swRiderNotifs, swRiderSound, swRiderDarkMode;

    RecyclerView rvRiderActivePickups, rvRiderHistoryPickups;
    List<KabariXDataStore.PickupRequestModel> activeList = new ArrayList<>();
    List<KabariXDataStore.PickupRequestModel> historyList = new ArrayList<>();
    List<KabariXDataStore.PickupRequestModel> myCompletedList = new ArrayList<>();

    NumberFormat fmt = NumberFormat.getNumberInstance(Locale.US);
    private int commissionPercent = 10;
    private boolean bindingSwitches = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rider_dashboard);

        KabariXDataStore.syncFromDb(this);
        if (KabariXDataStore.currentUser == null) {
            for (KabariXDataStore.UserModel u : KabariXDataStore.users) {
                if ("Rider".equalsIgnoreCase(u.role)) {
                    KabariXDataStore.currentUser = u;
                    break;
                }
            }
        }

        riderHeader = findViewById(R.id.riderHeader);
        riderBottomNav = findViewById(R.id.riderBottomNav);
        applySystemBarInsets();

        tabRiderActive = findViewById(R.id.tabRiderActive);
        tabRiderHistory = findViewById(R.id.tabRiderHistory);
        tabRiderCommission = findViewById(R.id.tabRiderCommission);
        tabRiderProfile = findViewById(R.id.tabRiderProfile);

        txtRiderInitials = findViewById(R.id.txtRiderInitials);
        txtRiderHeaderSub = findViewById(R.id.txtRiderHeaderSub);
        txtRiderOnlineChip = findViewById(R.id.txtRiderOnlineChip);

        txtActiveQueueCount = findViewById(R.id.txtActiveQueueCount);
        txtActiveCommLabel = findViewById(R.id.txtActiveCommLabel);
        txtActiveCommissionPreview = findViewById(R.id.txtActiveCommissionPreview);
        txtEmptyActivePickups = findViewById(R.id.txtEmptyActivePickups);
        cardRiderOfflineBanner = findViewById(R.id.cardRiderOfflineBanner);
        btnQuickGoOnline = findViewById(R.id.btnQuickGoOnline);
        rvRiderActivePickups = findViewById(R.id.rvRiderActivePickups);

        txtRiderHistorySummary = findViewById(R.id.txtRiderHistorySummary);
        rvRiderHistoryPickups = findViewById(R.id.rvRiderHistoryPickups);

        txtRiderCommissionTotal = findViewById(R.id.txtRiderCommissionTotal);
        txtRiderVolumeStat = findViewById(R.id.txtRiderVolumeStat);
        txtRiderGrossPayouts = findViewById(R.id.txtRiderGrossPayouts);
        txtRiderCompletedOrders = findViewById(R.id.txtRiderCompletedOrders);
        txtRiderAvgCommission = findViewById(R.id.txtRiderAvgCommission);
        containerRiderCommissionRides = findViewById(R.id.containerRiderCommissionRides);

        txtRiderProfileAvatar = findViewById(R.id.txtRiderProfileAvatar);
        txtRiderProfileName = findViewById(R.id.txtRiderProfileName);
        txtRiderProfileMeta = findViewById(R.id.txtRiderProfileMeta);
        txtRiderZone = findViewById(R.id.txtRiderZone);
        txtRiderApprovalStatus = findViewById(R.id.txtRiderApprovalStatus);
        txtRiderAvailabilitySub = findViewById(R.id.txtRiderAvailabilitySub);

        swRiderOnline = findViewById(R.id.swRiderOnline);
        btnSetRiderOnline = findViewById(R.id.btnSetRiderOnline);
        btnSetRiderOffline = findViewById(R.id.btnSetRiderOffline);
        btnEditRiderProfile = findViewById(R.id.btnEditRiderProfile);
        btnSwitchRoleRider = findViewById(R.id.btnSwitchRoleRider);

        swRiderNotifs = findViewById(R.id.swRiderNotifs);
        swRiderSound = findViewById(R.id.swRiderSound);
        swRiderDarkMode = findViewById(R.id.swRiderDarkMode);
        rowRiderRadius = findViewById(R.id.rowRiderRadius);
        txtRiderRadiusValue = findViewById(R.id.txtRiderRadiusValue);
        rowRiderChangePass = findViewById(R.id.rowRiderChangePass);
        rowRiderSupport = findViewById(R.id.rowRiderSupport);

        rvRiderActivePickups.setLayoutManager(new LinearLayoutManager(this));
        rvRiderHistoryPickups.setLayoutManager(new LinearLayoutManager(this));

        setupProfileAndSettingsListeners();

        riderBottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            tabRiderActive.setVisibility(id == R.id.nav_rider_active ? View.VISIBLE : View.GONE);
            tabRiderHistory.setVisibility(id == R.id.nav_rider_history ? View.VISIBLE : View.GONE);
            tabRiderCommission.setVisibility(id == R.id.nav_rider_commission ? View.VISIBLE : View.GONE);
            tabRiderProfile.setVisibility(id == R.id.nav_rider_profile ? View.VISIBLE : View.GONE);
            refreshAll();
            return true;
        });

        refreshAll();
    }

    private int currentRiderId() {
        return KabariXDataStore.currentUser != null ? KabariXDataStore.currentUser.userId : -1;
    }

    private void setupProfileAndSettingsListeners() {
        btnQuickGoOnline.setOnClickListener(v -> updateOnlineState(true));
        btnSetRiderOnline.setOnClickListener(v -> updateOnlineState(true));
        btnSetRiderOffline.setOnClickListener(v -> updateOnlineState(false));

        swRiderOnline.setOnCheckedChangeListener((btn, checked) -> {
            if (bindingSwitches) return;
            updateOnlineState(checked);
        });

        swRiderNotifs.setOnCheckedChangeListener((btn, checked) -> {
            if (bindingSwitches) return;
            KabariXDataStore.setRiderPrefEnabled(this, currentRiderId(), "notifs", checked);
            Toast.makeText(this, checked ? "Pickup notifications enabled" : "Notifications muted", Toast.LENGTH_SHORT).show();
        });

        swRiderSound.setOnCheckedChangeListener((btn, checked) -> {
            if (bindingSwitches) return;
            KabariXDataStore.setRiderPrefEnabled(this, currentRiderId(), "sound", checked);
            Toast.makeText(this, checked ? "Order sound alerts ON" : "Order sound alerts OFF", Toast.LENGTH_SHORT).show();
        });

        swRiderDarkMode.setOnCheckedChangeListener((btn, checked) -> {
            if (bindingSwitches) return;
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        rowRiderRadius.setOnClickListener(v -> showRadiusDialog());
        btnEditRiderProfile.setOnClickListener(v -> showEditRiderProfileDialog());
        rowRiderChangePass.setOnClickListener(v -> showChangePasswordDialog());
        rowRiderSupport.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Rider Dispatch Support")
                .setMessage("Helpline: " + KabariXDataStore.getSupportPhone(this)
                        + "\nEmail: " + KabariXDataStore.getSupportEmail(this)
                        + "\n\nHours: Mon - Sun, 8:00 AM - 10:00 PM\nKarachi HQ • Gulshan-e-Iqbal")
                .setPositiveButton("OK", null)
                .show());

        btnSwitchRoleRider.setOnClickListener(v -> {
            KabariXDataStore.currentUser = null;
            KabariXDataStore.db(this).setLoggedInUserId(-1);
            Intent i = new Intent(this, CustomerDashboardActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });
    }

    private void updateOnlineState(boolean online) {
        KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
        if (rider != null && !rider.isApproved && online) {
            Toast.makeText(this, "Account pending admin approval", Toast.LENGTH_SHORT).show();
            refreshAll();
            return;
        }
        KabariXDataStore.setRiderOnline(this, currentRiderId(), online);
        Toast.makeText(this,
                online ? "You are now ONLINE and ready for pickups!" : "You are now OFFLINE.",
                Toast.LENGTH_SHORT).show();
        refreshAll();
    }

    private void showRadiusDialog() {
        String[] options = {"5 km", "10 km", "15 km", "25 km"};
        int[] values = {5, 10, 15, 25};
        int cur = KabariXDataStore.getRiderRadiusKm(this, currentRiderId());
        int checked = 1;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == cur) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle("Pickup Coverage Radius")
                .setSingleChoiceItems(options, checked, (d, which) -> {
                    KabariXDataStore.setRiderRadiusKm(this, currentRiderId(), values[which]);
                    txtRiderRadiusValue.setText(options[which]);
                    d.dismiss();
                    Toast.makeText(this, "Coverage radius set to " + options[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditRiderProfileDialog() {
        KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
        if (rider == null) return;

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText etName = new EditText(this);
        etName.setHint("Full Name");
        etName.setText(rider.name);

        EditText etVehicle = new EditText(this);
        etVehicle.setHint("Vehicle & Plate No.");
        etVehicle.setText(rider.vehicleNo);

        EditText etZone = new EditText(this);
        etZone.setHint("Zone / Area");
        etZone.setText(rider.address);

        form.addView(etName);
        form.addView(etVehicle);
        form.addView(etZone);

        new AlertDialog.Builder(this)
                .setTitle("Edit Rider Profile")
                .setView(form)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = etName.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    rider.name = newName;
                    rider.vehicleNo = etVehicle.getText().toString().trim();
                    rider.address = etZone.getText().toString().trim();
                    KabariXDataStore.db(this).updateUser(rider);
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                    refreshAll();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showChangePasswordDialog() {
        KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
        if (rider == null) return;

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText etOld = new EditText(this);
        etOld.setHint("Current Password");
        etOld.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText etNew = new EditText(this);
        etNew.setHint("New Password");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        form.addView(etOld);
        form.addView(etNew);

        new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setView(form)
                .setPositiveButton("Update", (d, w) -> {
                    String oldP = etOld.getText().toString().trim();
                    String newP = etNew.getText().toString().trim();
                    if (!oldP.equals(rider.password)) {
                        Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newP.length() < 4) {
                        Toast.makeText(this, "New password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    rider.password = newP;
                    KabariXDataStore.db(this).updateUser(rider);
                    Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applySystemBarInsets() {
        int dp16 = dp(16);
        int dp12 = dp(12);
        ViewCompat.setOnApplyWindowInsetsListener(riderHeader, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(dp16, bars.top + dp12, dp16, dp12);
            return insets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(riderBottomNav, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });
    }

    private void refreshAll() {
        KabariXDataStore.syncFromDb(this);
        commissionPercent = KabariXDataStore.getCommissionPercent(this);
        KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
        String riderName = rider != null ? rider.name : "Ahmed Khan";
        String vehicle = rider != null && !rider.vehicleNo.isEmpty() ? rider.vehicleNo : "Suzuki Loader";
        int rId = currentRiderId();
        boolean isApproved = rider == null || rider.isApproved;
        boolean isOnline = isApproved && KabariXDataStore.isRiderOnline(this, rId);

        String[] parts = riderName.trim().split("\\s+");
        String initials = parts.length >= 2
                ? (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase()
                : riderName.substring(0, Math.min(2, riderName.length())).toUpperCase();

        txtRiderInitials.setText(initials);
        txtRiderHeaderSub.setText(vehicle + " • Karachi");

        if (!isApproved) {
            txtRiderOnlineChip.setText("● PENDING");
            txtRiderOnlineChip.setTextColor(Color.parseColor("#92400E"));
        } else if (isOnline) {
            txtRiderOnlineChip.setText("● ONLINE");
            txtRiderOnlineChip.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        } else {
            txtRiderOnlineChip.setText("● OFFLINE");
            txtRiderOnlineChip.setTextColor(ContextCompat.getColor(this, R.color.kbx_danger));
        }

        cardRiderOfflineBanner.setVisibility(isApproved && !isOnline ? View.VISIBLE : View.GONE);

        activeList.clear();
        historyList.clear();
        myCompletedList.clear();

        int completedCount = 0;
        int totalPayouts = 0;
        double totalKg = 0;

        for (KabariXDataStore.PickupRequestModel req : KabariXDataStore.pickupRequests) {
            boolean assignedToOther = req.riderName != null
                    && !req.riderName.trim().isEmpty()
                    && !req.riderName.equalsIgnoreCase(riderName);

            if ("Pending".equalsIgnoreCase(req.status)) {
                // Direct orders from customers appear for all riders immediately
                activeList.add(req);
            } else if ("Accepted".equalsIgnoreCase(req.status)) {
                if (!assignedToOther) {
                    activeList.add(req);
                }
            } else {
                if (!assignedToOther || "Cancelled".equalsIgnoreCase(req.status)) {
                    historyList.add(req);
                }
                if ("Completed".equalsIgnoreCase(req.status) && !assignedToOther) {
                    myCompletedList.add(req);
                    completedCount++;
                    totalPayouts += req.finalAmount;
                    totalKg += req.actualWeightKg;
                }
            }
        }

        int totalCommission = (int) Math.round(totalPayouts * commissionPercent / 100.0);
        int avgCommission = completedCount > 0 ? Math.round(totalCommission / (float) completedCount) : 0;

        txtActiveCommLabel.setText("COMMISSION (" + commissionPercent + "%)");
        txtActiveQueueCount.setText(activeList.size() + (activeList.size() == 1 ? " Pickup" : " Pickups"));
        txtActiveCommissionPreview.setText("Rs. " + fmt.format(totalCommission));
        txtEmptyActivePickups.setVisibility(activeList.isEmpty() ? View.VISIBLE : View.GONE);

        txtRiderHistorySummary.setText(completedCount + " Completed • " + String.format(Locale.US, "%.1f kg", totalKg));
        txtRiderCommissionTotal.setText("Rs. " + fmt.format(totalCommission));
        txtRiderVolumeStat.setText("Verified Volume: " + String.format(Locale.US, "%.1f kg", totalKg)
                + "  •  " + commissionPercent + "% Rider Share");
        txtRiderGrossPayouts.setText("Total Scrap Payouts Settled: Rs. " + fmt.format(totalPayouts));
        txtRiderCompletedOrders.setText("Completed Rides: " + completedCount);
        txtRiderAvgCommission.setText("Average Commission / Ride: Rs. " + fmt.format(avgCommission));

        renderCommissionBreakdownList();

        // Profile & Availability UI
        txtRiderProfileAvatar.setText(initials);
        txtRiderProfileName.setText(riderName);
        txtRiderProfileMeta.setText((rider != null ? rider.phone : "") + " • " + vehicle);
        txtRiderZone.setText("Zone: " + (rider != null ? rider.address : "Karachi"));
        txtRiderApprovalStatus.setText("Status: " + (isApproved ? "Verified Active Rider" : "Pending Admin Approval"));
        txtRiderAvailabilitySub.setText(isOnline
                ? "Online • Receiving new pickup requests"
                : "Offline • Paused from accepting new pickups");
        txtRiderAvailabilitySub.setTextColor(isOnline
                ? ContextCompat.getColor(this, R.color.kbx_emerald_dark)
                : ContextCompat.getColor(this, R.color.kbx_danger));

        styleOnlineOfflineButtons(isOnline);

        bindingSwitches = true;
        swRiderOnline.setChecked(isOnline);
        swRiderNotifs.setChecked(KabariXDataStore.isRiderPrefEnabled(this, rId, "notifs", true));
        swRiderSound.setChecked(KabariXDataStore.isRiderPrefEnabled(this, rId, "sound", true));
        swRiderDarkMode.setChecked(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);
        txtRiderRadiusValue.setText(KabariXDataStore.getRiderRadiusKm(this, rId) + " km");
        bindingSwitches = false;

        rvRiderActivePickups.setAdapter(new RiderQueueAdapter(activeList, true, isOnline));
        rvRiderHistoryPickups.setAdapter(new RiderQueueAdapter(historyList, false, isOnline));
    }

    private void styleOnlineOfflineButtons(boolean isOnline) {
        int emerald = ContextCompat.getColor(this, R.color.kbx_emerald);
        int danger = ContextCompat.getColor(this, R.color.kbx_danger);
        int surfaceAlt = ContextCompat.getColor(this, R.color.kbx_surface_alt);
        int textSec = ContextCompat.getColor(this, R.color.kbx_text_secondary);
        int stroke = ContextCompat.getColor(this, R.color.kbx_stroke);

        if (isOnline) {
            btnSetRiderOnline.setBackgroundTintList(ColorStateList.valueOf(emerald));
            btnSetRiderOnline.setTextColor(Color.WHITE);
            btnSetRiderOnline.setStrokeWidth(0);

            btnSetRiderOffline.setBackgroundTintList(ColorStateList.valueOf(surfaceAlt));
            btnSetRiderOffline.setTextColor(textSec);
            btnSetRiderOffline.setStrokeColor(ColorStateList.valueOf(stroke));
            btnSetRiderOffline.setStrokeWidth(dp(1));
        } else {
            btnSetRiderOnline.setBackgroundTintList(ColorStateList.valueOf(surfaceAlt));
            btnSetRiderOnline.setTextColor(textSec);
            btnSetRiderOnline.setStrokeColor(ColorStateList.valueOf(stroke));
            btnSetRiderOnline.setStrokeWidth(dp(1));

            btnSetRiderOffline.setBackgroundTintList(ColorStateList.valueOf(danger));
            btnSetRiderOffline.setTextColor(Color.WHITE);
            btnSetRiderOffline.setStrokeWidth(0);
        }
    }

    private void renderCommissionBreakdownList() {
        containerRiderCommissionRides.removeAllViews();

        if (myCompletedList.isEmpty()) {
            MaterialCardView empty = makeCard();
            TextView tv = new TextView(this);
            tv.setText("No completed rides yet.\nComplete a pickup to see your commission earned per ride!");
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(20), dp(26), dp(20), dp(26));
            tv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            tv.setTextSize(13.5f);
            empty.addView(tv);
            containerRiderCommissionRides.addView(empty);
            return;
        }

        for (KabariXDataStore.PickupRequestModel req : myCompletedList) {
            int rideComm = (int) Math.round(req.finalAmount * commissionPercent / 100.0);

            MaterialCardView card = makeCard();
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(12), dp(14), dp(12));

            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView titleTv = new TextView(this);
            titleTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            titleTv.setText("Ride #" + req.requestId + " • " + req.customerName);
            titleTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            titleTv.setTextSize(14.5f);
            titleTv.setTypeface(titleTv.getTypeface(), Typeface.BOLD);

            TextView commBadge = new TextView(this);
            commBadge.setText("+ Rs. " + fmt.format(rideComm));
            commBadge.setTextColor(Color.parseColor("#065F46"));
            commBadge.setTextSize(12.5f);
            commBadge.setTypeface(commBadge.getTypeface(), Typeface.BOLD);
            commBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(Color.parseColor("#D1FAE5"));
            badgeBg.setCornerRadius(dp(20));
            commBadge.setBackground(badgeBg);

            topRow.addView(titleTv);
            topRow.addView(commBadge);

            TextView metaTv = new TextView(this);
            metaTv.setText((req.dateTime.isEmpty() ? "Completed Ride" : req.dateTime)
                    + "  •  " + String.format(Locale.US, "%.1f kg", req.actualWeightKg));
            metaTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            metaTv.setTextSize(11.5f);
            metaTv.setPadding(0, dp(2), 0, dp(6));

            TextView itemsTv = new TextView(this);
            itemsTv.setText(req.itemsSummary);
            itemsTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            itemsTv.setTextSize(12.5f);

            TextView payoutRow = new TextView(this);
            payoutRow.setText("Order Amount: Rs. " + fmt.format(req.finalAmount)
                    + "  •  Your " + commissionPercent + "% Share: Rs. " + fmt.format(rideComm)
                    + (req.factoryName.isEmpty() ? "" : "\n🏭 " + req.factoryName));
            payoutRow.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            payoutRow.setTextSize(12f);
            payoutRow.setTypeface(payoutRow.getTypeface(), Typeface.BOLD);
            payoutRow.setPadding(0, dp(6), 0, 0);

            box.addView(topRow);
            box.addView(metaTv);
            box.addView(itemsTv);
            box.addView(payoutRow);
            card.addView(box);
            containerRiderCommissionRides.addView(card);
        }
    }

    private MaterialCardView makeCard() {
        MaterialCardView c = new MaterialCardView(this);
        c.setCardBackgroundColor(ContextCompat.getColor(this, R.color.kbx_card));
        c.setRadius(dp(16));
        c.setCardElevation(dp(2));
        c.setStrokeColor(ContextCompat.getColor(this, R.color.kbx_stroke));
        c.setStrokeWidth(dp(1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        c.setLayoutParams(lp);
        return c;
    }

    private void showWeighAndCompleteDialog(KabariXDataStore.PickupRequestModel req) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_weigh_complete, null);
        TextView txtHeader = view.findViewById(R.id.txtWeighHeader);
        EditText etActualWeight = view.findViewById(R.id.etActualWeight);
        EditText etFinalAmount = view.findViewById(R.id.etFinalAmount);
        Spinner spinnerFactory = view.findViewById(R.id.spinnerFactory);

        txtHeader.setText("Pickup #" + req.requestId + " • " + req.customerName);
        etActualWeight.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etFinalAmount.setInputType(InputType.TYPE_CLASS_NUMBER);
        etActualWeight.setText(String.valueOf(req.estWeightKg));
        etFinalAmount.setText(String.valueOf(req.estAmount));

        spinnerFactory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, KabariXDataStore.factories));

        new AlertDialog.Builder(this)
                .setTitle("Weigh Scrap & Complete Pickup")
                .setView(view)
                .setPositiveButton("Confirm & Complete", (d, w) -> {
                    double actualKg = req.estWeightKg;
                    int finalRs = req.estAmount;
                    try {
                        actualKg = Double.parseDouble(etActualWeight.getText().toString().trim());
                        finalRs = Integer.parseInt(etFinalAmount.getText().toString().trim());
                    } catch (Exception ignored) {
                    }

                    KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
                    req.actualWeightKg = actualKg;
                    req.finalAmount = finalRs;
                    req.status = "Completed";
                    req.riderName = rider != null ? rider.name : "Ahmed Khan";
                    req.riderVehicle = rider != null ? rider.vehicleNo : "Suzuki Loader - KHI-4821";
                    req.factoryName = spinnerFactory.getSelectedItem().toString();
                    String pm = (req.paymentMethod == null || req.paymentMethod.isEmpty()) ? "CS" : req.paymentMethod;
                    req.txnRef = pm.substring(0, Math.min(2, pm.length())).toUpperCase(Locale.US) + "-" + req.requestId;

                    KabariXDataStore.db(this).completePickup(req);
                    int comm = (int) Math.round(finalRs * commissionPercent / 100.0);
                    Toast.makeText(this, "Pickup #" + req.requestId + " Completed! Commission earned: Rs. " + fmt.format(comm), Toast.LENGTH_LONG).show();
                    refreshAll();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(int val) {
        return (int) (val * getResources().getDisplayMetrics().density);
    }

    private class RiderQueueAdapter extends RecyclerView.Adapter<RiderQueueAdapter.VH> {
        private final List<KabariXDataStore.PickupRequestModel> items;
        private final boolean isActiveTab;
        private final boolean isOnline;

        RiderQueueAdapter(List<KabariXDataStore.PickupRequestModel> items, boolean isActiveTab, boolean isOnline) {
            this.items = items;
            this.isActiveTab = isActiveTab;
            this.isOnline = isOnline;
        }

        @Override
        public VH onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rider_pickup, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            KabariXDataStore.PickupRequestModel req = items.get(pos);
            h.txtId.setText("Pickup #" + req.requestId + " • " + req.status);
            h.txtCustomer.setText(req.customerName + " (" + req.customerPhone + ")");
            h.txtItems.setText(req.itemsSummary);
            h.txtAddress.setText("📍 " + req.pickupAddress);
            int amt = "Completed".equalsIgnoreCase(req.status) ? req.finalAmount : req.estAmount;
            int comm = (int) Math.round(amt * commissionPercent / 100.0);
            h.txtAmount.setText("Rs. " + fmt.format(amt) + "  •  Your " + commissionPercent + "%: Rs. " + fmt.format(comm));

            if (!isActiveTab) {
                h.btnAccept.setVisibility(View.GONE);
                h.btnComplete.setVisibility(View.GONE);
                return;
            }

            if ("Pending".equalsIgnoreCase(req.status)) {
                h.btnAccept.setVisibility(View.VISIBLE);
                h.btnComplete.setVisibility(View.GONE);
                h.btnAccept.setAlpha(isOnline ? 1f : 0.6f);
                h.btnAccept.setOnClickListener(v -> {
                    if (!isOnline) {
                        Toast.makeText(RiderDashboardActivity.this, "Please go ONLINE first to accept pickups.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
                    req.status = "Accepted";
                    req.riderName = rider != null ? rider.name : "Ahmed Khan";
                    req.riderVehicle = rider != null ? rider.vehicleNo : "Suzuki Loader - KHI-4821";
                    KabariXDataStore.db(RiderDashboardActivity.this).completePickup(req);
                    Toast.makeText(RiderDashboardActivity.this, "Pickup #" + req.requestId + " Accepted!", Toast.LENGTH_SHORT).show();
                    refreshAll();
                });
            } else {
                h.btnAccept.setVisibility(View.GONE);
                h.btnComplete.setVisibility(View.VISIBLE);
                h.btnComplete.setOnClickListener(v -> showWeighAndCompleteDialog(req));
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView txtId, txtCustomer, txtItems, txtAddress, txtAmount;
            MaterialButton btnAccept, btnComplete;

            VH(View v) {
                super(v);
                txtId = v.findViewById(R.id.txtRiderReqId);
                txtCustomer = v.findViewById(R.id.txtRiderCustInfo);
                txtItems = v.findViewById(R.id.txtRiderItems);
                txtAddress = v.findViewById(R.id.txtRiderAddress);
                txtAmount = v.findViewById(R.id.txtRiderAmount);
                btnAccept = v.findViewById(R.id.btnAcceptPickup);
                btnComplete = v.findViewById(R.id.btnCompletePickup);
            }
        }
    }
}