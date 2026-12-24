package com.example.kabarix;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        KabariXDataStore.init(this);

        View logoCard = findViewById(R.id.logoCard);
        View titleText = findViewById(R.id.titleText);
        View subtitleText = findViewById(R.id.subtitleText);
        View topBadge = findViewById(R.id.topBadge);
        View bottomBar = findViewById(R.id.bottomStatusBar);

        animateEntrance(topBadge, 0, 260, -24f);
        animateEntrance(logoCard, 110, 520, 36f);
        animateEntrance(titleText, 240, 420, 24f);
        animateEntrance(subtitleText, 330, 380, 18f);
        animateEntrance(bottomBar, 420, 420, 28f);

        if (logoCard != null) {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(logoCard, View.SCALE_X, 0.82f, 1.04f, 1.0f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(logoCard, View.SCALE_Y, 0.82f, 1.04f, 1.0f);
            scaleX.setInterpolator(new OvershootInterpolator(1.2f));
            scaleY.setInterpolator(new OvershootInterpolator(1.2f));
            AnimatorSet set = new AnimatorSet();
            set.setStartDelay(110);
            set.setDuration(560);
            set.playTogether(scaleX, scaleY);
            set.start();
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            KabariXDataStore.UserModel user = KabariXDataStore.currentUser;
            Class<?> target;
            if (user == null) {
                target = resolveAuthActivity();
            } else if ("Admin".equalsIgnoreCase(user.role)) {
                target = AdminDashboardActivity.class;
            } else if ("Rider".equalsIgnoreCase(user.role)) {
                target = RiderDashboardActivity.class;
            } else {
                target = CustomerDashboardActivity.class;
            }
            Intent intent = new Intent(this, target);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 1700);
    }

    private Class<?> resolveAuthActivity() {
        String[] candidates = {
                "com.example.kabarix.LoginActivity",
                "com.example.kabarix.AuthActivity",
                "com.example.kabarix.RoleSelectActivity"
        };
        for (String name : candidates) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {
            }
        }
        return CustomerDashboardActivity.class;
    }

    private void animateEntrance(View v, long delay, long duration, float fromY) {
        if (v == null) return;
        v.setAlpha(0f);
        v.setTranslationY(fromY);
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(duration)
                .setInterpolator(new DecelerateInterpolator(2f))
                .start();
    }
}