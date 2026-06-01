package com.bravo42.crpilot.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.databinding.ActivityLoginBinding;
import com.bravo42.crpilot.model.User;
import com.bravo42.crpilot.repository.AuthRepository;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthRepository authRepository;
    private SessionManager sessionManager;
    private int logoClickCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);
        sessionManager = new SessionManager(this);

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etIdentifier.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            performLogin(email, password);
        });

        // Hidden feature to change API URL
        binding.ivLoginLogo.setOnClickListener(v -> {
            logoClickCount++;
            if (logoClickCount >= 5) {
                showChangeUrlDialog();
                logoClickCount = 0;
            }
        });
    }

    private void showChangeUrlDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Server URL");

        final EditText input = new EditText(this);
        String currentUrl = ApiClient.getBaseUrl(this);
        input.setText(currentUrl);
        input.setSelection(currentUrl.length());

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT);
        int margin = (int) (16 * getResources().getDisplayMetrics().density);
        lp.setMargins(margin, 0, margin, 0);
        input.setLayoutParams(lp);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.addView(input);
        builder.setView(container);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newUrl = input.getText().toString().trim();
            if (!newUrl.isEmpty()) {
                if (!newUrl.startsWith("http://") && !newUrl.startsWith("https://")) {
                    newUrl = "http://" + newUrl;
                }
                sessionManager.saveString("custom_api_url", newUrl);
                authRepository = new AuthRepository(this);
                Toast.makeText(this, "Server URL updated to: " + newUrl, Toast.LENGTH_LONG).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void performLogin(String email, String password) {
        binding.loginProgress.setVisibility(View.VISIBLE);
        binding.btnLogin.setEnabled(false);

        authRepository.login(email, password).observe(this, response -> {
            binding.loginProgress.setVisibility(View.GONE);
            binding.btnLogin.setEnabled(true);

            if (response != null && response.isSuccess() && response.getData() != null) {
                saveAndGoToSuccess(response.getData());
            } else {
                String errorMsg = (response != null && response.getMessage() != null)
                        ? response.getMessage()
                        : "Login failed. Please check your connection or server.";
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveAndGoToSuccess(User user) {
        sessionManager.setLogin(true);
        sessionManager.saveUserDetail(Constants.KEY_USER_ID, user.getId());
        sessionManager.saveUserDetail("name", user.getName());
        sessionManager.saveUserDetail("email", user.getEmail());
        sessionManager.saveUserDetail("role", user.getRole());
        sessionManager.saveUserDetail("department", user.getDepartment());
        sessionManager.saveUserDetail("level", user.getLevel());
        sessionManager.saveUserDetail("term", user.getTerm());
        sessionManager.saveUserDetail("section", user.getSection());

        // লগইন এর পর সরাসরি ড্যাশবোর্ড না গিয়ে সাকসেস অ্যানিমেশন স্ক্রিনে পাঠানো হচ্ছে
        startActivity(new Intent(this, LoginSuccessActivity.class));
        finish();
    }
}
