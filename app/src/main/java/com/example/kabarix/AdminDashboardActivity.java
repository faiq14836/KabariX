package com.example.kabarix;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class AdminDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private LinearLayout adminHeader, adminContentContainer;
    private ImageButton btnHamburger;
    private MaterialButton btnSwitchRole;
    private TextView txtAdminSub;

    private String currentModule = "LEDGER";
    private String ledgerFilter = "ALL"; // ALL, PENDING, ACCEPTED, COMPLETED, CANCELLED
    private String userFilter = "ALL";   // ALL, CUSTOMER, RIDER
    private int commissionPercent = 10;
    private final NumberFormat fmt = NumberFormat.getNumberInstance(Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        KabariXDataStore.syncFromDb(this);
        commissionPercent = KabariXDataStore.getCommissionPercent(this);

        drawerLayout = findViewById(R.id.adminDrawerLayout);
        navView = findViewById(R.id.adminNavView);
        adminHeader = findViewById(R.id.adminHeader);
        adminContentContainer = findViewById(R.id.adminContentContainer);
        btnHamburger = findViewById(R.id.btnAdminHamburger);
        btnSwitchRole = findViewById(R.id.btnAdminSwitchRole);
        txtAdminSub = findViewById(R.id.txtAdminSub);

        ViewCompat.setOnApplyWindowInsetsListener(adminHeader, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(dp(12), bars.top + dp(12), dp(14), dp(12));
            return insets;
        });

        btnHamburger.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        btnSwitchRole.setOnClickListener(v -> switchRoleLogout());

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            drawerLayout.closeDrawer(GravityCompat.START);
            if (id == R.id.drawer_ledger) openModule("LEDGER");
            else if (id == R.id.drawer_rates) openModule("RATES");
            else if (id == R.id.drawer_vouchers) openModule("VOUCHERS");
            else if (id == R.id.drawer_riders) openModule("RIDERS");
            else if (id == R.id.drawer_factories) openModule("FACTORIES");
            else if (id == R.id.drawer_users) openModule("USERS");
            else if (id == R.id.drawer_settings) openModule("SETTINGS");
            else if (id == R.id.drawer_switch_role) switchRoleLogout();
            return true;
        });

        openModule("LEDGER");
    }

    private void switchRoleLogout() {
        KabariXDataStore.currentUser = null;
        KabariXDataStore.db(this).setLoggedInUserId(-1);
        Intent i = new Intent(this, CustomerDashboardActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }

    private void renderActiveNavIndicators() {
        int drawerId = R.id.drawer_ledger;
        switch (currentModule) {
            case "RATES": drawerId = R.id.drawer_rates; break;
            case "VOUCHERS": drawerId = R.id.drawer_vouchers; break;
            case "RIDERS": drawerId = R.id.drawer_riders; break;
            case "FACTORIES": drawerId = R.id.drawer_factories; break;
            case "USERS": drawerId = R.id.drawer_users; break;
            case "SETTINGS": drawerId = R.id.drawer_settings; break;
        }
        navView.setCheckedItem(drawerId);
        View headerView = navView.getHeaderView(0);
        if (headerView != null) {
            TextView activeBadge = headerView.findViewById(R.id.txtDrawerActiveBadge);
            if (activeBadge != null) {
                activeBadge.setText("● " + currentModule);
            }
        }
    }

    private void openModule(String module) {
        currentModule = module;
        KabariXDataStore.syncFromDb(this);
        commissionPercent = KabariXDataStore.getCommissionPercent(this);
        renderActiveNavIndicators();
        adminContentContainer.removeAllViews();

        switch (module) {
            case "RATES":
                txtAdminSub.setText("Scrap Rates Management");
                renderRatesModule();
                break;
            case "VOUCHERS":
                txtAdminSub.setText("Vouchers & Rewards");
                renderVouchersModule();
                break;
            case "RIDERS":
                txtAdminSub.setText("Riders & Verification");
                renderRidersModule();
                break;
            case "FACTORIES":
                txtAdminSub.setText("Factories & History");
                renderFactoriesModule();
                break;
            case "USERS":
                txtAdminSub.setText("Users & Passwords");
                renderUsersModule();
                break;
            case "SETTINGS":
                txtAdminSub.setText("Platform Settings");
                renderSettingsModule();
                break;
            default:
                txtAdminSub.setText("Dispatch Ledger • Live Overview");
                renderDispatchLedgerModule();
                break;
        }
    }

    // ---------- UI Helpers ----------

    private MaterialCardView makeCard() {
        MaterialCardView c = new MaterialCardView(this);
        c.setCardBackgroundColor(ContextCompat.getColor(this, R.color.kbx_card));
        c.setRadius(dp(16));
        c.setCardElevation(dp(2));
        c.setStrokeColor(ContextCompat.getColor(this, R.color.kbx_stroke));
        c.setStrokeWidth(dp(1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        c.setLayoutParams(lp);
        return c;
    }

    private TextView makeBadge(String text, int bgColor, int textColor) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(11f);
        tv.setTextColor(textColor);
        tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        tv.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(20));
        tv.setBackground(gd);
        return tv;
    }

    private TextView makeSectionHeading(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
        tv.setTextSize(15.5f);
        tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        lp.bottomMargin = dp(8);
        tv.setLayoutParams(lp);
        return tv;
    }

    private MaterialButton makePrimaryButton(String text, int bgColor) {
        MaterialButton b = new MaterialButton(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12.5f);
        b.setTypeface(b.getTypeface(), Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        b.setCornerRadius(dp(11));
        b.setInsetTop(0);
        b.setInsetBottom(0);
        b.setStrokeWidth(0);
        return b;
    }

    private MaterialButton makeOutlineButton(String text, int color) {
        MaterialButton b = new MaterialButton(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12.5f);
        b.setTypeface(b.getTypeface(), Typeface.BOLD);
        b.setTextColor(color);
        b.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
        b.setStrokeColor(ColorStateList.valueOf(color));
        b.setStrokeWidth(dp(1));
        b.setCornerRadius(dp(11));
        b.setInsetTop(0);
        b.setInsetBottom(0);
        return b;
    }

    private MaterialButton makeFilterChip(String text, boolean selected) {
        MaterialButton b = new MaterialButton(this);
        b.setText(text);
        b.setTextSize(11.5f);
        b.setAllCaps(false);
        b.setTypeface(b.getTypeface(), selected ? Typeface.BOLD : Typeface.NORMAL);
        b.setCornerRadius(dp(20));
        b.setInsetTop(0);
        b.setInsetBottom(0);
        b.setPadding(dp(14), 0, dp(14), 0);

        if (selected) {
            b.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.kbx_emerald_dark)));
            b.setTextColor(Color.WHITE);
            b.setStrokeWidth(0);
        } else {
            b.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.kbx_card)));
            b.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            b.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.kbx_stroke)));
            b.setStrokeWidth(dp(1));
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(36));
        lp.rightMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    private LinearLayout makeKpiBox(String label, String value, int valueColor) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(8), dp(10), dp(8), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ContextCompat.getColor(this, R.color.kbx_card));
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), ContextCompat.getColor(this, R.color.kbx_stroke));
        box.setBackground(bg);

        TextView vTv = new TextView(this);
        vTv.setText(value);
        vTv.setTextColor(valueColor);
        vTv.setTextSize(17f);
        vTv.setTypeface(vTv.getTypeface(), Typeface.BOLD);

        TextView lTv = new TextView(this);
        lTv.setText(label);
        lTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
        lTv.setTextSize(11f);
        lTv.setPadding(0, dp(2), 0, 0);

        box.addView(vTv);
        box.addView(lTv);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        box.setLayoutParams(lp);
        return box;
    }

    // ---------- 1. DISPATCH LEDGER ----------

    private static class RiderStats {
        int totalRides = 0;
        int completedRides = 0;
        int activeRides = 0;
        int paidAmount = 0;
        double totalKg = 0;
    }

    private void renderDispatchLedgerModule() {
        int totalCreated = KabariXDataStore.pickupRequests.size();
        int pending = 0, accepted = 0, completed = 0, cancelled = 0;
        int paidGross = 0, pendingValue = 0;

        Map<String, RiderStats> statsByRider = new HashMap<>();
        for (KabariXDataStore.UserModel u : KabariXDataStore.users) {
            if ("Rider".equalsIgnoreCase(u.role)) {
                statsByRider.put(u.name, new RiderStats());
            }
        }

        for (KabariXDataStore.PickupRequestModel r : KabariXDataStore.pickupRequests) {
            if ("Pending".equalsIgnoreCase(r.status)) {
                pending++;
                pendingValue += r.estAmount;
            } else if ("Accepted".equalsIgnoreCase(r.status)) {
                accepted++;
                pendingValue += r.estAmount;
            } else if ("Completed".equalsIgnoreCase(r.status)) {
                completed++;
                paidGross += r.finalAmount;
            } else if ("Cancelled".equalsIgnoreCase(r.status)) {
                cancelled++;
            }

            if (r.riderName != null && !r.riderName.trim().isEmpty()) {
                RiderStats st = statsByRider.get(r.riderName);
                if (st == null) {
                    st = new RiderStats();
                    statsByRider.put(r.riderName, st);
                }
                st.totalRides++;
                if ("Completed".equalsIgnoreCase(r.status)) {
                    st.completedRides++;
                    st.paidAmount += r.finalAmount;
                    st.totalKg += r.actualWeightKg;
                } else if ("Accepted".equalsIgnoreCase(r.status) || "Pending".equalsIgnoreCase(r.status)) {
                    st.activeRides++;
                }
            }
        }

        long totalComm = Math.round(paidGross * commissionPercent / 100.0);

        // Hero financial summary
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackgroundResource(R.drawable.bg_hero_emerald);
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView hLabel = new TextView(this);
        hLabel.setText("DISPATCH LEDGER • TOTAL PAID");
        hLabel.setTextColor(0xFFA7F3D0);
        hLabel.setTextSize(11f);
        hLabel.setTypeface(hLabel.getTypeface(), Typeface.BOLD);

        TextView hVal = new TextView(this);
        hVal.setText("Rs. " + fmt.format(paidGross));
        hVal.setTextColor(Color.WHITE);
        hVal.setTextSize(28f);
        hVal.setTypeface(hVal.getTypeface(), Typeface.BOLD);

        TextView hSub = new TextView(this);
        hSub.setText("Commission (" + commissionPercent + "%): Rs. " + fmt.format(totalComm)
                + "  •  Pending Value: Rs. " + fmt.format(pendingValue));
        hSub.setTextColor(0xFFD1FAE5);
        hSub.setTextSize(12.5f);
        hSub.setPadding(0, dp(4), 0, 0);

        hero.addView(hLabel);
        hero.addView(hVal);
        hero.addView(hSub);
        adminContentContainer.addView(hero);

        // KPI Grid Row
        LinearLayout kpiRow = new LinearLayout(this);
        kpiRow.setOrientation(LinearLayout.HORIZONTAL);
        kpiRow.setPadding(0, dp(12), 0, dp(6));
        kpiRow.addView(makeKpiBox("Created", String.valueOf(totalCreated), ContextCompat.getColor(this, R.color.kbx_text_primary)));
        kpiRow.addView(makeKpiBox("Pending", String.valueOf(pending), Color.parseColor("#D97706")));
        kpiRow.addView(makeKpiBox("Accepted", String.valueOf(accepted), Color.parseColor("#0284C7")));
        kpiRow.addView(makeKpiBox("Paid", String.valueOf(completed), ContextCompat.getColor(this, R.color.kbx_emerald)));
        adminContentContainer.addView(kpiRow);

        // Rider Performance Summary Section
        adminContentContainer.addView(makeSectionHeading("Rider Performance & Payouts"));
        if (statsByRider.isEmpty()) {
            TextView emptyR = new TextView(this);
            emptyR.setText("No riders found.");
            emptyR.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            adminContentContainer.addView(emptyR);
        } else {
            for (KabariXDataStore.UserModel rider : KabariXDataStore.users) {
                if (!"Rider".equalsIgnoreCase(rider.role)) continue;
                RiderStats st = statsByRider.getOrDefault(rider.name, new RiderStats());
                long rComm = Math.round(st.paidAmount * commissionPercent / 100.0);
                boolean online = KabariXDataStore.isRiderOnline(this, rider.userId);

                MaterialCardView rCard = makeCard();
                LinearLayout rBox = new LinearLayout(this);
                rBox.setOrientation(LinearLayout.VERTICAL);
                rBox.setPadding(dp(14), dp(12), dp(14), dp(12));

                LinearLayout topRow = new LinearLayout(this);
                topRow.setOrientation(LinearLayout.HORIZONTAL);
                topRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView rName = new TextView(this);
                rName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                rName.setText("🚚 " + rider.name);
                rName.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
                rName.setTextSize(14.5f);
                rName.setTypeface(rName.getTypeface(), Typeface.BOLD);

                TextView onlineBadge = makeBadge(
                        online ? "● ONLINE" : "● OFFLINE",
                        online ? Color.parseColor("#D1FAE5") : Color.parseColor("#FEE2E2"),
                        online ? Color.parseColor("#065F46") : Color.parseColor("#991B1B")
                );
                topRow.addView(rName);
                topRow.addView(onlineBadge);

                TextView rMeta = new TextView(this);
                rMeta.setText((rider.vehicleNo.isEmpty() ? "Loader" : rider.vehicleNo) + " • " + rider.phone);
                rMeta.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
                rMeta.setTextSize(12f);
                rMeta.setPadding(0, dp(2), 0, dp(8));

                LinearLayout rStatsRow = new LinearLayout(this);
                rStatsRow.setOrientation(LinearLayout.HORIZONTAL);
                rStatsRow.addView(makeKpiBox("Rides", st.completedRides + " / " + st.totalRides, ContextCompat.getColor(this, R.color.kbx_text_primary)));
                rStatsRow.addView(makeKpiBox("Active", String.valueOf(st.activeRides), Color.parseColor("#0284C7")));
                rStatsRow.addView(makeKpiBox("Amount", "Rs. " + fmt.format(st.paidAmount), ContextCompat.getColor(this, R.color.kbx_emerald_dark)));
                rStatsRow.addView(makeKpiBox("Comm", "Rs. " + fmt.format(rComm), ContextCompat.getColor(this, R.color.kbx_emerald)));

                rBox.addView(topRow);
                rBox.addView(rMeta);
                rBox.addView(rStatsRow);
                rCard.addView(rBox);
                adminContentContainer.addView(rCard);
            }
        }

        // Order Filter Chips
        adminContentContainer.addView(makeSectionHeading("All Orders Ledger"));
        HorizontalScrollView filterScroll = new HorizontalScrollView(this);
        filterScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        filters.setPadding(0, 0, 0, dp(10));

        String[][] fDefs = {
                {"ALL", "All (" + totalCreated + ")"},
                {"PENDING", "Pending (" + pending + ")"},
                {"ACCEPTED", "Accepted (" + accepted + ")"},
                {"COMPLETED", "Paid (" + completed + ")"},
                {"CANCELLED", "Cancelled (" + cancelled + ")"}
        };
        for (String[] fd : fDefs) {
            MaterialButton chip = makeFilterChip(fd[1], ledgerFilter.equals(fd[0]));
            chip.setOnClickListener(v -> {
                ledgerFilter = fd[0];
                openModule("LEDGER");
            });
            filters.addView(chip);
        }
        filterScroll.addView(filters);
        adminContentContainer.addView(filterScroll);

        int shown = 0;
        for (KabariXDataStore.PickupRequestModel r : KabariXDataStore.pickupRequests) {
            boolean match = "ALL".equals(ledgerFilter)
                    || ("PENDING".equals(ledgerFilter) && "Pending".equalsIgnoreCase(r.status))
                    || ("ACCEPTED".equals(ledgerFilter) && "Accepted".equalsIgnoreCase(r.status))
                    || ("COMPLETED".equals(ledgerFilter) && "Completed".equalsIgnoreCase(r.status))
                    || ("CANCELLED".equals(ledgerFilter) && "Cancelled".equalsIgnoreCase(r.status));
            if (!match) continue;
            shown++;

            boolean isPaid = "Completed".equalsIgnoreCase(r.status);
            boolean isPending = "Pending".equalsIgnoreCase(r.status);
            boolean isAccepted = "Accepted".equalsIgnoreCase(r.status);

            int badgeBg, badgeFg;
            String badgeLabel;
            if (isPaid) {
                badgeBg = Color.parseColor("#D1FAE5");
                badgeFg = Color.parseColor("#065F46");
                badgeLabel = "PAID • COMPLETED";
            } else if (isAccepted) {
                badgeBg = Color.parseColor("#E0F2FE");
                badgeFg = Color.parseColor("#0369A1");
                badgeLabel = "IN PROGRESS • ACCEPTED";
            } else if (isPending) {
                badgeBg = Color.parseColor("#FEF3C7");
                badgeFg = Color.parseColor("#92400E");
                badgeLabel = "CREATED • PENDING";
            } else {
                badgeBg = Color.parseColor("#FEE2E2");
                badgeFg = Color.parseColor("#991B1B");
                badgeLabel = r.status.toUpperCase(Locale.US);
            }

            MaterialCardView card = makeCard();
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(14), dp(14), dp(14));

            LinearLayout headerRow = new LinearLayout(this);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView tId = new TextView(this);
            tId.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tId.setText("#" + r.requestId + " • " + r.customerName);
            tId.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            tId.setTextSize(15f);
            tId.setTypeface(tId.getTypeface(), Typeface.BOLD);

            headerRow.addView(tId);
            headerRow.addView(makeBadge(badgeLabel, badgeBg, badgeFg));

            TextView tDate = new TextView(this);
            tDate.setText((r.dateTime.isEmpty() ? "Recent Order" : r.dateTime)
                    + "  •  " + (r.paymentMethod.isEmpty() ? "Cash" : r.paymentMethod)
                    + (r.txnRef != null && !r.txnRef.isEmpty() ? " (" + r.txnRef + ")" : ""));
            tDate.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            tDate.setTextSize(11.5f);
            tDate.setPadding(0, dp(2), 0, dp(8));

            TextView tItems = new TextView(this);
            tItems.setText(r.itemsSummary);
            tItems.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            tItems.setTextSize(13f);
            tItems.setPadding(dp(10), dp(8), dp(10), dp(8));
            GradientDrawable itemsBg = new GradientDrawable();
            itemsBg.setColor(ContextCompat.getColor(this, R.color.kbx_surface_alt));
            itemsBg.setCornerRadius(dp(10));
            tItems.setBackground(itemsBg);

            int amt = isPaid ? r.finalAmount : r.estAmount;
            long orderComm = Math.round(amt * commissionPercent / 100.0);
            String wtText = isPaid
                    ? String.format(Locale.US, "%.1f kg (verified)", r.actualWeightKg)
                    : String.format(Locale.US, "%.1f kg (est.)", r.estWeightKg);
            String riderDisplay = (r.riderName == null || r.riderName.trim().isEmpty())
                    ? "Open for Riders"
                    : r.riderName + (r.riderVehicle.isEmpty() ? "" : " (" + r.riderVehicle + ")");

            TextView tDetails = new TextView(this);
            tDetails.setText("🚚 Rider: " + riderDisplay
                    + "\n🏭 Factory: " + (r.factoryName.isEmpty() ? "Not Dispatched" : r.factoryName)
                    + "\n⚖ Weight: " + wtText
                    + "\n📍 " + r.pickupAddress + " • " + r.customerPhone);
            tDetails.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            tDetails.setTextSize(12.5f);
            tDetails.setPadding(0, dp(8), 0, dp(8));

            LinearLayout amtRow = new LinearLayout(this);
            amtRow.setOrientation(LinearLayout.HORIZONTAL);
            amtRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView tAmt = new TextView(this);
            tAmt.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tAmt.setText((isPaid ? "Paid: Rs. " : "Est: Rs. ") + fmt.format(amt));
            tAmt.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            tAmt.setTextSize(15f);
            tAmt.setTypeface(tAmt.getTypeface(), Typeface.BOLD);

            TextView tComm = makeBadge(
                    "Comm: Rs. " + fmt.format(orderComm),
                    ContextCompat.getColor(this, R.color.kbx_mint_tint),
                    ContextCompat.getColor(this, R.color.kbx_emerald_dark)
            );
            amtRow.addView(tAmt);
            amtRow.addView(tComm);

            box.addView(headerRow);
            box.addView(tDate);
            box.addView(tItems);
            box.addView(tDetails);
            box.addView(amtRow);

            if (isPending || isAccepted) {
                MaterialButton btnAssign = makeOutlineButton(
                        isPending ? "Assign Rider Manually (Optional)" : "Reassign Rider",
                        ContextCompat.getColor(this, R.color.kbx_emerald)
                );
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
                blp.topMargin = dp(10);
                btnAssign.setLayoutParams(blp);
                btnAssign.setOnClickListener(v -> showAssignRiderDialog(r));
                box.addView(btnAssign);
            }

            card.addView(box);
            adminContentContainer.addView(card);
        }

        if (shown == 0) {
            MaterialCardView emptyCard = makeCard();
            TextView tv = new TextView(this);
            tv.setText("No orders match this filter.");
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(20), dp(28), dp(20), dp(28));
            tv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            emptyCard.addView(tv);
            adminContentContainer.addView(emptyCard);
        }
    }

    private void showAssignRiderDialog(KabariXDataStore.PickupRequestModel r) {
        List<KabariXDataStore.UserModel> riders = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (KabariXDataStore.UserModel u : KabariXDataStore.users) {
            if ("Rider".equalsIgnoreCase(u.role) && u.isApproved) {
                riders.add(u);
                boolean online = KabariXDataStore.isRiderOnline(this, u.userId);
                labels.add(u.name + (online ? " (Online)" : " (Offline)") + " • " + u.vehicleNo);
            }
        }
        if (riders.isEmpty()) {
            Toast.makeText(this, "No approved riders available.", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Assign Rider for Order #" + r.requestId)
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    KabariXDataStore.UserModel chosen = riders.get(which);
                    r.status = "Accepted";
                    r.riderName = chosen.name;
                    r.riderVehicle = chosen.vehicleNo;
                    KabariXDataStore.db(this).completePickup(r);
                    Toast.makeText(this, "Assigned to " + chosen.name, Toast.LENGTH_SHORT).show();
                    openModule("LEDGER");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ---------- 2. SCRAP RATES ----------

    private void renderRatesModule() {
        int totalCats = KabariXDataStore.scrapTypes.size();
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackgroundResource(R.drawable.bg_hero_emerald);
        hero.setPadding(dp(18), dp(16), dp(18), dp(16));

        TextView hLabel = new TextView(this);
        hLabel.setText("LIVE MARKET RATES MANAGER");
        hLabel.setTextColor(0xFFA7F3D0);
        hLabel.setTextSize(11f);
        hLabel.setTypeface(hLabel.getTypeface(), Typeface.BOLD);

        TextView hVal = new TextView(this);
        hVal.setText(totalCats + " Active Categories");
        hVal.setTextColor(Color.WHITE);
        hVal.setTextSize(22f);
        hVal.setTypeface(hVal.getTypeface(), Typeface.BOLD);

        TextView hSub = new TextView(this);
        hSub.setText("Changes reflect instantly on Customer Home & Calculator");
        hSub.setTextColor(0xFFD1FAE5);
        hSub.setTextSize(12f);
        hSub.setPadding(0, dp(3), 0, 0);

        hero.addView(hLabel);
        hero.addView(hVal);
        hero.addView(hSub);
        adminContentContainer.addView(hero);

        MaterialButton btnAddScrap = makePrimaryButton("+ Add New Scrap Category", ContextCompat.getColor(this, R.color.kbx_emerald));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        alp.topMargin = dp(12);
        alp.bottomMargin = dp(14);
        btnAddScrap.setLayoutParams(alp);
        btnAddScrap.setOnClickListener(v -> showScrapFormDialog(null));
        adminContentContainer.addView(btnAddScrap);

        String[] emojiBgTints = {"#E2E8F0", "#DBEAFE", "#FEF3C7", "#CCFBF1", "#FFEDD5", "#E0E7FF", "#DCFCE7", "#FCE7F3"};
        for (int i = 0; i < KabariXDataStore.scrapTypes.size(); i++) {
            KabariXDataStore.ScrapTypeModel s = KabariXDataStore.scrapTypes.get(i);
            MaterialCardView card = makeCard();
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(14), dp(14), dp(14));

            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView emojiTv = new TextView(this);
            emojiTv.setText(s.emoji);
            emojiTv.setTextSize(20f);
            emojiTv.setGravity(Gravity.CENTER);
            GradientDrawable eBg = new GradientDrawable();
            eBg.setColor(Color.parseColor(emojiBgTints[i % emojiBgTints.length]));
            eBg.setShape(GradientDrawable.OVAL);
            emojiTv.setBackground(eBg);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(dp(44), dp(44));
            elp.rightMargin = dp(12);
            emojiTv.setLayoutParams(elp);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView title = new TextView(this);
            title.setText(s.name);
            title.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            title.setTextSize(15f);
            title.setTypeface(title.getTypeface(), Typeface.BOLD);

            TextView rate = new TextView(this);
            rate.setText("Rs. " + fmt.format(s.ratePerKg) + " / " + s.unit);
            rate.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald));
            rate.setTextSize(13.5f);
            rate.setTypeface(rate.getTypeface(), Typeface.BOLD);
            rate.setPadding(0, dp(2), 0, 0);

            info.addView(title);
            info.addView(rate);

            String tr = s.trendText != null ? s.trendText : "Stable";
            int trBg = tr.startsWith("+") ? Color.parseColor("#D1FAE5")
                    : (tr.startsWith("-") ? Color.parseColor("#FEE2E2") : Color.parseColor("#E2E8F0"));
            int trFg = tr.startsWith("+") ? Color.parseColor("#065F46")
                    : (tr.startsWith("-") ? Color.parseColor("#991B1B") : Color.parseColor("#334155"));

            topRow.addView(emojiTv);
            topRow.addView(info);
            topRow.addView(makeBadge(tr, trBg, trFg));

            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setPadding(0, dp(12), 0, 0);

            MaterialButton btnEdit = makePrimaryButton("Edit Rate & Info", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(40), 1.3f);
            b1.rightMargin = dp(8);
            btnEdit.setLayoutParams(b1);
            btnEdit.setOnClickListener(v -> showScrapFormDialog(s));

            MaterialButton btnDel = makeOutlineButton("Delete", ContextCompat.getColor(this, R.color.kbx_danger));
            btnDel.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 0.7f));
            btnDel.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Delete Scrap Category?")
                    .setMessage("Remove \"" + s.name + "\" from live market rates?")
                    .setPositiveButton("Delete", (d, w) -> {
                        KabariXDataStore.db(this).deleteScrapType(s.scrapId);
                        Toast.makeText(this, s.name + " deleted", Toast.LENGTH_SHORT).show();
                        openModule("RATES");
                    })
                    .setNegativeButton("Cancel", null)
                    .show());

            btnRow.addView(btnEdit);
            btnRow.addView(btnDel);

            box.addView(topRow);
            box.addView(btnRow);
            card.addView(box);
            adminContentContainer.addView(card);
        }
    }

    private void showScrapFormDialog(KabariXDataStore.ScrapTypeModel existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_admin_scrap_form, null);
        LinearLayout pickerRow = form.findViewById(R.id.scrapEmojiPickerRow);
        TextInputEditText etName = form.findViewById(R.id.etScrapName);
        TextInputEditText etEmoji = form.findViewById(R.id.etScrapEmoji);
        TextInputEditText etRate = form.findViewById(R.id.etScrapRate);
        TextInputEditText etUnit = form.findViewById(R.id.etScrapUnit);
        TextInputEditText etTrend = form.findViewById(R.id.etScrapTrend);
        MaterialButton btnSave = form.findViewById(R.id.btnSaveScrapForm);

        String[] quickEmojis = {"📰", "📦", "🧴", "🔌", "🥫", "⚙️", "🍾", "💻", "🔋", "🪑", "🧵", "🛢️"};
        for (String em : quickEmojis) {
            TextView chip = new TextView(this);
            chip.setText(em);
            chip.setTextSize(20f);
            chip.setGravity(Gravity.CENTER);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(ContextCompat.getColor(this, R.color.kbx_card));
            bg.setCornerRadius(dp(12));
            bg.setStroke(dp(1), ContextCompat.getColor(this, R.color.kbx_stroke));
            chip.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> etEmoji.setText(em));
            pickerRow.addView(chip);
        }

        boolean isEdit = existing != null;
        if (isEdit) {
            etName.setText(existing.name);
            etEmoji.setText(existing.emoji);
            etRate.setText(String.valueOf(existing.ratePerKg));
            etUnit.setText(existing.unit);
            etTrend.setText(existing.trendText);
            btnSave.setText("Update Scrap Category");
        } else {
            etEmoji.setText("♻️");
            etUnit.setText("kg");
            etTrend.setText("Stable");
            btnSave.setText("Add Scrap Category");
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Scrap Category" : "Add New Scrap Category")
                .setView(form)
                .setNegativeButton("Close", null)
                .create();

        btnSave.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String emoji = etEmoji.getText() != null ? etEmoji.getText().toString().trim() : "♻️";
            String rateStr = etRate.getText() != null ? etRate.getText().toString().trim() : "";
            String unit = etUnit.getText() != null ? etUnit.getText().toString().trim() : "kg";
            String trend = etTrend.getText() != null ? etTrend.getText().toString().trim() : "Stable";

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter scrap category name", Toast.LENGTH_SHORT).show();
                return;
            }
            int rateVal;
            try {
                rateVal = Integer.parseInt(rateStr);
                if (rateVal <= 0) throw new NumberFormatException();
            } catch (Exception e) {
                Toast.makeText(this, "Enter valid rate in Rs.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (emoji.isEmpty()) emoji = "♻️";
            if (unit.isEmpty()) unit = "kg";
            if (trend.isEmpty()) trend = "Stable";

            if (isEdit) {
                existing.name = name;
                existing.emoji = emoji;
                existing.ratePerKg = rateVal;
                existing.unit = unit;
                existing.trendText = trend;
                KabariXDataStore.db(this).updateScrapType(existing);
                Toast.makeText(this, name + " updated!", Toast.LENGTH_SHORT).show();
            } else {
                KabariXDataStore.db(this).addScrapType(name, emoji, rateVal, unit, trend);
                Toast.makeText(this, name + " added to live market rates!", Toast.LENGTH_LONG).show();
            }
            dialog.dismiss();
            openModule("RATES");
        });

        dialog.show();
    }

    // ---------- 3. MODERN VOUCHERS MODULE ----------

    private void renderVouchersModule() {
        int activeCount = 0, redeemedCount = 0;
        for (KabariXDataStore.VoucherModel v : KabariXDataStore.vouchers) {
            if (v.isRedeemed) redeemedCount++;
            else activeCount++;
        }

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackgroundResource(R.drawable.bg_hero_emerald);
        hero.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView hLabel = new TextView(this);
        hLabel.setText("VOUCHER MANAGER");
        hLabel.setTextColor(0xFFA7F3D0);
        hLabel.setTextSize(11f);
        hLabel.setTypeface(hLabel.getTypeface(), Typeface.BOLD);
        TextView hVal = new TextView(this);
        hVal.setText(activeCount + " Active  •  " + redeemedCount + " Redeemed");
        hVal.setTextColor(Color.WHITE);
        hVal.setTextSize(20f);
        hVal.setTypeface(hVal.getTypeface(), Typeface.BOLD);
        hero.addView(hLabel);
        hero.addView(hVal);
        adminContentContainer.addView(hero);

        MaterialButton btnCreate = makePrimaryButton("+ Create New Voucher", ContextCompat.getColor(this, R.color.kbx_emerald));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        clp.topMargin = dp(12);
        clp.bottomMargin = dp(14);
        btnCreate.setLayoutParams(clp);
        btnCreate.setOnClickListener(v -> showVoucherFormDialog(null));
        adminContentContainer.addView(btnCreate);

        if (KabariXDataStore.vouchers.isEmpty()) {
            MaterialCardView empty = makeCard();
            TextView tv = new TextView(this);
            tv.setText("No vouchers yet. Tap \"Create New Voucher\" to add one.");
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(20), dp(28), dp(20), dp(28));
            tv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            empty.addView(tv);
            adminContentContainer.addView(empty);
            return;
        }

        for (KabariXDataStore.VoucherModel v : KabariXDataStore.vouchers) {
            MaterialCardView card = makeCard();
            LinearLayout wrapper = new LinearLayout(this);
            wrapper.setOrientation(LinearLayout.VERTICAL);

            View accentBar = new View(this);
            accentBar.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(5)));
            accentBar.setBackgroundColor(v.isRedeemed
                    ? Color.parseColor("#94A3B8")
                    : ContextCompat.getColor(this, R.color.kbx_emerald));
            wrapper.addView(accentBar);

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(12), dp(14), dp(14));

            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView brandTv = new TextView(this);
            brandTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            brandTv.setText(v.brand.toUpperCase(Locale.US));
            brandTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            brandTv.setTextSize(12.5f);
            brandTv.setTypeface(brandTv.getTypeface(), Typeface.BOLD);

            TextView statusBadge = makeBadge(
                    v.isRedeemed ? "REDEEMED" : "ACTIVE",
                    v.isRedeemed ? Color.parseColor("#E2E8F0") : Color.parseColor("#D1FAE5"),
                    v.isRedeemed ? Color.parseColor("#475569") : Color.parseColor("#065F46")
            );
            topRow.addView(brandTv);
            topRow.addView(statusBadge);

            TextView discTv = new TextView(this);
            discTv.setText(v.discountText);
            discTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald));
            discTv.setTextSize(20f);
            discTv.setTypeface(discTv.getTypeface(), Typeface.BOLD);
            discTv.setPadding(0, dp(6), 0, dp(2));

            TextView titleTv = new TextView(this);
            titleTv.setText(v.title);
            titleTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            titleTv.setTextSize(13f);

            // Code & Points strip
            LinearLayout metaRow = new LinearLayout(this);
            metaRow.setOrientation(LinearLayout.HORIZONTAL);
            metaRow.setGravity(Gravity.CENTER_VERTICAL);
            metaRow.setPadding(dp(12), dp(8), dp(12), dp(8));
            GradientDrawable stripBg = new GradientDrawable();
            stripBg.setColor(ContextCompat.getColor(this, R.color.kbx_mint_tint));
            stripBg.setCornerRadius(dp(10));
            metaRow.setBackground(stripBg);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = dp(10);
            metaRow.setLayoutParams(mlp);

            TextView codeTv = new TextView(this);
            codeTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            codeTv.setText("Code: " + v.code);
            codeTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            codeTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            codeTv.setTextSize(13f);

            TextView ptsBadge = makeBadge(
                    v.costPoints + " Pts",
                    ContextCompat.getColor(this, R.color.kbx_card),
                    ContextCompat.getColor(this, R.color.kbx_emerald_dark)
            );
            metaRow.addView(codeTv);
            metaRow.addView(ptsBadge);

            // Action Buttons Row
            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setPadding(0, dp(12), 0, 0);

            MaterialButton btnEdit = makePrimaryButton("Edit", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, dp(40), 1f);
            elp.rightMargin = dp(6);
            btnEdit.setLayoutParams(elp);
            btnEdit.setOnClickListener(view -> showVoucherFormDialog(v));

            if (v.isRedeemed) {
                MaterialButton btnReset = makeOutlineButton("Reactivate", ContextCompat.getColor(this, R.color.kbx_emerald));
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, dp(40), 1f);
                rlp.rightMargin = dp(6);
                btnReset.setLayoutParams(rlp);
                btnReset.setOnClickListener(view -> {
                    v.isRedeemed = false;
                    KabariXDataStore.db(this).updateVoucher(v);
                    Toast.makeText(this, "Voucher reactivated!", Toast.LENGTH_SHORT).show();
                    openModule("VOUCHERS");
                });
                btnRow.addView(btnEdit);
                btnRow.addView(btnReset);
            } else {
                btnRow.addView(btnEdit);
            }

            MaterialButton btnDel = makeOutlineButton("Delete", ContextCompat.getColor(this, R.color.kbx_danger));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, dp(40), 1f);
            btnDel.setLayoutParams(dlp);
            btnDel.setOnClickListener(view -> new AlertDialog.Builder(this)
                    .setTitle("Delete Voucher?")
                    .setMessage("Remove \"" + v.brand + " - " + v.discountText + "\" permanently?")
                    .setPositiveButton("Delete", (d, w) -> {
                        KabariXDataStore.db(this).deleteVoucher(v.voucherId);
                        Toast.makeText(this, "Voucher deleted", Toast.LENGTH_SHORT).show();
                        openModule("VOUCHERS");
                    })
                    .setNegativeButton("Cancel", null)
                    .show());
            btnRow.addView(btnDel);

            box.addView(topRow);
            box.addView(discTv);
            box.addView(titleTv);
            box.addView(metaRow);
            box.addView(btnRow);
            wrapper.addView(box);
            card.addView(wrapper);
            adminContentContainer.addView(card);
        }
    }

    private void showVoucherFormDialog(KabariXDataStore.VoucherModel existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_admin_voucher_form, null);
        TextView pBrand = form.findViewById(R.id.txtPreviewBrand);
        TextView pPoints = form.findViewById(R.id.txtPreviewPoints);
        TextView pDiscount = form.findViewById(R.id.txtPreviewDiscount);
        TextView pTitle = form.findViewById(R.id.txtPreviewTitle);
        TextView pCode = form.findViewById(R.id.txtPreviewCode);

        TextInputEditText etBrand = form.findViewById(R.id.etVoucherBrand);
        TextInputEditText etDiscount = form.findViewById(R.id.etVoucherDiscount);
        TextInputEditText etPoints = form.findViewById(R.id.etVoucherPoints);
        TextInputEditText etTitle = form.findViewById(R.id.etVoucherTitle);
        TextInputEditText etCode = form.findViewById(R.id.etVoucherCode);
        MaterialButton btnGen = form.findViewById(R.id.btnGenVoucherCode);
        MaterialButton btnSave = form.findViewById(R.id.btnSaveVoucherForm);

        Runnable updatePreview = () -> {
            String b = etBrand.getText() != null ? etBrand.getText().toString().trim() : "";
            String d = etDiscount.getText() != null ? etDiscount.getText().toString().trim() : "";
            String p = etPoints.getText() != null ? etPoints.getText().toString().trim() : "";
            String t = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String c = etCode.getText() != null ? etCode.getText().toString().trim().toUpperCase(Locale.US) : "";

            pBrand.setText(b.isEmpty() ? "BRAND NAME" : b.toUpperCase(Locale.US));
            pDiscount.setText(d.isEmpty() ? "Rs. 250 OFF" : d);
            pPoints.setText((p.isEmpty() ? "150" : p) + " Pts");
            pTitle.setText(t.isEmpty() ? "Voucher description appears here" : t);
            pCode.setText(c.isEmpty() ? "KBX-NEW100" : c);
        };

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updatePreview.run(); }
            @Override public void afterTextChanged(Editable s) {}
        };
        etBrand.addTextChangedListener(watcher);
        etDiscount.addTextChangedListener(watcher);
        etPoints.addTextChangedListener(watcher);
        etTitle.addTextChangedListener(watcher);
        etCode.addTextChangedListener(watcher);

        btnGen.setOnClickListener(v -> {
            String b = etBrand.getText() != null ? etBrand.getText().toString().trim().replaceAll("[^A-Za-z0-9]", "") : "KBX";
            String prefix = b.length() >= 3 ? b.substring(0, 3).toUpperCase(Locale.US) : (b.isEmpty() ? "VCH" : b.toUpperCase(Locale.US));
            int num = 100 + new Random().nextInt(900);
            etCode.setText("KBX-" + prefix + num);
        });

        boolean isEdit = existing != null;
        if (isEdit) {
            etBrand.setText(existing.brand);
            etDiscount.setText(existing.discountText);
            etPoints.setText(String.valueOf(existing.costPoints));
            etTitle.setText(existing.title);
            etCode.setText(existing.code);
            btnSave.setText("Update Voucher");
        } else {
            etPoints.setText("150");
            btnSave.setText("Create Voucher");
        }
        updatePreview.run();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Voucher" : "Create New Voucher")
                .setView(form)
                .setNegativeButton("Close", null)
                .create();

        btnSave.setOnClickListener(v -> {
            String brand = etBrand.getText() != null ? etBrand.getText().toString().trim() : "";
            String discount = etDiscount.getText() != null ? etDiscount.getText().toString().trim() : "";
            String ptsStr = etPoints.getText() != null ? etPoints.getText().toString().trim() : "";
            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String code = etCode.getText() != null ? etCode.getText().toString().trim().toUpperCase(Locale.US) : "";

            if (brand.isEmpty() || discount.isEmpty() || title.isEmpty() || code.isEmpty()) {
                Toast.makeText(this, "Please fill all voucher fields", Toast.LENGTH_SHORT).show();
                return;
            }
            int pts;
            try {
                pts = Integer.parseInt(ptsStr);
                if (pts <= 0) throw new NumberFormatException();
            } catch (Exception e) {
                Toast.makeText(this, "Enter valid cost points", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEdit) {
                existing.brand = brand;
                existing.discountText = discount;
                existing.title = title;
                existing.costPoints = pts;
                existing.code = code;
                KabariXDataStore.db(this).updateVoucher(existing);
                Toast.makeText(this, "Voucher updated!", Toast.LENGTH_SHORT).show();
            } else {
                KabariXDataStore.db(this).addVoucher(brand, discount, title, pts, code);
                Toast.makeText(this, "New voucher added! Customers can redeem it now.", Toast.LENGTH_LONG).show();
            }
            dialog.dismiss();
            openModule("VOUCHERS");
        });

        dialog.show();
    }

    // ---------- 4. RIDERS ----------

    private void renderRidersModule() {
        MaterialButton btnAddRider = makePrimaryButton("+ Add New Rider Account", ContextCompat.getColor(this, R.color.kbx_emerald));
        LinearLayout.LayoutParams lpAdd = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        lpAdd.bottomMargin = dp(12);
        btnAddRider.setLayoutParams(lpAdd);
        btnAddRider.setOnClickListener(v -> showAddRiderDialog());
        adminContentContainer.addView(btnAddRider);

        Map<String, Integer> riderJobs = new HashMap<>();
        Map<String, Integer> riderPaid = new HashMap<>();
        for (KabariXDataStore.PickupRequestModel r : KabariXDataStore.pickupRequests) {
            if (!r.riderName.isEmpty()) {
                riderJobs.put(r.riderName, riderJobs.getOrDefault(r.riderName, 0) + 1);
                if ("Completed".equalsIgnoreCase(r.status)) {
                    riderPaid.put(r.riderName, riderPaid.getOrDefault(r.riderName, 0) + r.finalAmount);
                }
            }
        }

        for (KabariXDataStore.UserModel u : KabariXDataStore.users) {
            if (!"Rider".equalsIgnoreCase(u.role)) continue;

            MaterialCardView card = makeCard();
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(14), dp(14), dp(14));

            boolean online = KabariXDataStore.isRiderOnline(this, u.userId);
            LinearLayout headerRow = new LinearLayout(this);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView nameTv = new TextView(this);
            nameTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            nameTv.setText("🚚 " + u.name);
            nameTv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            nameTv.setTextSize(15.5f);
            nameTv.setTypeface(nameTv.getTypeface(), Typeface.BOLD);

            headerRow.addView(nameTv);
            headerRow.addView(makeBadge(
                    !u.isApproved ? "BLOCKED" : (online ? "ONLINE" : "OFFLINE"),
                    !u.isApproved ? Color.parseColor("#FEE2E2") : (online ? Color.parseColor("#D1FAE5") : Color.parseColor("#E2E8F0")),
                    !u.isApproved ? Color.parseColor("#991B1B") : (online ? Color.parseColor("#065F46") : Color.parseColor("#475569"))
            ));

            int jobs = riderJobs.getOrDefault(u.name, 0);
            int paid = riderPaid.getOrDefault(u.name, 0);
            long comm = Math.round(paid * commissionPercent / 100.0);

            TextView tv = new TextView(this);
            tv.setText("Phone: " + u.phone + "  •  Pass: " + u.password
                    + "\nVehicle: " + u.vehicleNo
                    + "\nZone: " + u.address
                    + "\nRides: " + jobs + "  •  Settled: Rs. " + fmt.format(paid) + "  •  Comm: Rs. " + fmt.format(comm));
            tv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            tv.setTextSize(12.5f);
            tv.setPadding(0, dp(6), 0, dp(10));

            LinearLayout btns = new LinearLayout(this);
            btns.setOrientation(LinearLayout.HORIZONTAL);

            MaterialButton btnApprove = u.isApproved
                    ? makeOutlineButton("Block Rider", ContextCompat.getColor(this, R.color.kbx_danger))
                    : makePrimaryButton("Approve Rider", ContextCompat.getColor(this, R.color.kbx_emerald));
            LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(40), 1f);
            b1.rightMargin = dp(8);
            btnApprove.setLayoutParams(b1);
            btnApprove.setOnClickListener(v -> {
                u.isApproved = !u.isApproved;
                KabariXDataStore.db(this).updateUser(u);
                openModule("RIDERS");
            });

            MaterialButton btnEdit = makePrimaryButton("Edit Account", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            btnEdit.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 1f));
            btnEdit.setOnClickListener(v -> showEditAccountDialog(u, "RIDERS"));

            btns.addView(btnApprove);
            btns.addView(btnEdit);
            box.addView(headerRow);
            box.addView(tv);
            box.addView(btns);
            card.addView(box);
            adminContentContainer.addView(card);
        }
    }

    private void showAddRiderDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_admin_account_form, null);
        EditText etName = form.findViewById(R.id.etAccName);
        EditText etPhone = form.findViewById(R.id.etAccPhone);
        EditText etPass = form.findViewById(R.id.etAccPassword);
        EditText etVehicle = form.findViewById(R.id.etAccVehicle);
        EditText etZone = form.findViewById(R.id.etAccZone);
        MaterialSwitch swApproved = form.findViewById(R.id.swAccApproved);
        swApproved.setChecked(KabariXDataStore.isAutoApproveRiders(this));

        new AlertDialog.Builder(this)
                .setTitle("Add New Rider")
                .setView(form)
                .setPositiveButton("Create Rider", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String pass = etPass.getText().toString().trim();
                    if (name.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                        Toast.makeText(this, "Name, phone, and password are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    KabariXDataStore.UserModel created = KabariXDataStore.db(this).registerCustomer(
                            name, phone, pass,
                            etZone.getText().toString().trim().isEmpty() ? "Karachi" : etZone.getText().toString().trim()
                    );
                    if (created == null) {
                        Toast.makeText(this, "This phone number is already registered", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    created.role = "Rider";
                    created.password = pass;
                    created.vehicleNo = etVehicle.getText().toString().trim();
                    created.isApproved = swApproved.isChecked();
                    KabariXDataStore.db(this).updateUser(created);
                    Toast.makeText(this, "Rider added successfully!", Toast.LENGTH_LONG).show();
                    openModule("RIDERS");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ---------- 5. FACTORIES ----------

    private void renderFactoriesModule() {
        MaterialButton btnAddFactory = makePrimaryButton("+ Add New Factory", ContextCompat.getColor(this, R.color.kbx_emerald));
        LinearLayout.LayoutParams lpF = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        lpF.bottomMargin = dp(12);
        btnAddFactory.setLayoutParams(lpF);
        btnAddFactory.setOnClickListener(v -> {
            EditText et = new EditText(this);
            et.setHint("Factory Name");
            et.setPadding(dp(16), dp(12), dp(16), dp(12));
            new AlertDialog.Builder(this)
                    .setTitle("Add Factory")
                    .setView(et)
                    .setPositiveButton("Add", (d, w) -> {
                        String name = et.getText().toString().trim();
                        if (!name.isEmpty()) {
                            KabariXDataStore.factories.add(name);
                            openModule("FACTORIES");
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        adminContentContainer.addView(btnAddFactory);

        Map<String, Double> kgByFactory = new HashMap<>();
        Map<String, Integer> rsByFactory = new HashMap<>();
        for (KabariXDataStore.PickupRequestModel r : KabariXDataStore.pickupRequests) {
            if ("Completed".equalsIgnoreCase(r.status) && !r.factoryName.isEmpty()) {
                kgByFactory.put(r.factoryName, kgByFactory.getOrDefault(r.factoryName, 0.0) + r.actualWeightKg);
                rsByFactory.put(r.factoryName, rsByFactory.getOrDefault(r.factoryName, 0) + r.finalAmount);
            }
        }

        for (int i = 0; i < KabariXDataStore.factories.size(); i++) {
            final int idx = i;
            String fName = KabariXDataStore.factories.get(i);
            double kg = kgByFactory.getOrDefault(fName, 0.0);
            int rs = rsByFactory.getOrDefault(fName, 0);

            MaterialCardView card = makeCard();
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(14), dp(14), dp(14));

            TextView title = new TextView(this);
            title.setText("🏭 " + fName);
            title.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            title.setTextSize(15f);
            title.setTypeface(title.getTypeface(), Typeface.BOLD);

            TextView tv = new TextView(this);
            tv.setText("Total Scrap Received: " + String.format(Locale.US, "%.1f kg", kg)
                    + "  •  Total Paid: Rs. " + fmt.format(rs));
            tv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            tv.setTextSize(13f);
            tv.setPadding(0, dp(4), 0, dp(10));

            MaterialButton btnRename = makeOutlineButton("Update Factory Name", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            btnRename.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(40)));
            btnRename.setOnClickListener(v -> {
                EditText et = new EditText(this);
                et.setText(fName);
                et.setPadding(dp(16), dp(12), dp(16), dp(12));
                new AlertDialog.Builder(this)
                        .setTitle("Update Factory")
                        .setView(et)
                        .setPositiveButton("Save", (d, w) -> {
                            String updated = et.getText().toString().trim();
                            if (!updated.isEmpty()) {
                                KabariXDataStore.factories.set(idx, updated);
                                openModule("FACTORIES");
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            box.addView(title);
            box.addView(tv);
            box.addView(btnRename);
            card.addView(box);
            adminContentContainer.addView(card);
        }
    }

    // ---------- 6. USERS ----------

    private void renderUsersModule() {
        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(0, 0, 0, dp(12));

        String[][] modes = {{"ALL", "All Accounts"}, {"CUSTOMER", "Customers"}, {"RIDER", "Riders"}};
        for (String[] m : modes) {
            MaterialButton b = makeFilterChip(m[1], userFilter.equals(m[0]));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            lp.rightMargin = dp(6);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                userFilter = m[0];
                openModule("USERS");
            });
            filterRow.addView(b);
        }
        adminContentContainer.addView(filterRow);

        for (KabariXDataStore.UserModel u : KabariXDataStore.users) {
            if ("Admin".equalsIgnoreCase(u.role)) continue;
            if ("CUSTOMER".equals(userFilter) && !"Customer".equalsIgnoreCase(u.role)) continue;
            if ("RIDER".equals(userFilter) && !"Rider".equalsIgnoreCase(u.role)) continue;

            MaterialCardView card = makeCard();
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(14), dp(14), dp(14), dp(14));

            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);

            TextView name = new TextView(this);
            name.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            name.setText(u.name);
            name.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_primary));
            name.setTextSize(15f);
            name.setTypeface(name.getTypeface(), Typeface.BOLD);

            boolean isRider = "Rider".equalsIgnoreCase(u.role);
            TextView roleBadge = makeBadge(
                    u.role.toUpperCase(Locale.US),
                    isRider ? Color.parseColor("#E0F2FE") : Color.parseColor("#D1FAE5"),
                    isRider ? Color.parseColor("#0369A1") : Color.parseColor("#065F46")
            );
            top.addView(name);
            top.addView(roleBadge);

            TextView tv = new TextView(this);
            tv.setText("Phone: " + u.phone + "  •  Password: " + u.password
                    + "\nAddress / Zone: " + u.address
                    + "\nEco-Points: " + u.ecoPoints + "  •  Status: " + (u.isApproved ? "Active" : "Blocked"));
            tv.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
            tv.setTextSize(12.5f);
            tv.setPadding(0, dp(6), 0, dp(10));

            MaterialButton btnEdit = makePrimaryButton("Edit Account & Password", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
            btnEdit.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(40)));
            btnEdit.setOnClickListener(v -> showEditAccountDialog(u, "USERS"));

            box.addView(top);
            box.addView(tv);
            box.addView(btnEdit);
            card.addView(box);
            adminContentContainer.addView(card);
        }
    }

    private void showEditAccountDialog(KabariXDataStore.UserModel u, String returnModule) {
        View form = getLayoutInflater().inflate(R.layout.dialog_admin_account_form, null);
        EditText etName = form.findViewById(R.id.etAccName);
        EditText etPhone = form.findViewById(R.id.etAccPhone);
        EditText etPass = form.findViewById(R.id.etAccPassword);
        EditText etVehicle = form.findViewById(R.id.etAccVehicle);
        EditText etZone = form.findViewById(R.id.etAccZone);
        MaterialSwitch swApproved = form.findViewById(R.id.swAccApproved);

        etName.setText(u.name);
        etPhone.setText(u.phone);
        etPass.setText(u.password);
        etVehicle.setText(u.vehicleNo);
        etZone.setText(u.address);
        swApproved.setChecked(u.isApproved);

        new AlertDialog.Builder(this)
                .setTitle("Edit Account (" + u.role + ")")
                .setView(form)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = etName.getText().toString().trim();
                    String newPhone = etPhone.getText().toString().trim();
                    String newPass = etPass.getText().toString().trim();
                    if (newName.isEmpty() || newPhone.isEmpty() || newPass.isEmpty()) {
                        Toast.makeText(this, "Name, phone, and password cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    u.name = newName;
                    u.phone = newPhone;
                    u.password = newPass;
                    u.vehicleNo = etVehicle.getText().toString().trim();
                    u.address = etZone.getText().toString().trim();
                    u.isApproved = swApproved.isChecked();
                    KabariXDataStore.db(this).updateUser(u);
                    Toast.makeText(this, "Account updated!", Toast.LENGTH_SHORT).show();
                    openModule(returnModule);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ---------- 7. SETTINGS ----------

    private void renderSettingsModule() {
        int minKg = KabariXDataStore.getMinPickupKg(this);
        int ptsPerKg = KabariXDataStore.getEcoPointsPerKg(this);
        String supportPhone = KabariXDataStore.getSupportPhone(this);
        String supportEmail = KabariXDataStore.getSupportEmail(this);
        boolean autoApprove = KabariXDataStore.isAutoApproveRiders(this);
        boolean maintenance = KabariXDataStore.isMaintenanceMode(this);

        // Hero Banner
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackgroundResource(R.drawable.bg_hero_emerald);
        hero.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView hLabel = new TextView(this);
        hLabel.setText("SYSTEM CONFIGURATION");
        hLabel.setTextColor(0xFFA7F3D0);
        hLabel.setTextSize(11f);
        hLabel.setTypeface(hLabel.getTypeface(), Typeface.BOLD);
        TextView hVal = new TextView(this);
        hVal.setText("KabariX Control Panel");
        hVal.setTextColor(Color.WHITE);
        hVal.setTextSize(21f);
        hVal.setTypeface(hVal.getTypeface(), Typeface.BOLD);
        TextView hSub = new TextView(this);
        hSub.setText("Comm: " + commissionPercent + "%  •  Min: " + minKg + " kg  •  Pts: " + ptsPerKg + "/kg");
        hSub.setTextColor(0xFFD1FAE5);
        hSub.setTextSize(12.5f);
        hSub.setPadding(0, dp(3), 0, 0);
        hero.addView(hLabel);
        hero.addView(hVal);
        hero.addView(hSub);
        adminContentContainer.addView(hero);

        LinearLayout spacer = new LinearLayout(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(12)));
        adminContentContainer.addView(spacer);

        // 1. Economics & Pickup Rules
        MaterialCardView econCard = makeCard();
        LinearLayout econBox = new LinearLayout(this);
        econBox.setOrientation(LinearLayout.VERTICAL);
        econBox.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView econHead = new TextView(this);
        econHead.setText("Economics & Pickup Rules");
        econHead.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        econHead.setTextSize(15.5f);
        econHead.setTypeface(econHead.getTypeface(), Typeface.BOLD);

        TextView econDesc = new TextView(this);
        econDesc.setText("Rider Commission: " + commissionPercent + "%\n"
                + "Minimum Pickup Weight: " + minKg + " kg\n"
                + "Customer Reward Rate: " + ptsPerKg + " Eco-Points / kg");
        econDesc.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
        econDesc.setTextSize(13f);
        econDesc.setPadding(0, dp(6), 0, dp(12));

        MaterialButton btnComm = makePrimaryButton("Change Rider Commission %", ContextCompat.getColor(this, R.color.kbx_emerald));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
        cLp.bottomMargin = dp(8);
        btnComm.setLayoutParams(cLp);
        btnComm.setOnClickListener(v -> showNumberSettingDialog("Rider Commission %", commissionPercent, 0, 100, val -> {
            commissionPercent = val;
            KabariXDataStore.setCommissionPercent(this, val);
            Toast.makeText(this, "Commission set to " + val + "%", Toast.LENGTH_SHORT).show();
            openModule("SETTINGS");
        }));

        LinearLayout twoBtn = new LinearLayout(this);
        twoBtn.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton btnMinKg = makeOutlineButton("Min Weight (" + minKg + " kg)", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        mLp.rightMargin = dp(6);
        btnMinKg.setLayoutParams(mLp);
        btnMinKg.setOnClickListener(v -> showNumberSettingDialog("Minimum Pickup Weight (kg)", minKg, 1, 500, val -> {
            KabariXDataStore.setMinPickupKg(this, val);
            Toast.makeText(this, "Minimum pickup weight: " + val + " kg", Toast.LENGTH_SHORT).show();
            openModule("SETTINGS");
        }));

        MaterialButton btnPts = makeOutlineButton("Eco-Pts (" + ptsPerKg + "/kg)", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        btnPts.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 1f));
        btnPts.setOnClickListener(v -> showNumberSettingDialog("Eco-Points per kg", ptsPerKg, 1, 1000, val -> {
            KabariXDataStore.setEcoPointsPerKg(this, val);
            Toast.makeText(this, "Eco-Points rate: " + val + " pts/kg", Toast.LENGTH_SHORT).show();
            openModule("SETTINGS");
        }));

        twoBtn.addView(btnMinKg);
        twoBtn.addView(btnPts);
        econBox.addView(econHead);
        econBox.addView(econDesc);
        econBox.addView(btnComm);
        econBox.addView(twoBtn);
        econCard.addView(econBox);
        adminContentContainer.addView(econCard);

        // 2. Operations & Controls
        MaterialCardView opsCard = makeCard();
        LinearLayout opsBox = new LinearLayout(this);
        opsBox.setOrientation(LinearLayout.VERTICAL);
        opsBox.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView opsHead = new TextView(this);
        opsHead.setText("Operations & Controls");
        opsHead.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        opsHead.setTextSize(15.5f);
        opsHead.setTypeface(opsHead.getTypeface(), Typeface.BOLD);

        MaterialSwitch swAuto = new MaterialSwitch(this);
        swAuto.setText("Auto-Approve New Riders");
        swAuto.setChecked(autoApprove);
        swAuto.setOnCheckedChangeListener((b, checked) -> {
            KabariXDataStore.setAutoApproveRiders(this, checked);
            Toast.makeText(this, checked ? "New riders auto-approved by default" : "Manual rider approval enabled", Toast.LENGTH_SHORT).show();
        });

        MaterialSwitch swMaint = new MaterialSwitch(this);
        swMaint.setText("Maintenance Mode (Pause Bookings)");
        swMaint.setChecked(maintenance);
        swMaint.setOnCheckedChangeListener((b, checked) -> {
            KabariXDataStore.setMaintenanceMode(this, checked);
            Toast.makeText(this, checked ? "Maintenance mode ON: bookings paused" : "Bookings resumed!", Toast.LENGTH_SHORT).show();
        });

        MaterialSwitch swDark = new MaterialSwitch(this);
        swDark.setText("Dark Mode");
        swDark.setChecked(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);
        swDark.setOnCheckedChangeListener((b, checked) -> AppCompatDelegate.setDefaultNightMode(
                checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO));

        opsBox.addView(opsHead);
        opsBox.addView(swAuto);
        opsBox.addView(swMaint);
        opsBox.addView(swDark);
        opsCard.addView(opsBox);
        adminContentContainer.addView(opsCard);

        // 3. Support Contact Settings
        MaterialCardView supCard = makeCard();
        LinearLayout supBox = new LinearLayout(this);
        supBox.setOrientation(LinearLayout.VERTICAL);
        supBox.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView supHead = new TextView(this);
        supHead.setText("Support & Dispatch Helpline");
        supHead.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        supHead.setTextSize(15.5f);
        supHead.setTypeface(supHead.getTypeface(), Typeface.BOLD);

        TextView supInfo = new TextView(this);
        supInfo.setText("Phone: " + supportPhone + "\nEmail: " + supportEmail);
        supInfo.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
        supInfo.setTextSize(13f);
        supInfo.setPadding(0, dp(4), 0, dp(10));

        MaterialButton btnSup = makeOutlineButton("Edit Support Helpline Info", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        btnSup.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(42)));
        btnSup.setOnClickListener(v -> showSupportContactDialog(supportPhone, supportEmail));

        supBox.addView(supHead);
        supBox.addView(supInfo);
        supBox.addView(btnSup);
        supCard.addView(supBox);
        adminContentContainer.addView(supCard);

        // 4. Security & Reports
        MaterialCardView secCard = makeCard();
        LinearLayout secBox = new LinearLayout(this);
        secBox.setOrientation(LinearLayout.VERTICAL);
        secBox.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView secHead = new TextView(this);
        secHead.setText("Security & Reports");
        secHead.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        secHead.setTextSize(15.5f);
        secHead.setTypeface(secHead.getTypeface(), Typeface.BOLD);

        MaterialButton btnPass = makePrimaryButton("Change Admin Password", ContextCompat.getColor(this, R.color.kbx_emerald_dark));
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(42));
        pLp.topMargin = dp(10);
        pLp.bottomMargin = dp(8);
        btnPass.setLayoutParams(pLp);
        btnPass.setOnClickListener(v -> showChangeAdminPasswordDialog());

        MaterialButton btnReport = makeOutlineButton("Copy Full Dispatch Report", ContextCompat.getColor(this, R.color.kbx_emerald));
        btnReport.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(42)));
        btnReport.setOnClickListener(v -> copyExecutiveReport());

        secBox.addView(secHead);
        secBox.addView(btnPass);
        secBox.addView(btnReport);
        secCard.addView(secBox);
        adminContentContainer.addView(secCard);
    }

    private interface IntSettingCallback {
        void onSave(int val);
    }

    private void showNumberSettingDialog(String title, int current, int min, int max, IntSettingCallback cb) {
        EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setText(String.valueOf(current));
        et.setPadding(dp(18), dp(14), dp(18), dp(14));
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(et)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        int val = Integer.parseInt(et.getText().toString().trim());
                        val = Math.max(min, Math.min(max, val));
                        cb.onSave(val);
                    } catch (Exception ignored) {
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showSupportContactDialog(String phone, String email) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText etPhone = new EditText(this);
        etPhone.setHint("Helpline Phone");
        etPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        etPhone.setText(phone);

        EditText etEmail = new EditText(this);
        etEmail.setHint("Support Email");
        etEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etEmail.setText(email);

        form.addView(etPhone);
        form.addView(etEmail);

        new AlertDialog.Builder(this)
                .setTitle("Edit Support Helpline")
                .setView(form)
                .setPositiveButton("Save", (d, w) -> {
                    String p = etPhone.getText().toString().trim();
                    String e = etEmail.getText().toString().trim();
                    if (!p.isEmpty()) KabariXDataStore.setSupportPhone(this, p);
                    if (!e.isEmpty()) KabariXDataStore.setSupportEmail(this, e);
                    Toast.makeText(this, "Support contact updated!", Toast.LENGTH_SHORT).show();
                    openModule("SETTINGS");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showChangeAdminPasswordDialog() {
        KabariXDataStore.UserModel admin = null;
        for (KabariXDataStore.UserModel u : KabariXDataStore.users) {
            if ("Admin".equalsIgnoreCase(u.role)) {
                admin = u;
                break;
            }
        }
        if (admin == null) {
            Toast.makeText(this, "Admin account not found", Toast.LENGTH_SHORT).show();
            return;
        }
        final KabariXDataStore.UserModel target = admin;

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText etOld = new EditText(this);
        etOld.setHint("Current Admin Password");
        etOld.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText etNew = new EditText(this);
        etNew.setHint("New Admin Password");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        form.addView(etOld);
        form.addView(etNew);

        new AlertDialog.Builder(this)
                .setTitle("Change Admin Password")
                .setView(form)
                .setPositiveButton("Update", (d, w) -> {
                    String oldP = etOld.getText().toString().trim();
                    String newP = etNew.getText().toString().trim();
                    if (!oldP.equals(target.password)) {
                        Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newP.length() < 4) {
                        Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    target.password = newP;
                    KabariXDataStore.db(this).updateUser(target);
                    Toast.makeText(this, "Admin password updated in SQLite!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void copyExecutiveReport() {
        int total = KabariXDataStore.pickupRequests.size();
        int pending = 0, accepted = 0, paid = 0, gross = 0;
        double kg = 0;
        for (KabariXDataStore.PickupRequestModel r : KabariXDataStore.pickupRequests) {
            if ("Pending".equalsIgnoreCase(r.status)) pending++;
            else if ("Accepted".equalsIgnoreCase(r.status)) accepted++;
            else if ("Completed".equalsIgnoreCase(r.status)) {
                paid++;
                gross += r.finalAmount;
                kg += r.actualWeightKg;
            }
        }
        long comm = Math.round(gross * commissionPercent / 100.0);
        String report = "KabariX Executive Dispatch Report"
                + "\n---------------------------------"
                + "\nTotal Orders: " + total
                + "\nPending: " + pending + " | Accepted: " + accepted + " | Paid: " + paid
                + "\nVerified Scrap Weight: " + String.format(Locale.US, "%.1f kg", kg)
                + "\nTotal Paid Amount: Rs. " + fmt.format(gross)
                + "\nCommission (" + commissionPercent + "%): Rs. " + fmt.format(comm)
                + "\nScrap Categories: " + KabariXDataStore.scrapTypes.size()
                + "\nVouchers: " + KabariXDataStore.vouchers.size()
                + "\nSupport: " + KabariXDataStore.getSupportPhone(this) + " (" + KabariXDataStore.getSupportEmail(this) + ")";

        ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cb != null) {
            cb.setPrimaryClip(ClipData.newPlainText("KabariX Report", report));
            Toast.makeText(this, "Executive report copied to clipboard!", Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int val) {
        return (int) (val * getResources().getDisplayMetrics().density);
    }
}