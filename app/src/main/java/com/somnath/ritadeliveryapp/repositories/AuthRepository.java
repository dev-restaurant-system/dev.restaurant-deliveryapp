// PATH: app/src/main/java/com/somnath/ritadeliveryapp/repositories/AuthRepository.java

package com.somnath.ritadeliveryapp.repositories;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import com.somnath.ritadeliveryapp.api.ApiService;
import com.somnath.ritadeliveryapp.api.RetrofitClient;
import com.somnath.ritadeliveryapp.models.auth.LoginRequest;
import com.somnath.ritadeliveryapp.models.auth.LoginResponse;
import com.somnath.ritadeliveryapp.models.auth.RegisterRequest;
import com.somnath.ritadeliveryapp.models.delivery.AvailabilityUpdateRequest;
import com.somnath.ritadeliveryapp.models.delivery.DeliveryPerson;
import com.somnath.ritadeliveryapp.utils.SharedPrefManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for handling all authentication-related data operations.
 * It abstracts the data source (network API) from the rest of the app,
 * providing a clean API for the ViewModels to use.
 */
public class AuthRepository {
    private static final String TAG = "AuthRepository";
    private final ApiService apiService;
    private final SharedPrefManager sharedPrefManager;

    public AuthRepository(Application application) {
        apiService = RetrofitClient.getClient(application).create(ApiService.class);
        sharedPrefManager = SharedPrefManager.getInstance(application);
    }

    /**
     * Attempts to log in a delivery person using their phone and password.
     * The response is posted to LiveData for the ViewModel to observe.
     *
     * @param phone           The user's phone number.
     * @param password        The user's password.
     * @param responseLiveData LiveData to post the successful LoginResponse to.
     * @param errorLiveData   LiveData to post error messages to.
     * @param loadingLiveData LiveData to indicate the network operation status.
     */
    public void login(String phone, String password, MutableLiveData<LoginResponse> responseLiveData, MutableLiveData<String> errorLiveData, MutableLiveData<Boolean> loadingLiveData) {
        loadingLiveData.postValue(true);
        apiService.login(new LoginRequest(phone, password)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    responseLiveData.postValue(response.body());
                } else {
                    errorLiveData.postValue("Login failed. Please check credentials or wait for approval.");
                }
                loadingLiveData.postValue(false);
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Login API call failed", t);
                errorLiveData.postValue("Network error. Please check your connection.");
                loadingLiveData.postValue(false);
            }
        });
    }

    /**
     * Registers a new delivery person.
     */
    public void register(String name, String phone, String password, MutableLiveData<LoginResponse> responseLiveData, MutableLiveData<String> errorLiveData, MutableLiveData<Boolean> loadingLiveData) {
        loadingLiveData.postValue(true);
        apiService.register(new RegisterRequest(name, phone, password)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    responseLiveData.postValue(response.body());
                } else {
                    errorLiveData.postValue("Registration failed. Phone number may already be in use.");
                }
                loadingLiveData.postValue(false);
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Register API call failed", t);
                errorLiveData.postValue("Network error. Please check your connection.");
                loadingLiveData.postValue(false);
            }
        });
    }

    /**
     * Fetches the profile of the currently authenticated delivery person.
     */
    public void fetchProfile(MutableLiveData<DeliveryPerson> profileLiveData, MutableLiveData<String> errorLiveData, MutableLiveData<Boolean> loadingLiveData) {
        loadingLiveData.postValue(true);
        apiService.getProfile().enqueue(new Callback<DeliveryPerson>() {
            @Override
            public void onResponse(@NonNull Call<DeliveryPerson> call, @NonNull Response<DeliveryPerson> response) {
                if (response.isSuccessful() && response.body() != null) {
                    profileLiveData.postValue(response.body());
                } else {
                    errorLiveData.postValue("Failed to fetch profile.");
                }
                loadingLiveData.postValue(false);
            }

            @Override
            public void onFailure(@NonNull Call<DeliveryPerson> call, @NonNull Throwable t) {
                Log.e(TAG, "Profile fetch failed", t);
                errorLiveData.postValue("Network error while fetching profile.");
                loadingLiveData.postValue(false);
            }
        });
    }

    /**
     * Updates the delivery person's availability status on the server.
     */
    public void updateAvailability(boolean isAvailable, MutableLiveData<DeliveryPerson> profileLiveData, MutableLiveData<String> errorLiveData, MutableLiveData<Boolean> loadingLiveData) {
        loadingLiveData.postValue(true);
        apiService.updateAvailability(new AvailabilityUpdateRequest(isAvailable)).enqueue(new Callback<DeliveryPerson>() {
            @Override
            public void onResponse(@NonNull Call<DeliveryPerson> call, @NonNull Response<DeliveryPerson> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // On success, update the profile LiveData. The UI will react to this change.
                    profileLiveData.postValue(response.body());
                } else {
                    errorLiveData.postValue("Failed to update availability. Please try again.");
                }
                loadingLiveData.postValue(false);
            }

            @Override
            public void onFailure(@NonNull Call<DeliveryPerson> call, @NonNull Throwable t) {
                Log.e(TAG, "Update availability API call failed", t);
                errorLiveData.postValue("Network error while updating availability.");
                loadingLiveData.postValue(false);
            }
        });
    }

    /**
     * Clears all saved user data from SharedPreferences to log the user out.
     */
    public void logout() {
        sharedPrefManager.clear();
    }
}
