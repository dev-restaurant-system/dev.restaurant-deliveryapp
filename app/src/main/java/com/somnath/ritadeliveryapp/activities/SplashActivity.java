package com.somnath.ritadeliveryapp.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import com.somnath.ritadeliveryapp.utils.SharedPrefManager;

/**
 * The initial launch screen for the application.
 * This activity uses the AndroidX Splash Screen API for a modern and efficient startup experience.
 * It displays a branded screen for a fixed duration before navigating to the appropriate next screen.
 */
@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    /**
     * The duration in milliseconds for the splash screen to be visible.
     * This ensures the branding is seen by the user on every launch.
     * A value of 2000 (2 seconds) is a common choice.
     */
    private static final int SPLASH_VISIBLE_DURATION_MS = 2000;
    private boolean isReadyToNavigate = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // first, Install the splash screen from the custom theme.
        // This MUST be called before super.onCreate() to function correctly.
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        // second , Keep the splash screen on screen.
        // The splash screen will remain visible as long as the condition (the lambda) returns true.
        splashScreen.setKeepOnScreenCondition(() -> !isReadyToNavigate);
        // third, Prepare for navigation after a set delay.
        // This ensures the splash screen is visible for a minimum amount of time.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // After the delay, mark that we are ready to navigate away.
            this.isReadyToNavigate = true;
            // Proceed to the next screen.
            navigateToNextScreen();
        }, SPLASH_VISIBLE_DURATION_MS);
    }
    /**
     * Checks the user's login state and starts the appropriate activity.
     */
    private void navigateToNextScreen() {
        // Determine the destination based on whether the user is logged in.
        final Intent nextActivityIntent;
        if (SharedPrefManager.getInstance(this).isLoggedIn()) {
            nextActivityIntent = new Intent(this, DashboardActivity.class);
        } else {
            nextActivityIntent = new Intent(this, LoginActivity.class);
        }
        // Start the next activity.
        startActivity(nextActivityIntent);
        // Finish the SplashActivity so the user cannot navigate back to it by pressing the back button.
        finish();
    }
}
