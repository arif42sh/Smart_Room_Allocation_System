package com.bravo42.crpilot.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ActivityLoginSuccessBinding;
import com.bravo42.crpilot.ui.dashboard.DashboardActivity;
import com.bravo42.crpilot.utils.SessionManager;

public class LoginSuccessActivity extends AppCompatActivity {

    private ActivityLoginSuccessBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionManager sessionManager = new SessionManager(this);
        String userName = sessionManager.getUserDetail("name", "User");
        binding.tvUserName.setText("Welcome back, " + userName);

        // Success Animation
        Animation zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        binding.checkContainer.startAnimation(zoomIn);

        binding.contentLayout.setAlpha(0f);
        binding.contentLayout.setTranslationY(50f);
        binding.contentLayout.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setStartDelay(300)
                .start();

        // Navigate to Dashboard after a short delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(LoginSuccessActivity.this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2000);
    }
}
