package com.somnath.ritadeliveryapp.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.somnath.ritadeliveryapp.models.auth.LoginResponse;
import com.somnath.ritadeliveryapp.models.delivery.DeliveryPerson;
import com.somnath.ritadeliveryapp.repositories.AuthRepository;

/**
 * ViewModel for handling all authentication-related business logic,
 * such as login, registration, fetching profiles, and logging out.
 * It acts as the bridge between the UI (Activities) and the data layer (Repository).
 */
public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;

    // LiveData objects to hold and observe UI state and data
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<LoginResponse> loginResponse = new MutableLiveData<>();
    private final MutableLiveData<LoginResponse> registerResponse = new MutableLiveData<>();
    private final MutableLiveData<DeliveryPerson> profileResponse = new MutableLiveData<>();
    private final MutableLiveData<Boolean> logoutComplete = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        // Initialize the repository
        authRepository = new AuthRepository(application);
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<LoginResponse> getLoginResponse() { return loginResponse; }
    public LiveData<LoginResponse> getRegisterResponse() { return registerResponse; }
    public LiveData<DeliveryPerson> getProfileResponse() { return profileResponse; }
    public LiveData<Boolean> getLogoutComplete() { return logoutComplete; }

    public void login(String phone, String password) {
        authRepository.login(phone, password, loginResponse, error, loading);
    }
    public void register(String name, String phone, String password) {
        authRepository.register(name, phone, password, registerResponse, error, loading);
    }
    public void fetchProfile() {
        authRepository.fetchProfile(profileResponse, error, loading);
    }

    /**
     * Initiates the process to update the delivery person's availability status.
     * It delegates the API call to the AuthRepository.
     *
     * @param isAvailable The new status (true for available, false for unavailable).
     */
    public void updateAvailability(boolean isAvailable) {
        authRepository.updateAvailability(isAvailable, profileResponse, error, loading);
    }

    public void logout() {
        authRepository.logout();
        // Notify the UI that logout is complete so it can navigate away.
        logoutComplete.setValue(true);
    }
}
