package com.bravo42.crpilot.ui.profile;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ActivityProfileBinding;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.model.CR;
import com.bravo42.crpilot.repository.AuthRepository;
import com.bravo42.crpilot.ui.login.LoginActivity;
import com.bravo42.crpilot.ui.rooms.RoomsActivity;
import com.bravo42.crpilot.utils.BottomNavHelper;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.utils.SessionManager;
import com.bravo42.crpilot.viewmodel.BookingViewModel;
import com.bravo42.crpilot.viewmodel.CRViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {
    private static final String PREF_BOOKING_REMINDERS = "pref_booking_reminders";
    private static final String PREF_ANNOUNCEMENTS = "pref_announcements";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@smartclassroom.local";

    private ActivityProfileBinding binding;
    private SessionManager sessionManager;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private CRViewModel crViewModel;
    private BookingViewModel bookingViewModel;
    private AuthRepository authRepository;
    private String currentUserId = "";
    private CR currentCr;
    private String pendingName = "";
    private String pendingPhone = "";
    private String pendingEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        crViewModel = new ViewModelProvider(this).get(CRViewModel.class);
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        authRepository = new AuthRepository(this);
        currentUserId = sessionManager.getUserDetail(Constants.KEY_USER_ID, "");

        initImagePicker();
        setupClickListeners();
        setupBottomNav();
        loadSessionFallbackData();
        observeProfile();
        observeBookingStats();
        loadNotificationPreferences();
        refreshProfile();
    }

    private void initImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            saveImageToInternalStorage(imageUri);
                        }
                    }
                }
        );
    }

    private void observeProfile() {
        crViewModel.getCrDetails().observe(this, cr -> {
            if (cr == null) {
                return;
            }
            currentCr = cr;
            bindProfile(cr);
            syncSessionWithProfile(cr);
        });

        crViewModel.getActionState().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                if (message.toLowerCase(Locale.getDefault()).contains("success")) {
                    sessionManager.saveUserDetail("name", pendingName);
                    sessionManager.saveUserDetail("user_name", pendingName);
                    sessionManager.saveUserDetail("phone", pendingPhone);
                    sessionManager.saveUserDetail("email", pendingEmail);
                    binding.tvHeaderName.setText(pendingName);
                    toggleEdit(false);
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        crViewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void observeBookingStats() {
        bookingViewModel.getAllBookings().observe(this, this::updateBookingSummary);
        bookingViewModel.refreshUserBookings();
    }

    private void bindProfile(CR cr) {
        String levelValue = normalizeAcademicValue(cr.getLevel());
        String termValue = normalizeAcademicValue(cr.getTerm());
        String sectionValue = firstNonEmpty(cr.getSection(), sessionManager.getUserDetail("section", "A"));
        String deptValue = firstNonEmpty(cr.getDepartment(), cr.getDepartmentName(), sessionManager.getUserDetail("department", ""));

        binding.tvHeaderName.setText(firstNonEmpty(cr.getName(), sessionManager.getUserDetail("name", "CR User")));
        binding.tvHeaderDeptLevel.setText(String.format(Locale.getDefault(), "%s • Level %s Term %s (%s)", deptValue, levelValue, termValue, sectionValue));

        binding.etName.setText(cr.getName());
        binding.tvStudentId.setText(firstNonEmpty(cr.getStudentId(), sessionManager.getUserDetail("student_id", "N/A")));
        binding.tvDepartment.setText(deptValue);
        binding.tvLevel.setText(levelValue);
        binding.tvTerm.setText(termValue);
        binding.tvSection.setText(sectionValue);
        binding.etPhone.setText(firstNonEmpty(cr.getPhone(), ""));
        binding.etEmail.setText(firstNonEmpty(cr.getEmail(), ""));
        updateProfileStatus(cr);
        loadProfileImage(cr);
    }

    private void syncSessionWithProfile(CR cr) {
        sessionManager.saveUserDetail("name", firstNonEmpty(cr.getName(), ""));
        sessionManager.saveUserDetail("user_name", firstNonEmpty(cr.getName(), ""));
        sessionManager.saveUserDetail("student_id", firstNonEmpty(cr.getStudentId(), ""));
        sessionManager.saveUserDetail("department", firstNonEmpty(cr.getDepartment(), cr.getDepartmentName(), ""));
        sessionManager.saveUserDetail("level", normalizeAcademicValue(cr.getLevel()));
        sessionManager.saveUserDetail("term", normalizeAcademicValue(cr.getTerm()));
        sessionManager.saveUserDetail("section", firstNonEmpty(cr.getSection(), "A"));
        sessionManager.saveUserDetail("phone", firstNonEmpty(cr.getPhone(), ""));
        sessionManager.saveUserDetail("email", firstNonEmpty(cr.getEmail(), ""));
    }

    private void loadSessionFallbackData() {
        binding.tvHeaderName.setText(sessionManager.getUserDetail("name", "CR User"));
        binding.tvHeaderDeptLevel.setText(String.format(
                Locale.getDefault(),
                "%s • Level %s Term %s (%s)",
                sessionManager.getUserDetail("department", "CSE"),
                sessionManager.getUserDetail("level", "-"),
                sessionManager.getUserDetail("term", "-"),
                sessionManager.getUserDetail("section", "A")
        ));
        binding.etName.setText(sessionManager.getUserDetail("name", ""));
        binding.tvStudentId.setText(sessionManager.getUserDetail("student_id", "N/A"));
        binding.tvDepartment.setText(sessionManager.getUserDetail("department", ""));
        binding.tvLevel.setText(sessionManager.getUserDetail("level", ""));
        binding.tvTerm.setText(sessionManager.getUserDetail("term", ""));
        binding.tvSection.setText(sessionManager.getUserDetail("section", "A"));
        binding.etPhone.setText(sessionManager.getUserDetail("phone", ""));
        binding.etEmail.setText(sessionManager.getUserDetail("email", ""));
        loadProfileImageFromStorage();
        updateProfileStatus(null);
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSync.setOnClickListener(v -> {
            refreshProfile();
            Toast.makeText(this, "Profile refreshed", Toast.LENGTH_SHORT).show();
        });

        binding.btnSettings.setOnClickListener(v -> showSettingsDialog());

        binding.btnEditPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        binding.tvEditProfile.setOnClickListener(v -> toggleEdit(true));
        binding.btnSaveChanges.setOnClickListener(v -> saveProfileData());

        binding.btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        binding.btnFavoriteRooms.setOnClickListener(v ->
                startActivity(new Intent(this, RoomsActivity.class).putExtra("filter_favorites", true))
        );

        binding.switchBookingReminders.setOnCheckedChangeListener((buttonView, isChecked) ->
                sessionManager.saveUserDetail(PREF_BOOKING_REMINDERS, String.valueOf(isChecked))
        );

        binding.switchAnnouncements.setOnCheckedChangeListener((buttonView, isChecked) ->
                sessionManager.saveUserDetail(PREF_ANNOUNCEMENTS, String.valueOf(isChecked))
        );

        binding.btnReportIssue.setOnClickListener(v -> openEmailComposer(
                DEFAULT_ADMIN_EMAIL,
                "CRPilot Support Request",
                "Please describe the issue you faced in the app.\n\nUser ID: " + currentUserId + "\n"
        ));

        binding.btnContactAdmin.setOnClickListener(v -> openEmailComposer(
                DEFAULT_ADMIN_EMAIL,
                "CRPilot Admin Contact",
                "Hello Admin,\n\nI need assistance regarding my CR account.\n"
        ));

        binding.btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void toggleEdit(boolean enabled) {
        binding.etName.setEnabled(enabled);
        binding.etPhone.setEnabled(enabled);
        binding.etEmail.setEnabled(enabled);

        if (enabled) {
            binding.etName.requestFocus();
            binding.btnSaveChanges.setVisibility(View.VISIBLE);
            binding.tvEditProfile.setVisibility(View.GONE);
        } else {
            binding.btnSaveChanges.setVisibility(View.GONE);
            binding.tvEditProfile.setVisibility(View.VISIBLE);
        }
    }

    private void saveProfileData() {
        if (currentUserId == null || currentUserId.isEmpty()) {
            Toast.makeText(this, "User session not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = binding.etName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim().toLowerCase(Locale.getDefault());

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!phone.isEmpty() && phone.length() < 11) {
            Toast.makeText(this, "Enter a valid phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        CR updated = new CR();
        updated.setName(name);
        updated.setEmail(email);
        updated.setPhone(phone);
        updated.setDepartment(binding.tvDepartment.getText().toString().trim());
        updated.setLevel(binding.tvLevel.getText().toString().trim());
        updated.setTerm(binding.tvTerm.getText().toString().trim());
        updated.setSection(binding.tvSection.getText().toString().trim());
        updated.setStudentId(binding.tvStudentId.getText().toString().trim());
        updated.setVerificationStatus(currentCr != null ? currentCr.getVerificationStatus() : "Verified");

        pendingName = name;
        pendingPhone = phone;
        pendingEmail = email;
        crViewModel.updateCrDetails(currentUserId, updated);
    }

    private void updateBookingSummary(List<Booking> bookings) {
        int total = bookings != null ? bookings.size() : 0;
        int active = 0;
        if (bookings != null) {
            for (Booking booking : bookings) {
                String status = booking.getStatus();
                if (status == null || (!status.equalsIgnoreCase("Cancelled")
                        && !status.equalsIgnoreCase("Declined")
                        && !status.equalsIgnoreCase("Completed"))) {
                    active++;
                }
            }
        }
        int past = Math.max(0, total - active);

        binding.tvTotalBookings.setText(String.valueOf(total));
        binding.tvActiveBookings.setText(String.valueOf(active));
        binding.tvPastBookings.setText(String.valueOf(past));
    }

    private void refreshProfile() {
        if (currentUserId != null && !currentUserId.isEmpty()) {
            crViewModel.refreshCrDetails(currentUserId);
        }
        bookingViewModel.refreshUserBookings();
    }

    private void loadNotificationPreferences() {
        binding.switchBookingReminders.setChecked(Boolean.parseBoolean(
                sessionManager.getUserDetail(PREF_BOOKING_REMINDERS, "true")
        ));
        binding.switchAnnouncements.setChecked(Boolean.parseBoolean(
                sessionManager.getUserDetail(PREF_ANNOUNCEMENTS, "true")
        ));
    }

    private void showSettingsDialog() {
        String[] options = {"Refresh profile", "Logout"};
        new AlertDialog.Builder(this)
                .setTitle("Profile Settings")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        refreshProfile();
                    } else if (which == 1) {
                        showLogoutConfirmation();
                    }
                })
                .show();
    }

    private void showChangePasswordDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 2, padding, 0);

        EditText currentInput = buildPasswordField("Current password");
        EditText newInput = buildPasswordField("New password");
        EditText confirmInput = buildPasswordField("Confirm new password");

        container.addView(currentInput);
        container.addView(newInput);
        container.addView(confirmInput);

        new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setMessage("Enter your current password and choose a new one.")
                .setView(container)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Update", (dialog, which) -> {
                    String currentPassword = currentInput.getText().toString().trim();
                    String newPassword = newInput.getText().toString().trim();
                    String confirmPassword = confirmInput.getText().toString().trim();

                    if (currentPassword.isEmpty()) {
                        Toast.makeText(this, "Current password is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPassword.length() < 6) {
                        Toast.makeText(this, "New password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPassword.equals(confirmPassword)) {
                        Toast.makeText(this, "New password and confirm password do not match", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    authRepository.changePassword(currentUserId, currentPassword, newPassword)
                            .observe(this, response -> {
                                if (response == null || !response.isSuccess()) {
                                    String message = response != null && response.getMessage() != null
                                            ? response.getMessage()
                                            : "Password change failed";
                                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                                    return;
                                }

                                Toast.makeText(this, "Password updated successfully", Toast.LENGTH_LONG).show();
                            });
                })
                .show();
    }

    private EditText buildPasswordField(String hint) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        return field;
    }


    private void openEmailComposer(String recipient, String subject, String body) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + recipient));
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            File directory = new File(getFilesDir(), "profile_images");
            if (!directory.exists()) {
                directory.mkdirs();
            }

            File file = new File(directory, "profile_pic.png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();

            String path = file.getAbsolutePath();
            sessionManager.saveUserDetail("profile_image_path", path);
            binding.ivProfilePhoto.setImageBitmap(bitmap);
            binding.ivProfilePhoto.setColorFilter(null);

            Toast.makeText(this, "Profile photo updated", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to update photo", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean loadProfileImageFromStorage() {
        String imagePath = sessionManager.getUserDetail("profile_image_path", null);
        if (imagePath != null) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                binding.ivProfilePhoto.setImageBitmap(myBitmap);
                binding.ivProfilePhoto.setColorFilter(null);
                return true;
            }
        }
        return false;
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.clearSession();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupBottomNav() {
        BottomNavHelper.updateBottomNavUI(binding.bottomNav, "PROFILE");
        BottomNavHelper.setupNavigation(binding.bottomNav, this);
    }

    private void updateProfileStatus(CR cr) {
        String accountStatus = cr != null ? firstNonEmpty(cr.getAccountStatus(), "") : "";
        String verificationStatus = cr != null ? firstNonEmpty(cr.getVerificationStatus(), "") : "";

        if ("Suspended".equalsIgnoreCase(accountStatus)) {
            binding.tvProfileStatus.setText("Suspended");
            binding.viewStatusDot.setBackgroundResource(R.drawable.bg_action_orange);
            return;
        }

        if ("Verified".equalsIgnoreCase(verificationStatus)) {
            binding.tvProfileStatus.setText("Verified");
            binding.viewStatusDot.setBackgroundResource(R.drawable.bg_stat_footer_green);
            return;
        }

        binding.tvProfileStatus.setText("Pending Verification");
        binding.viewStatusDot.setBackgroundResource(R.drawable.bg_action_blue);
    }

    private void loadProfileImage(CR cr) {
        if (loadProfileImageFromStorage()) {
            return;
        }

        if (cr == null) {
            return;
        }

        String photoUrl = firstNonEmpty(cr.getPhoto(), "");
        if (photoUrl.isEmpty() || !photoUrl.startsWith("http")) {
            return;
        }

        loadRemoteProfileImage(photoUrl);
    }

    private void loadRemoteProfileImage(String photoUrl) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            InputStream inputStream = null;
            try {
                URL url = new URL(photoUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setDoInput(true);
                connection.connect();

                inputStream = connection.getInputStream();
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) {
                    Bitmap finalBitmap = bitmap;
                    new Handler(Looper.getMainLooper()).post(() -> {
                        binding.ivProfilePhoto.setImageBitmap(finalBitmap);
                        binding.ivProfilePhoto.setColorFilter(null);
                    });
                }
            } catch (Exception ignored) {
                // Keep the placeholder or local image if remote loading fails.
            } finally {
                try {
                    if (inputStream != null) {
                        inputStream.close();
                    }
                } catch (Exception ignored) {
                }

                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    private String normalizeAcademicValue(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.replaceAll("[^0-9]", "");
        return normalized.isEmpty() ? value : normalized;
    }

    private String firstNonEmpty(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProfile();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
