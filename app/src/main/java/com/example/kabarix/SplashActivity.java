package com.example.kabarix;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable launchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View tag = findViewById(R.id.txtSplashTag);
        View ringOuter = findViewById(R.id.viewSplashRingOuter);
        View ringInner = findViewById(R.id.viewSplashRingInner);
        View cardLogo = findViewById(R.id.cardSplashLogo);
        ImageView imgRecycle = findViewById(R.id.imgSplashRecycle);
        TextView title = findViewById(R.id.txtSplashTitle);
        TextView sub = findViewById(R.id.txtSplashSub);
        View footer = findViewById(R.id.splashFooter);
        ProgressBar progress = findViewById(R.id.progressSplash);

        // Initial hidden states for crisp staggered entrance
        tag.setAlpha(0f);
        tag.setTranslationY(-18f);

        cardLogo.setScaleX(0.6f);
        cardLogo.setScaleY(0.6f);
        cardLogo.setAlpha(0f);

        title.setAlpha(0f);
        title.setTranslationY(24f);

        sub.setAlpha(0f);
        sub.setTranslationY(18f);

        footer.setAlpha(0f);

        // 1. Tag fades in smoothly
        tag.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // 2. Center logo springs in
        cardLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(580)
                .setStartDelay(80)
                .setInterpolator(new OvershootInterpolator(1.4f))
                .start();

        // 3. Smooth recycling icon spin (one elegant full rotation)
        imgRecycle.animate()
                .rotationBy(360f)
                .setDuration(1100)
                .setStartDelay(120)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        // 4. Gentle breathing halo rings
        startPulse(ringOuter, 0.92f, 1.12f, 0.25f, 0.6f, 1300);
        startPulse(ringInner, 0.96f, 1.06f, 0.55f, 0.9f, 1000);

        // 5. Staggered title & subtitle entrance
        title.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(480)
                .setStartDelay(260)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        sub.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(480)
                .setStartDelay(380)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // 6. Clean footer progress bar 0 -> 100%
        footer.animate()
                .alpha(1f)
                .setDuration(400)
                .setStartDelay(350)
                .start();

        ObjectAnimator barAnim = ObjectAnimator.ofInt(progress, "progress", 0, 100);
        barAnim.setDuration(1650);
        barAnim.setStartDelay(200);
        barAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        barAnim.start();

        launchRunnable = () -> {
            startActivity(new Intent(this, CustomerDashboardActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        };
        handler.postDelayed(launchRunnable, 1950);
    }

    private void startPulse(View v, float minScale, float maxScale, float minAlpha, float maxAlpha, long duration) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(v, "scaleX", minScale, maxScale);
        ObjectAnimator sy = ObjectAnimator.ofFloat(v, "scaleY", minScale, maxScale);
        ObjectAnimator a = ObjectAnimator.ofFloat(v, "alpha", minAlpha, maxAlpha);
        for (ObjectAnimator anim : new ObjectAnimator[]{sx, sy, a}) {
            anim.setDuration(duration);
            anim.setRepeatMode(ValueAnimator.REVERSE);
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setInterpolator(new AccelerateDecelerateInterpolator());
        }
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sx, sy, a);
        set.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (launchRunnable != null) {
            handler.removeCallbacks(launchRunnable);
        }
    }
}