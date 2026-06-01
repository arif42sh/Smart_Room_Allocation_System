package com.bravo42.crpilot.ui.crdirectory;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ActivityCrListBinding;
import com.bravo42.crpilot.databinding.ItemCrBinding;
import com.bravo42.crpilot.databinding.LayoutFilterDrawerBinding;
import com.bravo42.crpilot.model.CR;
import com.bravo42.crpilot.utils.BottomNavHelper;
import com.bravo42.crpilot.viewmodel.CRViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CRListActivity extends AppCompatActivity {
    private static final long REFRESH_INTERVAL_MS = 45_000L;
    private static long lastCrRefreshAt = 0L;

    private ActivityCrListBinding binding;
    private LayoutFilterDrawerBinding filterBinding;
    private List<CR> fullList = new ArrayList<>();
    private List<CR> filteredList = new ArrayList<>();
    private CRAdapter adapter;
    private CRViewModel viewModel;
    private String selectedDept = "All";
    private String selectedLevel = "All";
    private String selectedTerm = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        binding = ActivityCrListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(CRViewModel.class);
        
        // Initialize filter drawer binding from navigation view header
        View headerView = binding.navFilter.getHeaderView(0);
        filterBinding = LayoutFilterDrawerBinding.bind(headerView);

        setupRecyclerView();
        setupSearchAndQuickFilters();
        setupFilterDrawer();
        setupBottomNavigation();
        observeCrs();
        refreshCrsIfNeeded(true);
        
        binding.swipeRefresh.setOnRefreshListener(() -> {
            refreshCrsIfNeeded(true);
            binding.swipeRefresh.setRefreshing(false);
        });

        binding.btnResetAll.setOnClickListener(v -> resetFilters());
    }

    private void setupRecyclerView() {
        adapter = new CRAdapter();
        binding.rvCr.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCr.setHasFixedSize(true);
        binding.rvCr.setItemViewCacheSize(12);
        binding.rvCr.setAdapter(adapter);
    }

    private void setupFilterDrawer() {
        binding.btnFilterCr.setOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.END));

        // Setup Spinners
        setupSpinner(filterBinding.spinnerDept, new String[]{"All", "CSE", "EEE", "BBA", "Civil", "Mechanical", "English"});
        setupSpinner(filterBinding.spinnerLevel, new String[]{"All", "1", "2", "3", "4"});
        setupSpinner(filterBinding.spinnerTerm, new String[]{"All", "1", "2"});

        filterBinding.btnApplyFilter.setOnClickListener(v -> {
            selectedDept = filterBinding.spinnerDept.getSelectedItem().toString();
            selectedLevel = filterBinding.spinnerLevel.getSelectedItem().toString();
            selectedTerm = filterBinding.spinnerTerm.getSelectedItem().toString();
            
            updateQuickFilterUI();
            applyFilters();
            binding.drawerLayout.closeDrawer(GravityCompat.END);
        });

        filterBinding.btnResetFilter.setOnClickListener(v -> {
            resetFilters();
            binding.drawerLayout.closeDrawer(GravityCompat.END);
        });
    }

    private void setupSpinner(Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void setupSearchAndQuickFilters() {
        binding.etSearchCr.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.chipAll.setOnClickListener(v -> updateQuickDeptFilter("All"));
        binding.chipCse.setOnClickListener(v -> updateQuickDeptFilter("CSE"));
        binding.chipEee.setOnClickListener(v -> updateQuickDeptFilter("EEE"));
        binding.chipBba.setOnClickListener(v -> updateQuickDeptFilter("BBA"));
    }

    private void updateQuickDeptFilter(String dept) {
        selectedDept = dept;
        updateQuickFilterUI();
        applyFilters();
    }

    private void updateQuickFilterUI() {
        resetChipUI(binding.chipAll);
        resetChipUI(binding.chipCse);
        resetChipUI(binding.chipEee);
        resetChipUI(binding.chipBba);

        TextView activeChip = null;
        if (selectedDept.equalsIgnoreCase("All")) activeChip = binding.chipAll;
        else if (selectedDept.equalsIgnoreCase("CSE")) activeChip = binding.chipCse;
        else if (selectedDept.equalsIgnoreCase("EEE")) activeChip = binding.chipEee;
        else if (selectedDept.equalsIgnoreCase("BBA")) activeChip = binding.chipBba;

        if (activeChip != null) {
            activeChip.setBackgroundResource(R.drawable.bg_filter_green);
            activeChip.setTextColor(ContextCompat.getColor(this, R.color.white));
        }
        
        // Show/Hide Clear All button based on filters
        boolean isFilterActive = !selectedDept.equalsIgnoreCase("All") || 
                               !selectedLevel.equalsIgnoreCase("All") || 
                               !selectedTerm.equalsIgnoreCase("All") || 
                               !binding.etSearchCr.getText().toString().isEmpty();
        binding.btnResetAll.setVisibility(isFilterActive ? View.VISIBLE : View.GONE);
    }

    private void resetChipUI(TextView chip) {
        chip.setBackgroundResource(R.drawable.glass_card_bg);
        chip.setTextColor(ContextCompat.getColor(this, R.color.white));
    }

    private void resetFilters() {
        selectedDept = "All";
        selectedLevel = "All";
        selectedTerm = "All";
        binding.etSearchCr.setText("");
        filterBinding.spinnerDept.setSelection(0);
        filterBinding.spinnerLevel.setSelection(0);
        filterBinding.spinnerTerm.setSelection(0);
        updateQuickFilterUI();
        applyFilters();
    }

    private void applyFilters() {
        String query = binding.etSearchCr.getText().toString();
        filteredList.clear();
        filteredList.addAll(viewModel.filterCrs(fullList, query, selectedDept, selectedLevel, selectedTerm));
        adapter.setCrs(filteredList);

    }

    private void observeCrs() {
        viewModel.getCrs().observe(this, crs -> {
            fullList.clear();
            if (crs != null) {
                fullList.addAll(crs);
            }
            applyFilters();
        });

        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBottomNavigation() {
        BottomNavHelper.updateBottomNavUI(binding.bottomNavInclude, "CRS");
        BottomNavHelper.setupNavigation(binding.bottomNavInclude, this);
    }

    private void refreshCrsIfNeeded(boolean force) {
        long now = System.currentTimeMillis();
        if (force || now - lastCrRefreshAt > REFRESH_INTERVAL_MS || fullList.isEmpty()) {
            viewModel.refreshCrs();
            lastCrRefreshAt = now;
        }
    }

    private class CRAdapter extends ListAdapter<CR, CRAdapter.ViewHolder> {
        public CRAdapter() {
            super(new DiffUtil.ItemCallback<CR>() {
                @Override
                public boolean areItemsTheSame(@NonNull CR oldItem, @NonNull CR newItem) {
                    return Objects.equals(oldItem.getId(), newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CR oldItem, @NonNull CR newItem) {
                    return Objects.equals(oldItem.getName(), newItem.getName())
                            && Objects.equals(oldItem.getDepartment(), newItem.getDepartment())
                            && Objects.equals(oldItem.getLevel(), newItem.getLevel())
                            && Objects.equals(oldItem.getTerm(), newItem.getTerm())
                            && Objects.equals(oldItem.getSection(), newItem.getSection())
                            && Objects.equals(oldItem.getPhone(), newItem.getPhone())
                            && Objects.equals(oldItem.getEmail(), newItem.getEmail())
                            && oldItem.isVerified() == newItem.isVerified();
                }
            });
            setHasStableIds(true);
        }

        public void setCrs(List<CR> crList) {
            submitList(crList == null ? new ArrayList<>() : new ArrayList<>(crList));
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(ItemCrBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CR cr = getItem(position);
            holder.binding.tvCrName.setText(cr.getName());
            holder.binding.tvCrDept.setText(cr.getDepartment());
            
            String info = "Level " + cr.getLevel() + " Term " + cr.getTerm();
            if (cr.getSection() != null && !cr.getSection().isEmpty()) {
                info += " (" + cr.getSection() + ")";
            }
            holder.binding.tvCrLevelTerm.setText(info);
            holder.binding.tvCrPhone.setText("+88 " + cr.getPhone());

            holder.binding.btnViewProfileSmall.setOnClickListener(v -> openProfile(cr));
            holder.itemView.setOnClickListener(v -> openProfile(cr));
        }

        private void openProfile(CR cr) {
            Intent intent = new Intent(CRListActivity.this, CRProfileActivity.class);
            intent.putExtra("cr_id", cr.getId());
            intent.putExtra("cr_name", cr.getName());
            intent.putExtra("cr_dept", cr.getDepartment());
            intent.putExtra("cr_level", cr.getLevel());
            intent.putExtra("cr_term", cr.getTerm());
            intent.putExtra("cr_section", cr.getSection());
            intent.putExtra("cr_phone", cr.getPhone());
            intent.putExtra("cr_email", cr.getEmail());
            intent.putExtra("cr_verified", cr.isVerified());
            startActivity(intent);
        }

        @Override
        public int getItemCount() {
            return getCurrentList().size();
        }

        @Override
        public long getItemId(int position) {
            CR cr = getItem(position);
            return cr.getId() == null ? position : cr.getId().hashCode();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            ItemCrBinding binding;
            public ViewHolder(ItemCrBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.END)) {
            binding.drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCrsIfNeeded(false);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
