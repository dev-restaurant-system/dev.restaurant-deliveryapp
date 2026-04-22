package com.somnath.ritadeliveryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.somnath.ritadeliveryapp.R;
import com.somnath.ritadeliveryapp.utils.SharedPrefManager;
import com.somnath.ritadeliveryapp.viewmodels.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private EditText etPhoneNumber, etPassword;
    private Button btnLogin, btnGoToRegister;
    private ProgressBar progressBar;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initUI();
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupObservers();
        setupListeners();
    }
    private void initUI() {
        etPhoneNumber = findViewById(R.id.et_phone_number);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnGoToRegister = findViewById(R.id.btn_go_to_register);
        progressBar = findViewById(R.id.progress_bar);
    }
    private void setupListeners() {
        btnLogin.setOnClickListener(v -> {
            String phone = etPhoneNumber.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Phone number and password are required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!phone.startsWith("+")) {
                phone = "+91" + phone;
            }
            authViewModel.login(phone, password);
        });

        btnGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }
    private void setupObservers() {
        authViewModel.getLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading != null && isLoading ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(isLoading == null || !isLoading);
            btnGoToRegister.setEnabled(isLoading == null || !isLoading);
        });

        authViewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getLoginResponse().observe(this, loginResponse -> {
            if (loginResponse != null && loginResponse.getUser() != null) {
                // Save the token and user ID immediately and synchronously.
                SharedPrefManager.getInstance(getApplicationContext()).saveAuthToken(loginResponse.getAuthToken());
                SharedPrefManager.getInstance(getApplicationContext()).saveDeliveryPersonId(loginResponse.getUser().getId());
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

                String status = loginResponse.getUser().getStatus();
                if ("PENDING_APPROVAL".equalsIgnoreCase(status)) {
                    navigateToPendingApproval();
                } else if ("APPROVED".equalsIgnoreCase(status)) {
                    //Now that the token is saved, we can safely navigate.
                    navigateToDashboard();
                } else {
                    Toast.makeText(this, "Account status: " + status, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    private void navigateToPendingApproval() {
        Intent intent = new Intent(LoginActivity.this, PendingApprovalActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}