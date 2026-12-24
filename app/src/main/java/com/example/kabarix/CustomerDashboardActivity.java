package com.example.kabarix;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CustomerDashboardActivity extends AppCompatActivity {

    private interface AuthCallback {
        void onAuthenticated();
    }

    BottomNavigationView customerBottomNav;
    LinearLayout customerHeader;
    TextView txtHeaderInitials, txtHeaderLocation;
    ImageButton btnHeaderNotify;

    ScrollView tabCustomerHome, tabCustomerSell, tabCustomerProfile;
    LinearLayout tabCustomerPickups;

    // Home Views
    TextView txtWelcomeUser, txtTotalEarned, txtTotalRecycled, txtCompletedCount, txtEcoPoints;
    TextView txtTierBadge, txtTierPercent;
    ProgressBar progressEcoTier;
    View viewLiveDot;
    LinearLayout containerVouchers, containerScrapRatesGrid;
    MaterialButton btnGoToSell, btnHeroSellNow;

    // Sell Views
    Spinner spinnerScrapType;
    TextInputEditText etScrapWeight, etPickupPhone, etPickupAddress;
    MaterialButton btnAddBundleItem, btnConfirmPickup;
    TextView txtQuickItemPreview, txtCartHeader, txtEmptyCart, txtEstimatedPayout, txtEstimatedPoints;
    LinearLayout containerCartItems;
    MaterialCardView cardPayJazzCash, cardPayEasyPaisa, cardPayCash;
    TextView txtPayJazzTick, txtPayEasyTick, txtPayCashTick;
    String selectedPayment = "JazzCash";

    // Pickups Views
    TextView txtPickupsSummaryChip, txtNoPickups;
    RecyclerView rvCustomerPickups;
    CustomerPickupAdapter pickupAdapter;
    List<KabariXDataStore.PickupRequestModel> myPickups = new ArrayList<>();

    // Profile Views
    TextView txtProfileAvatar, txtProfileHeaderName, txtProfileHeaderEmail, txtProfileStatsLine;
    TextView txtProfEarnedStat, txtProfKgStat, txtProfPickupsStat;
    TextInputEditText etProfileName, etProfilePhone, etProfileEmail, etProfileAddress;
    MaterialButton btnSaveProfile, btnLogoutCustomer;
    MaterialSwitch switchCustomerDark;

    List<KabariXDataStore.CartItem> cartItems = new ArrayList<>();
    NumberFormat fmt = NumberFormat.getNumberInstance(Locale.US);
    private int pendingNavId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        KabariXDataStore.syncFromDb(this);
        cartItems = KabariXDataStore.db(this).getCartItems();

        customerHeader = findViewById(R.id.customerHeader);
        customerBottomNav = findViewById(R.id.customerBottomNav);
        txtHeaderInitials = findViewById(R.id.txtHeaderInitials);
        txtHeaderLocation = findViewById(R.id.txtHeaderLocation);
        btnHeaderNotify = findViewById(R.id.btnHeaderNotify);

        applySystemBarInsets();

        tabCustomerHome = findViewById(R.id.tabCustomerHome);
        tabCustomerSell = findViewById(R.id.tabCustomerSell);
        tabCustomerPickups = findViewById(R.id.tabCustomerPickups);
        tabCustomerProfile = findViewById(R.id.tabCustomerProfile);

        // Home
        txtWelcomeUser = findViewById(R.id.txtWelcomeUser);
        txtTotalEarned = findViewById(R.id.txtTotalEarned);
        txtTotalRecycled = findViewById(R.id.txtTotalRecycled);
        txtCompletedCount = findViewById(R.id.txtCompletedCount);
        txtEcoPoints = findViewById(R.id.txtEcoPoints);
        txtTierBadge = findViewById(R.id.txtTierBadge);
        txtTierPercent = findViewById(R.id.txtTierPercent);
        progressEcoTier = findViewById(R.id.progressEcoTier);
        viewLiveDot = findViewById(R.id.viewLiveDot);
        containerVouchers = findViewById(R.id.containerVouchers);
        containerScrapRatesGrid = findViewById(R.id.containerScrapRatesGrid);
        btnGoToSell = findViewById(R.id.btnGoToSell);
        btnHeroSellNow = findViewById(R.id.btnHeroSellNow);

        // Sell
        spinnerScrapType = findViewById(R.id.spinnerScrapType);
        etScrapWeight = findViewById(R.id.etScrapWeight);
        etPickupPhone = findViewById(R.id.etPickupPhone);
        etPickupAddress = findViewById(R.id.etPickupAddress);
        btnAddBundleItem = findViewById(R.id.btnAddBundleItem);
        btnConfirmPickup = findViewById(R.id.btnConfirmPickup);
        txtQuickItemPreview = findViewById(R.id.txtQuickItemPreview);
        txtCartHeader = findViewById(R.id.txtCartHeader);
        txtEmptyCart = findViewById(R.id.txtEmptyCart);
        txtEstimatedPayout = findViewById(R.id.txtEstimatedPayout);
        txtEstimatedPoints = findViewById(R.id.txtEstimatedPoints);
        containerCartItems = findViewById(R.id.containerCartItems);
        cardPayJazzCash = findViewById(R.id.cardPayJazzCash);
        cardPayEasyPaisa = findViewById(R.id.cardPayEasyPaisa);
        cardPayCash = findViewById(R.id.cardPayCash);
        txtPayJazzTick = findViewById(R.id.txtPayJazzTick);
        txtPayEasyTick = findViewById(R.id.txtPayEasyTick);
        txtPayCashTick = findViewById(R.id.txtPayCashTick);

        // Pickups
        txtPickupsSummaryChip = findViewById(R.id.txtPickupsSummaryChip);
        rvCustomerPickups = findViewById(R.id.rvCustomerPickups);
        txtNoPickups = findViewById(R.id.txtNoPickups);

        // Profile
        txtProfileAvatar = findViewById(R.id.txtProfileAvatar);
        txtProfileHeaderName = findViewById(R.id.txtProfileHeaderName);
        txtProfileHeaderEmail = findViewById(R.id.txtProfileHeaderEmail);
        txtProfileStatsLine = findViewById(R.id.txtProfileStatsLine);
        txtProfEarnedStat = findViewById(R.id.txtProfEarnedStat);
        txtProfKgStat = findViewById(R.id.txtProfKgStat);
        txtProfPickupsStat = findViewById(R.id.txtProfPickupsStat);
        etProfileName = findViewById(R.id.etProfileName);
        etProfilePhone = findViewById(R.id.etProfilePhone);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfileAddress = findViewById(R.id.etProfileAddress);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        switchCustomerDark = findViewById(R.id.switchCustomerDark);
        btnLogoutCustomer = findViewById(R.id.btnLogoutCustomer);

        txtHeaderInitials.setOnClickListener(v -> {
            if (!KabariXDataStore.isLoggedIn()) {
                showAuthGateDialog("Sign in as Customer, Rider, or Admin.", () -> {
                    loadProfileFields();
                    showTabWithAnimation(tabCustomerProfile);
                });
            } else {
                customerBottomNav.setSelectedItemId(R.id.nav_cust_profile);
            }
        });

        btnHeaderNotify.setOnClickListener(v -> showNotificationsSafe());

        startLiveDotPulse();
        setupHome();
        setupSellCalculator();
        setupPickups();
        setupProfile();

        customerBottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_cust_home) {
                refreshHomeStats();
                showTabWithAnimation(tabCustomerHome);
                return true;
            }
            if (id == R.id.nav_cust_sell) {
                fillContactDefaults();
                showTabWithAnimation(tabCustomerSell);
                return true;
            }
            if (id == R.id.nav_cust_pickups) {
                if (!KabariXDataStore.isLoggedIn()) {
                    pendingNavId = R.id.nav_cust_pickups;
                    showAuthGateDialog("Sign in to view your pickups and verified SQLite receipts.", () -> {
                        refreshPickupsList();
                        showTabWithAnimation(tabCustomerPickups);
                        rvCustomerPickups.scheduleLayoutAnimation();
                    });
                    return false;
                }
                refreshPickupsList();
                showTabWithAnimation(tabCustomerPickups);
                rvCustomerPickups.scheduleLayoutAnimation();
                return true;
            }
            if (id == R.id.nav_cust_profile) {
                if (!KabariXDataStore.isLoggedIn()) {
                    pendingNavId = R.id.nav_cust_profile;
                    showAuthGateDialog("Sign in as Customer, Rider, or Admin.", () -> {
                        loadProfileFields();
                        showTabWithAnimation(tabCustomerProfile);
                    });
                    return false;
                }
                loadProfileFields();
                showTabWithAnimation(tabCustomerProfile);
                return true;
            }
            return false;
        });
    }

    private void showNotificationsSafe() {
        String[][] items = {
                {"Copper Wire Rate Surge", "Copper Wire rose to Rs. 1,450/kg across Karachi today."},
                {"Eco-Points Booster", "Earn +10 Eco-Points per kg and redeem vouchers in one tap."},
                {"SQLite Receipt Backup", "All confirmed pickups and receipts stay saved even after closing the app."}
        };

        try {
            BottomSheetDialog sheet = new BottomSheetDialog(this);
            View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_notifications, null);
            LinearLayout container = view.findViewById(R.id.containerNotifications);
            MaterialButton btnClose = view.findViewById(R.id.btnCloseNotifications);

            for (String[] item : items) {
                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setBackgroundColor(ContextCompat.getColor(this, R.color.kbx_surface_alt));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 0, 0, 20);
                box.setLayoutParams(lp);
                box.setPadding(34, 26, 34, 26);

                TextView title = new TextView(this);
                title.setText("🌿 " + item[0]);
                title.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
                title.setTextSize(14.5f);
                title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);

                TextView body = new TextView(this);
                body.setText(item[1]);
                body.setTextColor(ContextCompat.getColor(this, R.color.kbx_text_secondary));
                body.setTextSize(13f);
                body.setPadding(0, 6, 0, 0);

                box.addView(title);
                box.addView(body);
                container.addView(box);
            }

            btnClose.setOnClickListener(v -> sheet.dismiss());
            sheet.setContentView(view);
            sheet.show();
        } catch (Exception e) {
            new AlertDialog.Builder(this)
                    .setTitle("🌿 Green Alerts & Updates")
                    .setMessage("• Copper Wire rose to Rs. 1,450/kg\n• +10 Eco-Points per kg\n• Receipts saved in SQLite")
                    .setPositiveButton("Close", null)
                    .show();
        }
    }

    private void showAuthGateDialog(String subtitle, AuthCallback callback) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_auth_gate, null);
        TextView txtSubtitle = view.findViewById(R.id.txtAuthSubtitle);
        MaterialButton btnRoleCustomer = view.findViewById(R.id.btnRoleCustomer);
        MaterialButton btnRoleRider = view.findViewById(R.id.btnRoleRider);
        MaterialButton btnRoleAdmin = view.findViewById(R.id.btnRoleAdmin);

        TextInputEditText etPhone = view.findViewById(R.id.etAuthPhone);
        TextInputEditText etPass = view.findViewById(R.id.etAuthPassword);
        TextInputLayout tilName = view.findViewById(R.id.tilAuthName);
        TextInputEditText etName = view.findViewById(R.id.etAuthName);
        TextInputLayout tilAddr = view.findViewById(R.id.tilAuthAddress);
        TextInputEditText etAddr = view.findViewById(R.id.etAuthAddress);
        MaterialButton btnSubmit = view.findViewById(R.id.btnAuthSubmit);
        MaterialButton btnToggle = view.findViewById(R.id.btnAuthToggleMode);

        txtSubtitle.setText(subtitle);
        final String[] selectedRole = {"Customer"};
        final boolean[] registerMode = {false};

        Runnable applyRoleDemo = () -> {
            if ("Rider".equals(selectedRole[0])) {
                etPhone.setText("03009876543");
                etPass.setText("12345");
                btnToggle.setVisibility(View.GONE);
                registerMode[0] = false;
                tilName.setVisibility(View.GONE);
                tilAddr.setVisibility(View.GONE);
            } else if ("Admin".equals(selectedRole[0])) {
                etPhone.setText("03110000000");
                etPass.setText("admin");
                btnToggle.setVisibility(View.GONE);
                registerMode[0] = false;
                tilName.setVisibility(View.GONE);
                tilAddr.setVisibility(View.GONE);
            } else {
                etPhone.setText("03001234567");
                etPass.setText("12345");
                btnToggle.setVisibility(View.VISIBLE);
            }
            btnRoleCustomer.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    "Customer".equals(selectedRole[0]) ? R.color.kbx_mint_soft : R.color.kbx_card)));
            btnRoleRider.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    "Rider".equals(selectedRole[0]) ? R.color.kbx_mint_soft : R.color.kbx_card)));
            btnRoleAdmin.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    "Admin".equals(selectedRole[0]) ? R.color.kbx_mint_soft : R.color.kbx_card)));
        };

        btnRoleCustomer.setOnClickListener(v -> { selectedRole[0] = "Customer"; applyRoleDemo.run(); });
        btnRoleRider.setOnClickListener(v -> { selectedRole[0] = "Rider"; applyRoleDemo.run(); });
        btnRoleAdmin.setOnClickListener(v -> { selectedRole[0] = "Admin"; applyRoleDemo.run(); });
        applyRoleDemo.run();

        btnToggle.setOnClickListener(v -> {
            registerMode[0] = !registerMode[0];
            tilName.setVisibility(registerMode[0] ? View.VISIBLE : View.GONE);
            tilAddr.setVisibility(registerMode[0] ? View.VISIBLE : View.GONE);
            btnSubmit.setText(registerMode[0] ? "Create Account & Continue" : "Login & Continue");
            btnToggle.setText(registerMode[0] ? "Already have an account? Login" : "Create New Customer Account");
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(true)
                .create();

        btnSubmit.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            if (phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter phone and password", Toast.LENGTH_SHORT).show();
                return;
            }

            KabariXDataStore.UserModel user;
            if (registerMode[0]) {
                String name = etName.getText().toString().trim();
                String addr = etAddr.getText().toString().trim();
                if (name.isEmpty() || addr.isEmpty()) {
                    Toast.makeText(this, "Enter name and pickup address", Toast.LENGTH_SHORT).show();
                    return;
                }
                user = KabariXDataStore.db(this).registerCustomer(name, phone, pass, addr);
                if (user == null) {
                    Toast.makeText(this, "Phone already registered. Switch to Login.", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                user = KabariXDataStore.db(this).loginUser(phone, pass);
                if (user == null) {
                    Toast.makeText(this, "Invalid phone or password", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            KabariXDataStore.currentUser = user;
            KabariXDataStore.db(this).setLoggedInUserId(user.userId);
            KabariXDataStore.syncFromDb(this);
            dialog.dismiss();

            if ("Rider".equalsIgnoreCase(user.role)) {
                startActivity(new Intent(this, RiderDashboardActivity.class));
                finish();
                return;
            }
            if ("Admin".equalsIgnoreCase(user.role)) {
                startActivity(new Intent(this, AdminDashboardActivity.class));
                finish();
                return;
            }

            fillContactDefaults();
            refreshHomeStats();
            loadProfileFields();

            if (pendingNavId != -1) {
                int navToOpen = pendingNavId;
                pendingNavId = -1;
                customerBottomNav.setSelectedItemId(navToOpen);
            }
            if (callback != null) callback.onAuthenticated();
        });

        dialog.show();
    }

    private void fillContactDefaults() {
        if (KabariXDataStore.currentUser != null) {
            if (etPickupPhone.getText().toString().trim().isEmpty()) {
                etPickupPhone.setText(KabariXDataStore.currentUser.phone);
            }
            if (etPickupAddress.getText().toString().trim().isEmpty()) {
                etPickupAddress.setText(KabariXDataStore.currentUser.address);
            }
        }
    }

    private void applySystemBarInsets() {
        int dp16 = (int) (16 * getResources().getDisplayMetrics().density);
        int dp12 = (int) (12 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(customerHeader, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(dp16, bars.top + dp12, dp16, dp12);
            return insets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(customerBottomNav, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });
    }

    private void showTabWithAnimation(View target) {
        View[] tabs = {tabCustomerHome, tabCustomerSell, tabCustomerPickups, tabCustomerProfile};
        for (View t : tabs) {
            if (t == target) {
                if (t.getVisibility() != View.VISIBLE) {
                    t.setVisibility(View.VISIBLE);
                    t.setAlpha(0f);
                    t.setTranslationY(24f);
                    t.animate().alpha(1f).translationY(0f).setDuration(240).start();
                }
            } else {
                t.setVisibility(View.GONE);
            }
        }
    }

    private void startLiveDotPulse() {
        ObjectAnimator pulse = ObjectAnimator.ofFloat(viewLiveDot, "alpha", 1f, 0.2f);
        pulse.setDuration(900);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.start();
    }

    private void animateNumber(TextView tv, int target, String prefix, String suffix) {
        ValueAnimator animator = ValueAnimator.ofInt(0, target);
        animator.setDuration(650);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(anim -> tv.setText(prefix + fmt.format((int) anim.getAnimatedValue()) + suffix));
        animator.start();
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "KX";
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private void updateHeaderMeta() {
        if (KabariXDataStore.currentUser == null) {
            txtHeaderInitials.setText("KX");
            txtHeaderLocation.setText("Guest Mode • Karachi");
        } else {
            KabariXDataStore.UserModel u = KabariXDataStore.currentUser;
            txtHeaderInitials.setText(getInitials(u.name));
            txtHeaderLocation.setText(u.address.length() > 30 ? u.address.substring(0, 30) + "..." : u.address);
        }
    }

    private void setupHome() {
        btnGoToSell.setOnClickListener(v -> customerBottomNav.setSelectedItemId(R.id.nav_cust_sell));
        btnHeroSellNow.setOnClickListener(v -> customerBottomNav.setSelectedItemId(R.id.nav_cust_sell));
        refreshHomeStats();
    }

    private void populateHomeScrapRates() {
        if (containerScrapRatesGrid == null) return;
        containerScrapRatesGrid.removeAllViews();

        List<KabariXDataStore.ScrapTypeModel> list = KabariXDataStore.scrapTypes;
        String[] bgTints = {"#E2E8F0", "#DBEAFE", "#FEF3C7", "#CCFBF1", "#FFEDD5", "#E0E7FF", "#DCFCE7", "#FCE7F3"};

        int count = list.size();
        for (int i = 0; i < count; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            for (int col = 0; col < 2; col++) {
                int idx = i + col;
                if (idx < count) {
                    KabariXDataStore.ScrapTypeModel scrap = list.get(idx);
                    View card = LayoutInflater.from(this).inflate(R.layout.item_scrap_rate, row, false);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                    int m = (int) (5 * getResources().getDisplayMetrics().density);
                    lp.setMargins(m, m, m, m);
                    card.setLayoutParams(lp);

                    TextView txtTrend = card.findViewById(R.id.txtScrapTrend);
                    TextView txtEmoji = card.findViewById(R.id.txtScrapEmoji);
                    TextView txtName = card.findViewById(R.id.txtScrapName);
                    TextView txtRate = card.findViewById(R.id.txtScrapRate);

                    String trend = scrap.trendText != null ? scrap.trendText : "Stable";
                    txtTrend.setText(trend);
                    if (trend.startsWith("+")) {
                        txtTrend.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D1FAE5")));
                        txtTrend.setTextColor(Color.parseColor("#065F46"));
                    } else if (trend.startsWith("-")) {
                        txtTrend.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
                        txtTrend.setTextColor(Color.parseColor("#991B1B"));
                    } else {
                        txtTrend.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E2E8F0")));
                        txtTrend.setTextColor(Color.parseColor("#334155"));
                    }

                    txtEmoji.setText(scrap.emoji);
                    txtEmoji.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(bgTints[idx % bgTints.length])));
                    txtName.setText(scrap.name);
                    txtRate.setText("Rs. " + fmt.format(scrap.ratePerKg) + " / " + scrap.unit);

                    final int targetPos = idx;
                    card.setOnClickListener(v -> v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).withEndAction(() -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        refreshSellSpinner();
                        customerBottomNav.setSelectedItemId(R.id.nav_cust_sell);
                        if (targetPos < spinnerScrapType.getCount()) {
                            spinnerScrapType.setSelection(targetPos);
                        }
                    }).start());

                    row.addView(card);
                } else {
                    View spacer = new View(this);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 0, 1f);
                    int m = (int) (5 * getResources().getDisplayMetrics().density);
                    lp.setMargins(m, m, m, m);
                    spacer.setLayoutParams(lp);
                    row.addView(spacer);
                }
            }
            containerScrapRatesGrid.addView(row);
        }
    }

    private void refreshSellSpinner() {
        if (spinnerScrapType == null) return;
        int prevPos = Math.max(0, spinnerScrapType.getSelectedItemPosition());
        List<String> spinnerLabels = new ArrayList<>();
        for (KabariXDataStore.ScrapTypeModel s : KabariXDataStore.scrapTypes) {
            spinnerLabels.add(s.emoji + "  " + s.name + "  (Rs. " + s.ratePerKg + "/" + s.unit + ")");
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, spinnerLabels);
        spinnerScrapType.setAdapter(spinnerAdapter);
        if (!spinnerLabels.isEmpty()) {
            spinnerScrapType.setSelection(Math.min(prevPos, spinnerLabels.size() - 1));
        }
    }

    private void refreshHomeStats() {
        updateHeaderMeta();
        KabariXDataStore.UserModel u = KabariXDataStore.currentUser;
        if (u == null) {
            txtWelcomeUser.setText("Guest Recycler");
            animateNumber(txtTotalEarned, 0, "Rs. ", "");
            animateNumber(txtEcoPoints, 0, "", " Eco-Points");
            txtTotalRecycled.setText("0.0 kg");
            txtCompletedCount.setText("0 Orders");
            txtTierBadge.setText("🌿 Guest");
            txtTierPercent.setText("0 / 50 kg");
            progressEcoTier.setProgress(0);
        } else {
            txtWelcomeUser.setText(u.name);
            int totalEarned = 0, completed = 0;
            double totalKg = 0;
            for (KabariXDataStore.PickupRequestModel req : KabariXDataStore.pickupRequests) {
                if (req.customerName.equalsIgnoreCase(u.name) && req.status.equalsIgnoreCase("Completed")) {
                    totalEarned += req.finalAmount;
                    totalKg += req.actualWeightKg;
                    completed++;
                }
            }
            animateNumber(txtTotalEarned, totalEarned, "Rs. ", "");
            animateNumber(txtEcoPoints, u.ecoPoints, "", " Eco-Points");
            txtTotalRecycled.setText(String.format(Locale.US, "%.1f kg", totalKg));
            txtCompletedCount.setText(completed + (completed == 1 ? " Order" : " Orders"));

            int pct = (int) Math.min(100, Math.round((totalKg / 50.0) * 100));
            txtTierBadge.setText(totalKg >= 50 ? "💎 Platinum Tier" : "🏅 Emerald Tier");
            txtTierPercent.setText(String.format(Locale.US, "%.0f / 50 kg", totalKg));

            ObjectAnimator barAnim = ObjectAnimator.ofInt(progressEcoTier, "progress", 0, pct);
            barAnim.setDuration(750);
            barAnim.setInterpolator(new DecelerateInterpolator());
            barAnim.start();
        }

        populateHomeScrapRates();
        refreshSellSpinner();
        populateVouchers();
    }

    private void populateVouchers() {
        containerVouchers.removeAllViews();
        String[] accents = {"#065F46", "#047857", "#059669", "#10B981"};

        for (int i = 0; i < KabariXDataStore.vouchers.size(); i++) {
            KabariXDataStore.VoucherModel v = KabariXDataStore.vouchers.get(i);
            View card = LayoutInflater.from(this).inflate(R.layout.item_voucher, containerVouchers, false);

            View accent = card.findViewById(R.id.viewVoucherAccent);
            TextView txtBrand = card.findViewById(R.id.txtVoucherBrand);
            TextView txtCost = card.findViewById(R.id.txtVoucherCost);
            TextView txtTitle = card.findViewById(R.id.txtVoucherTitle);
            MaterialButton btnRedeem = card.findViewById(R.id.btnRedeemVoucher);

            int accentColor = Color.parseColor(accents[i % accents.length]);
            accent.setBackgroundColor(accentColor);
            txtBrand.setTextColor(accentColor);
            txtBrand.setText(v.brand);
            txtCost.setText(v.costPoints + " Pts");
            txtTitle.setText(v.discountText);

            if (v.isRedeemed) {
                btnRedeem.setText("📋 Copy: " + v.code);
                btnRedeem.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.kbx_mint_soft)));
                btnRedeem.setTextColor(ContextCompat.getColor(this, R.color.kbx_emerald_dark));
                btnRedeem.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.kbx_emerald_light)));
                btnRedeem.setStrokeWidth(2);
                btnRedeem.setOnClickListener(view -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Voucher Code", v.code));
                    Toast.makeText(this, "Code " + v.code + " copied!", Toast.LENGTH_SHORT).show();
                });
            } else {
                btnRedeem.setText("Redeem • " + v.costPoints + " Pts");
                btnRedeem.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.kbx_emerald)));
                btnRedeem.setTextColor(Color.WHITE);
                btnRedeem.setStrokeWidth(0);

                Runnable redeemAction = () -> {
                    KabariXDataStore.UserModel u = KabariXDataStore.currentUser;
                    if (u == null) return;
                    if (u.ecoPoints >= v.costPoints) {
                        u.ecoPoints -= v.costPoints;
                        v.isRedeemed = true;
                        KabariXDataStore.db(this).updateUser(u);
                        KabariXDataStore.db(this).markVoucherRedeemed(v.id);
                        KabariXDataStore.syncFromDb(this);
                        refreshHomeStats();
                        new AlertDialog.Builder(this)
                                .setTitle("🎉 Voucher Unlocked!")
                                .setMessage("Partner: " + v.brand + "\nReward: " + v.discountText + "\nPromo Code: " + v.code)
                                .setPositiveButton("Awesome!", null)
                                .show();
                    } else {
                        Toast.makeText(this, "Need " + v.costPoints + " Eco-Points!", Toast.LENGTH_SHORT).show();
                    }
                };

                btnRedeem.setOnClickListener(view -> {
                    if (KabariXDataStore.isLoggedIn()) {
                        redeemAction.run();
                    } else {
                        showAuthGateDialog("Sign in to redeem this voucher with Eco-Points.", redeemAction::run);
                    }
                });
            }
            containerVouchers.addView(card);
        }
    }

    private void setupSellCalculator() {
        refreshSellSpinner();

        fillContactDefaults();

        cardPayJazzCash.setOnClickListener(v -> selectPayment("JazzCash"));
        cardPayEasyPaisa.setOnClickListener(v -> selectPayment("EasyPaisa"));
        cardPayCash.setOnClickListener(v -> selectPayment("Cash"));
        selectPayment("JazzCash");

        etScrapWeight.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateLivePayout(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        spinnerScrapType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { updateLivePayout(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAddBundleItem.setOnClickListener(v -> {
            double w = getCurrentInputWeight();
            if (w <= 0) {
                Toast.makeText(this, "Enter weight in kg first!", Toast.LENGTH_SHORT).show();
                return;
            }
            KabariXDataStore.ScrapTypeModel selected = KabariXDataStore.scrapTypes.get(spinnerScrapType.getSelectedItemPosition());
            KabariXDataStore.CartItem target = null;
            for (KabariXDataStore.CartItem ci : cartItems) {
                if (ci.scrapId == selected.scrapId) {
                    ci.weightKg += w;
                    target = ci;
                    break;
                }
            }
            if (target == null) {
                target = new KabariXDataStore.CartItem(selected.scrapId, selected.name, selected.emoji, selected.ratePerKg, w);
                cartItems.add(target);
            }
            KabariXDataStore.db(this).upsertCartItem(target);
            etScrapWeight.setText("");
            refreshCartUI();
            Toast.makeText(this, selected.name + " added to cart!", Toast.LENGTH_SHORT).show();
        });

        btnConfirmPickup.setOnClickListener(v -> {
            double currentW = getCurrentInputWeight();
            if (currentW > 0) {
                KabariXDataStore.ScrapTypeModel selected = KabariXDataStore.scrapTypes.get(spinnerScrapType.getSelectedItemPosition());
                KabariXDataStore.CartItem item = new KabariXDataStore.CartItem(selected.scrapId, selected.name, selected.emoji, selected.ratePerKg, currentW);
                cartItems.add(item);
                KabariXDataStore.db(this).upsertCartItem(item);
                etScrapWeight.setText("");
            }

            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Add at least one scrap item & weight!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (KabariXDataStore.isMaintenanceMode(this)) {
                Toast.makeText(this, "Pickup bookings are temporarily paused for maintenance.", Toast.LENGTH_LONG).show();
                return;
            }

            double cartTotalKg = 0;
            for (KabariXDataStore.CartItem ci : cartItems) cartTotalKg += ci.weightKg;
            int minKg = KabariXDataStore.getMinPickupKg(this);
            if (cartTotalKg < minKg) {
                Toast.makeText(this, "Minimum pickup weight is " + minKg + " kg (current: " + String.format(Locale.US, "%.1f", cartTotalKg) + " kg)", Toast.LENGTH_LONG).show();
                return;
            }

            String phone = etPickupPhone.getText().toString().trim();
            String address = etPickupAddress.getText().toString().trim();
            if (phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Enter contact phone and pickup address!", Toast.LENGTH_SHORT).show();
                return;
            }

            Runnable finalizePickup = () -> {
                StringBuilder summary = new StringBuilder();
                double totalWeight = 0;
                int totalRs = 0;
                for (int i = 0; i < cartItems.size(); i++) {
                    KabariXDataStore.CartItem ci = cartItems.get(i);
                    if (i > 0) summary.append(" + ");
                    summary.append(ci.scrapName).append(" (").append(ci.weightKg).append(" kg)");
                    totalWeight += ci.weightKg;
                    totalRs += ci.getSubtotal();
                }

                int newReqId = KabariXDataStore.db(this).nextPickupId();
                String nowStr = new SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.US).format(new Date());
                KabariXDataStore.PickupRequestModel req = new KabariXDataStore.PickupRequestModel(
                        KabariXDataStore.currentUser.userId,
                        KabariXDataStore.currentUser.name,
                        phone,
                        address,
                        summary.toString(),
                        totalWeight,
                        totalRs,
                        "Pending",
                        "",
                        "",
                        "",
                        selectedPayment,
                        nowStr
                );
                KabariXDataStore.db(this).insertPickup(req);

                int ptsPerKg = KabariXDataStore.getEcoPointsPerKg(this);
                int earnedPts = (int) Math.round(totalWeight * ptsPerKg);
                KabariXDataStore.currentUser.ecoPoints += earnedPts;
                KabariXDataStore.db(this).updateUser(KabariXDataStore.currentUser);

                KabariXDataStore.db(this).clearCart();
                cartItems.clear();
                KabariXDataStore.syncFromDb(this);
                refreshCartUI();

                Toast.makeText(this, "Pickup #" + newReqId + " sent directly to riders! +" + earnedPts + " Pts", Toast.LENGTH_LONG).show();
                customerBottomNav.setSelectedItemId(R.id.nav_cust_pickups);
            };

            if (!KabariXDataStore.isLoggedIn()) {
                showAuthGateDialog("Sign in to confirm your pickup and save it in SQLite.", finalizePickup::run);
            } else {
                finalizePickup.run();
            }
        });

        refreshCartUI();
    }

    private void selectPayment(String method) {
        selectedPayment = method;
        int activeStroke = ContextCompat.getColor(this, R.color.kbx_emerald);
        int idleStroke = ContextCompat.getColor(this, R.color.kbx_stroke);
        int activeBg = ContextCompat.getColor(this, R.color.kbx_mint_tint);
        int idleBg = ContextCompat.getColor(this, R.color.kbx_card);

        updatePayCard(cardPayJazzCash, txtPayJazzTick, "📱 ✓", "📱", method.equals("JazzCash"), activeStroke, idleStroke, activeBg, idleBg);
        updatePayCard(cardPayEasyPaisa, txtPayEasyTick, "💳 ✓", "💳", method.equals("EasyPaisa"), activeStroke, idleStroke, activeBg, idleBg);
        updatePayCard(cardPayCash, txtPayCashTick, "💵 ✓", "💵", method.equals("Cash"), activeStroke, idleStroke, activeBg, idleBg);
    }

    private void updatePayCard(MaterialCardView card, TextView icon, String onText, String offText,
                               boolean active, int aStroke, int iStroke, int aBg, int iBg) {
        card.setStrokeColor(active ? aStroke : iStroke);
        card.setStrokeWidth(active ? 4 : 2);
        card.setCardBackgroundColor(active ? aBg : iBg);
        icon.setText(active ? onText : offText);
    }

    private void refreshCartUI() {
        containerCartItems.removeAllViews();
        txtCartHeader.setText("2. Selected Items (" + cartItems.size() + ")");
        txtEmptyCart.setVisibility(cartItems.isEmpty() ? View.VISIBLE : View.GONE);

        for (int i = 0; i < cartItems.size(); i++) {
            KabariXDataStore.CartItem ci = cartItems.get(i);
            View row = LayoutInflater.from(this).inflate(R.layout.item_cart_scrap, containerCartItems, false);

            TextView txtEmoji = row.findViewById(R.id.txtCartEmoji);
            TextView txtName = row.findViewById(R.id.txtCartName);
            TextView txtDetails = row.findViewById(R.id.txtCartDetails);
            MaterialButton btnEdit = row.findViewById(R.id.btnEditCartItem);
            MaterialButton btnRemove = row.findViewById(R.id.btnRemoveCartItem);

            txtEmoji.setText(ci.emoji);
            txtName.setText(ci.scrapName);
            txtDetails.setText(ci.weightKg + " kg × Rs. " + ci.ratePerKg + " = Rs. " + fmt.format(ci.getSubtotal()));

            btnEdit.setOnClickListener(v -> showEditCartWeightDialog(ci));
            btnRemove.setOnClickListener(v -> {
                KabariXDataStore.db(this).removeCartItem(ci.scrapId);
                cartItems = KabariXDataStore.db(this).getCartItems();
                refreshCartUI();
            });

            containerCartItems.addView(row);
        }
        updateLivePayout();
    }

    private void showEditCartWeightDialog(KabariXDataStore.CartItem ci) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.valueOf(ci.weightKg));

        new AlertDialog.Builder(this)
                .setTitle("Edit Weight: " + ci.scrapName)
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {
                    String val = input.getText().toString().trim();
                    if (!val.isEmpty()) {
                        double newW = Double.parseDouble(val);
                        if (newW > 0) {
                            ci.weightKg = newW;
                            KabariXDataStore.db(this).upsertCartItem(ci);
                            refreshCartUI();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double getCurrentInputWeight() {
        String str = etScrapWeight.getText().toString().trim();
        if (str.isEmpty()) return 0;
        try { return Double.parseDouble(str); } catch (NumberFormatException e) { return 0; }
    }

    private void updateLivePayout() {
        int cartTotalRs = 0;
        double cartTotalKg = 0;
        for (KabariXDataStore.CartItem ci : cartItems) {
            cartTotalRs += ci.getSubtotal();
            cartTotalKg += ci.weightKg;
        }
        double currentW = getCurrentInputWeight();
        KabariXDataStore.ScrapTypeModel selected = KabariXDataStore.scrapTypes.get(spinnerScrapType.getSelectedItemPosition());
        int currentRs = (int) Math.round(currentW * selected.ratePerKg);
        int currentPts = (int) Math.round(currentW * 10);

        txtQuickItemPreview.setText("Item Value: Rs. " + fmt.format(currentRs) + "  •  +" + currentPts + " Eco-Points");
        int grandRs = cartTotalRs + currentRs;
        int grandPts = (int) Math.round((cartTotalKg + currentW) * 10);
        txtEstimatedPayout.setText("Rs. " + fmt.format(grandRs));
        txtEstimatedPoints.setText("🎁 Earn +" + grandPts + " Eco-Points upon pickup");
    }

    private void setupPickups() {
        rvCustomerPickups.setLayoutManager(new LinearLayoutManager(this));
        pickupAdapter = new CustomerPickupAdapter(this, myPickups, this::refreshPickupsList);
        rvCustomerPickups.setAdapter(pickupAdapter);
    }

    private void refreshPickupsList() {
        KabariXDataStore.syncFromDb(this);
        myPickups.clear();
        if (KabariXDataStore.currentUser != null) {
            String userName = KabariXDataStore.currentUser.name;
            int active = 0;
            for (KabariXDataStore.PickupRequestModel req : KabariXDataStore.pickupRequests) {
                if (req.customerName.equalsIgnoreCase(userName)) {
                    myPickups.add(req);
                    if ("Pending".equalsIgnoreCase(req.status) || "Accepted".equalsIgnoreCase(req.status)) {
                        active++;
                    }
                }
            }
            txtPickupsSummaryChip.setText(myPickups.size() + " Total • " + active + " Active");
        }
        pickupAdapter.notifyDataSetChanged();
        txtNoPickups.setVisibility(myPickups.isEmpty() ? View.VISIBLE : View.GONE);
        rvCustomerPickups.setVisibility(myPickups.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void setupProfile() {
        loadProfileFields();

        btnSaveProfile.setOnClickListener(v -> {
            if (!KabariXDataStore.isLoggedIn()) return;
            String newName = etProfileName.getText().toString().trim();
            String newPhone = etProfilePhone.getText().toString().trim();
            String newEmail = etProfileEmail.getText().toString().trim();
            String newAddr = etProfileAddress.getText().toString().trim();

            if (newName.isEmpty() || newPhone.isEmpty()) {
                Toast.makeText(this, "Name and Phone cannot be empty!", Toast.LENGTH_SHORT).show();
                return;
            }

            KabariXDataStore.currentUser.name = newName;
            KabariXDataStore.currentUser.phone = newPhone;
            KabariXDataStore.currentUser.email = newEmail;
            KabariXDataStore.currentUser.address = newAddr;

            KabariXDataStore.db(this).updateUser(KabariXDataStore.currentUser);
            KabariXDataStore.syncFromDb(this);
            loadProfileFields();
            updateHeaderMeta();
            Toast.makeText(this, "Profile saved to SQLite!", Toast.LENGTH_SHORT).show();
        });

        switchCustomerDark.setOnCheckedChangeListener((buttonView, isChecked) -> AppCompatDelegate.setDefaultNightMode(
                isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO));

        btnLogoutCustomer.setOnClickListener(v -> {
            KabariXDataStore.currentUser = null;
            KabariXDataStore.db(this).setLoggedInUserId(-1);
            refreshHomeStats();
            showAuthGateDialog("Switch to Rider, Admin, or another Customer account.", () -> {
                loadProfileFields();
                showTabWithAnimation(tabCustomerProfile);
            });
        });
    }

    private void loadProfileFields() {
        if (KabariXDataStore.currentUser == null) return;
        KabariXDataStore.UserModel u = KabariXDataStore.currentUser;
        txtProfileAvatar.setText(getInitials(u.name));
        txtProfileHeaderName.setText(u.name);
        txtProfileHeaderEmail.setText(u.email.isEmpty() ? u.phone : u.email);
        txtProfileStatsLine.setText("🏅 Emerald Recycler • " + fmt.format(u.ecoPoints) + " Eco-Points");

        int totalEarned = 0, completed = 0;
        double totalKg = 0;
        for (KabariXDataStore.PickupRequestModel req : KabariXDataStore.pickupRequests) {
            if (req.customerName.equalsIgnoreCase(u.name) && req.status.equalsIgnoreCase("Completed")) {
                totalEarned += req.finalAmount;
                totalKg += req.actualWeightKg;
                completed++;
            }
        }
        txtProfEarnedStat.setText("Rs. " + fmt.format(totalEarned));
        txtProfKgStat.setText(String.format(Locale.US, "%.1f kg", totalKg));
        txtProfPickupsStat.setText(String.valueOf(completed));

        etProfileName.setText(u.name);
        etProfilePhone.setText(u.phone);
        etProfileEmail.setText(u.email);
        etProfileAddress.setText(u.address);
    }
}