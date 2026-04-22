package com.somnath.ritadeliveryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.somnath.ritadeliveryapp.R;
import com.somnath.ritadeliveryapp.adapters.OrderAdapter;
import com.somnath.ritadeliveryapp.models.delivery.Order;
import com.somnath.ritadeliveryapp.viewmodels.DashboardViewModel;
public class DashboardActivity extends AppCompatActivity implements OrderAdapter.OnOrderClickListener {
    private DashboardViewModel dashboardViewModel;
    private OrderAdapter orderAdapter;
    private ProgressBar progressBar;
    private TextView tvNoOrders;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView rvOrders;
    private MaterialToolbar toolbar;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable refreshRunnable;
    private static final long REFRESH_INTERVAL_MS = 30000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        initUI();
        setupToolbar();
        setupRecyclerView();
        dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        setupObservers();
        if (dashboardViewModel.getAssignedOrders().getValue() == null) {
            dashboardViewModel.fetchAssignedOrders();
        }
        swipeRefreshLayout.setOnRefreshListener(() -> {
            Toast.makeText(this, "Refreshing orders...", Toast.LENGTH_SHORT).show();
            dashboardViewModel.fetchAssignedOrders();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        startAutoRefresh();
    }
    @Override
    protected void onPause() {
        super.onPause();
        stopAutoRefresh();
    }
    private void startAutoRefresh() {
        refreshRunnable = () -> {
            dashboardViewModel.fetchAssignedOrders();
            handler.postDelayed(refreshRunnable, REFRESH_INTERVAL_MS);
        };
        handler.post(refreshRunnable);
    }
    private void stopAutoRefresh() {
        if (refreshRunnable != null) {
            handler.removeCallbacks(refreshRunnable);
        }
    }
    private void initUI() {
        toolbar = findViewById(R.id.toolbar);
        rvOrders = findViewById(R.id.rv_orders);
        progressBar = findViewById(R.id.progress_bar);
        tvNoOrders = findViewById(R.id.tv_no_orders);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
    }

    private void setupRecyclerView() {
        orderAdapter = new OrderAdapter(this);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(orderAdapter);
    }
    private void setupToolbar() {
        toolbar.setTitle("Assigned Orders");
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }
    private void setupObservers() {
        dashboardViewModel.getLoading().observe(this, isLoading -> {
            swipeRefreshLayout.setRefreshing(isLoading);
        });

        dashboardViewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        dashboardViewModel.getAssignedOrders().observe(this, orders -> {
            progressBar.setVisibility(View.GONE);
            if (orders != null && !orders.isEmpty()) {
                rvOrders.setVisibility(View.VISIBLE);
                tvNoOrders.setVisibility(View.GONE);
                orderAdapter.setOrders(orders);
            } else {
                rvOrders.setVisibility(View.GONE);
                tvNoOrders.setVisibility(View.VISIBLE);
                orderAdapter.setOrders(null);
            }
        });

        dashboardViewModel.getUpdateSuccess().observe(this, isSuccess -> {
            if (isSuccess) {
                // This a confirms the backend was updated.
            }
        });
    }

    @Override
    public void onOrderClick(Order order) {
        Intent intent = new Intent(DashboardActivity.this, OrderDetailsActivity.class);
        intent.putExtra("ORDER_ID", order.getId());
        startActivity(intent);
    }

    @Override
    public void onMarkOfflineDelivered(Order order) {
        // the ViewModel to update the status on the backend
        dashboardViewModel.updateOrderStatusToDelivered(order.getId());
        // INSTANTLY remove the item from the UI using the adapter's method
        orderAdapter.removeOrder(order);
        // Show a confirmation message to the user
        Snackbar.make(swipeRefreshLayout, "Order for " + order.getCustomerName() + " marked as delivered.", Snackbar.LENGTH_LONG).show();
    }
}
