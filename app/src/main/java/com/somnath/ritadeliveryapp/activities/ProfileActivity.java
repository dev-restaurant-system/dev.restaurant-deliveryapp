package com.somnath.ritadeliveryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.somnath.ritadeliveryapp.R;
import com.somnath.ritadeliveryapp.models.delivery.DeliveryPerson;
import com.somnath.ritadeliveryapp.viewmodels.AuthViewModel;

public class ProfileActivity extends AppCompatActivity {
    private AuthViewModel authViewModel;
    private TextView tvName, tvPhoneNumber, tvStatus;
    private SwitchMaterial switchAvailability;
    private ProgressBar progressBar;
    private Button btnLogout;
    private MaterialToolbar toolbar;

    private boolean isUserAction = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initUI();
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupListeners();
        setupObservers();

        authViewModel.fetchProfile();
    }
    private void initUI() {
        toolbar = findViewById(R.id.toolbar_profile);
        tvName = findViewById(R.id.tv_profile_name);
        tvPhoneNumber = findViewById(R.id.tv_profile_phone);
        tvStatus = findViewById(R.id.tv_profile_status);
        switchAvailability = findViewById(R.id.switch_availability);
        btnLogout = findViewById(R.id.btn_logout);
        progressBar = findViewById(R.id.progress_bar_profile);
    }
    private void setupListeners() {
        toolbar.setNavigationOnClickListener(v -> finish());
        btnLogout.setOnClickListener(v -> authViewModel.logout());
        // This listener now only triggers the ViewModel update
        switchAvailability.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isUserAction) {
                authViewModel.updateAvailability(isChecked);
            }
        });
    }
    private void setupObservers() {
        authViewModel.getLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (isLoading) {
                switchAvailability.setEnabled(false);
                btnLogout.setEnabled(false);
            } else {
                switchAvailability.setEnabled(true);
                btnLogout.setEnabled(true);
            }
        });

        authViewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, "Error: " + error, Toast.LENGTH_LONG).show();
                // If an error occurs, refresh the profile to get the actual server state
                authViewModel.fetchProfile();
            }
        });

        // This observer handles ALL profile updates and ensures the UI is consistent
        authViewModel.getProfileResponse().observe(this, this::updateUI);

        authViewModel.getLogoutComplete().observe(this, isLoggedOut -> {
            if (isLoggedOut != null && isLoggedOut) {
                Intent intent = new Intent(this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
    private void updateUI(DeliveryPerson profile) {
        if (profile == null) return;
        tvName.setText(profile.getName());
        tvPhoneNumber.setText(profile.getPhone());
        tvStatus.setText(profile.getStatus().replace("_", " "));
        // This logic ensures the listener is not triggered when we set the state
        isUserAction = false;
        switchAvailability.setChecked(profile.isAvailable());
        isUserAction = true;
    }
}
