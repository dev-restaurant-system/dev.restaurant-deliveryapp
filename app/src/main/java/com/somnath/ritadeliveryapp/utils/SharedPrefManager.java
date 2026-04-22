package com.somnath.ritadeliveryapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SharedPrefManager {
    private static final String TAG = "SharedPrefManager";
    private static final String SHARED_PREF_NAME = "rita_delivery_prefs";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_DELIVERY_PERSON_ID = "delivery_person_id";
    private static final String KEY_PHONE_NUMBER = "user_phone";
    private static final String KEY_PASSWORD = "user_password";

    private static SharedPrefManager instance;
    private final SharedPreferences sharedPreferences;

    public void saveCredentials(String phone, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PHONE_NUMBER, phone);
        editor.putString(KEY_PASSWORD, password);
        editor.apply();
    }
    public String getPhoneNumber() {
        return sharedPreferences.getString(KEY_PHONE_NUMBER, null);
    }

    public String getPassword() {
        return sharedPreferences.getString(KEY_PASSWORD, null);
    }

    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveAuthToken(String token) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_AUTH_TOKEN, token);
        editor.apply();
        Log.d(TAG, "Auth Token saved.");
    }

    public String getAuthToken() {
        return sharedPreferences.getString(KEY_AUTH_TOKEN, null);
    }

    public void saveDeliveryPersonId(Long id) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (id != null) {
            editor.putLong(KEY_DELIVERY_PERSON_ID, id);
            editor.apply();
            Log.d(TAG, "Delivery Person ID saved: " + id);
        }
    }
    public boolean isLoggedIn() {
        return getAuthToken() != null;
    }

    public void clear() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Log.d(TAG, "SharedPreferences cleared.");
    }
}