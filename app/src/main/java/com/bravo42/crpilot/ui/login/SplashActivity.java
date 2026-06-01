package com.bravo42.crpilot.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.bravo42.crpilot.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Logo Animation
        binding.logoContainer.setAlpha(0f);
        binding.logoContainer.setScaleX(0.8f);
        binding.logoContainer.setScaleY(0.8f);

        binding.logoContainer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1200)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();

        // 2.5 seconds delay then navigate to Login Page
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // সরাসরি LoginActivity-তে পাঠানো হচ্ছে যাতে আপনি নতুন ডিজাইনটি দেখতে পারেন।
            // অটো-লগইন আপাতত বন্ধ রাখা হয়েছে।
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
            
            // Smooth fade transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 2500);
    }
}
