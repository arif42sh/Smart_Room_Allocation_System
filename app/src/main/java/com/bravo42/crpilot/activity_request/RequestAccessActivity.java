package com.bravo42.crpilot.activity_request;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.bravo42.crpilot.databinding.ActivityRequestAccessBinding;
import com.bravo42.crpilot.viewmodel.AuthViewModel;

public class RequestAccessActivity extends AppCompatActivity {
    private ActivityRequestAccessBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRequestAccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupDropdowns();

        binding.btnSubmitRequest.setOnClickListener(v -> {
            if (validateInput()) {
                submitData();
            }
        });

        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void setupDropdowns() {
        String[] depts = {"CSE", "EEE", "CE", "ME", "BBA"};
        String[] levels = {"L1", "L2", "L3", "L4"};
        String[] terms = {"T1", "T2"};

        binding.spinnerDept.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, depts));
        binding.spinnerLevel.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, levels));
        binding.spinnerTerm.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, terms));
    }

    private boolean validateInput() {
        if (binding.etFullName.getText().toString().isEmpty() ||
                binding.etStudentId.getText().toString().isEmpty() ||
                binding.spinnerDept.getText().toString().isEmpty() ||
                binding.etEmail.getText().toString().isEmpty()) {

            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void submitData() {
        Toast.makeText(this, "Request submitted successfully! Admin will verify soon.", Toast.LENGTH_LONG).show();
        finish();
    }
}