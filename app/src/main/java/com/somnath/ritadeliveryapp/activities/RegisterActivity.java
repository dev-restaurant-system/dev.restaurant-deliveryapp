package com.somnath.ritadeliveryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView; // Import TextView
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.textfield.TextInputEditText;
import com.somnath.ritadeliveryapp.R;
import com.somnath.ritadeliveryapp.utils.SharedPrefManager;
import com.somnath.ritadeliveryapp.viewmodels.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText etName, etPhoneNumber, etPassword;
    private Button btnRegister;
    private TextView btnGoToLogin;
    private ProgressBar progressBar;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initUI();
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupListeners();
        setupObservers();
    }

    private void initUI() {
        etName = findViewById(R.id.et_name);
        etPhoneNumber = findViewById(R.id.et_phone_number);
        etPassword = findViewById(R.id.et_password);
        btnRegister = findViewById(R.id.btn_register);
        btnGoToLogin = findViewById(R.id.btn_go_to_login);
        progressBar = findViewById(R.id.progress_bar);
    }
    private void setupListeners() {
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhoneNumber.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!phone.startsWith("+")) {
                phone = "+91" + phone;
            }

            // Save credentials for the auto-login feature after approval
            SharedPrefManager.getInstance(this).saveCredentials(phone, password);
            authViewModel.register(name, phone, password);
        });

        // This listener will now work correctly
        btnGoToLogin.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
        );
    }

    private void setupObservers() {
        authViewModel.getLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading != null && isLoading ? View.VISIBLE : View.GONE);
            btnRegister.setEnabled(isLoading == null || !isLoading);
            btnGoToLogin.setEnabled(isLoading == null || !isLoading);
        });

        authViewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getRegisterResponse().observe(this, registerResponse -> {
            if (registerResponse != null && registerResponse.getUser() != null) {
                Toast.makeText(this, "Registration successful! Please wait for admin approval.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(RegisterActivity.this, PendingApprovalActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}
