// PATH: app/src/main/java/com/somnath/ritadeliveryapp/activities/PendingApprovalActivity.java

package com.somnath.ritadeliveryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.somnath.ritadeliveryapp.R;
import com.somnath.ritadeliveryapp.utils.SharedPrefManager;
import com.somnath.ritadeliveryapp.viewmodels.AuthViewModel;

public class PendingApprovalActivity extends AppCompatActivity {
    private static final String TAG = "PendingApprovalActivity";
    private static final int REFRESH_INTERVAL_MS = 30000; // 30 seconds
    private AuthViewModel authViewModel;
    private Button btnLogout, btnRefresh;
    private ProgressBar progressBar;

    private final Handler statusCheckHandler = new Handler(Looper.getMainLooper());
    private final Runnable statusCheckRunnable = this::checkAccountStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_approval);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        initUI();
        setupListeners();
        setupObservers();
    }

    private void initUI() {
        btnLogout = findViewById(R.id.btn_logout);
        btnRefresh = findViewById(R.id.btn_refresh_status);
        progressBar = findViewById(R.id.progress_bar_pending);
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> navigateToLogin());
        btnRefresh.setOnClickListener(v -> {
            Toast.makeText(this, "Checking status...", Toast.LENGTH_SHORT).show();
            checkAccountStatus();
        });
    }

    /**
     * The main logic of this activity. It attempts to log the user in using their stored credentials.
     * A successful login indicates that the admin has approved their account.
     * A failed login indicates their account is still pending or has been blocked.
     */
    private void checkAccountStatus() {
        String phone = SharedPrefManager.getInstance(this).getPhoneNumber();
        String password = SharedPrefManager.getInstance(this).getPassword();

        if (phone != null && password != null) {
            authViewModel.login(phone, password);
        } else {
            // This is a fallback in case credentials were not saved correctly.
            Toast.makeText(this, "Credentials not found. Please log in again.", Toast.LENGTH_LONG).show();
            navigateToLogin();
        }
    }
    private void setupObservers() {
        authViewModel.getLoading().observe(this, isLoading ->
                progressBar.setVisibility(isLoading != null && isLoading ? View.VISIBLE : View.GONE)
        );
        // This is the PRIMARY observer. It handles the result of the login attempt.
        authViewModel.getLoginResponse().observe(this, loginResponse -> {
            if (loginResponse == null || loginResponse.getUser() == null) {
                // If the response is malformed, we can't proceed.
                return;
            }
            String status = loginResponse.getUser().getStatus();

            if ("APPROVED".equalsIgnoreCase(status)) {
                Toast.makeText(this, "Account Approved! Welcome.", Toast.LENGTH_SHORT).show();

                // issue: Save the new token and user ID BEFORE navigating.
                SharedPrefManager.getInstance(this).saveAuthToken(loginResponse.getAuthToken());
                SharedPrefManager.getInstance(this).saveDeliveryPersonId(loginResponse.getUser().getId());
                navigateToDashboard();
            } else if ("BLOCKED".equalsIgnoreCase(status)) {
                Toast.makeText(this, "Your account has been blocked by the admin.", Toast.LENGTH_LONG).show();
                navigateToLogin();
            }
            // If the status is still "PENDING_APPROVAL", the login attempt will fail,
        });
        // This observer handles login failures (e.g., still pending) and network errors.
        authViewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                // We log the error but don't show it to the user. A failed login on this
                // screen just means the status hasn't changed to APPROVED yet.
                Log.d(TAG, "Status check failed (likely still pending): " + error);
            }
        });

        authViewModel.getLogoutComplete().observe(this, isLoggedOut -> {
            if (isLoggedOut != null && isLoggedOut) {
                navigateToLogin();
            }
        });
        authViewModel.getProfileResponse().removeObservers(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Start checking status immediately and then repeat at the defined interval.
        statusCheckHandler.post(statusCheckRunnable);
        statusCheckHandler.postDelayed(statusCheckRunnable, REFRESH_INTERVAL_MS);
    }
    @Override
    protected void onPause() {
        super.onPause();
        // Stop the periodic checks when the app is in the background to save battery.
        statusCheckHandler.removeCallbacks(statusCheckRunnable);
    }
    private void navigateToDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    private void navigateToLogin() {
        // Clear all session data and go back to the login screen.
        authViewModel.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
