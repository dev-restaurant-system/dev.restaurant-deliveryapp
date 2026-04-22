package com.somnath.ritadeliveryapp.api;

import androidx.annotation.NonNull;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import com.somnath.ritadeliveryapp.utils.SharedPrefManager;
import android.content.Context;

public class NetworkInterceptor implements Interceptor {
    private final Context context;

    public NetworkInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        String authToken = SharedPrefManager.getInstance(context).getAuthToken();
        Request.Builder requestBuilder = chain.request().newBuilder();

        if (authToken != null && !authToken.isEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer " + authToken);
        }

        return chain.proceed(requestBuilder.build());
    }
}