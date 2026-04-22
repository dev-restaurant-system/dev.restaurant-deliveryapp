package com.somnath.ritadeliveryapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.somnath.ritadeliveryapp.R;
import com.somnath.ritadeliveryapp.models.delivery.Order;
import com.somnath.ritadeliveryapp.viewmodels.OrderDetailsViewModel;
import java.util.Locale;

public class OrderDetailsActivity extends AppCompatActivity implements OnMapReadyCallback {
    private OrderDetailsViewModel viewModel;
    private GoogleMap gMap;
    private Long orderId;

    private MaterialToolbar toolbar;
    private Order currentOrder;
    private TextView tvCustomerName, tvCustomerAddress, tvPaymentStatus, tvOrderTotal, tvOrderStatus;
    private Button btnUpdateStatus, btnNavigate;
    private ProgressBar progressBar;
    private CheckBox cbCashCollected;
    private TextView tvCustomerPhone;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        orderId = getIntent().getLongExtra("ORDER_ID", -1);
        if (orderId == -1) {
            Toast.makeText(this, "Invalid Order ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initUI();
        setupToolbar();
        initMap();

        viewModel = new ViewModelProvider(this).get(OrderDetailsViewModel.class);
        setupObservers();
        viewModel.fetchOrderDetails(orderId);
    }

    private void initMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        gMap = googleMap;
        if (currentOrder != null) {
            updateMapLocation(currentOrder);
        }
    }
    private void initUI() {
        toolbar = findViewById(R.id.toolbar_order_details);
        tvCustomerName = findViewById(R.id.tv_customer_name);
        tvCustomerAddress = findViewById(R.id.tv_customer_address);
        tvPaymentStatus = findViewById(R.id.tv_payment_status);
        tvOrderTotal = findViewById(R.id.tv_order_total);
        tvOrderStatus = findViewById(R.id.tv_order_status);
        tvCustomerPhone = findViewById(R.id.tvcustomerphone);
        btnUpdateStatus = findViewById(R.id.btn_update_status);
        btnNavigate = findViewById(R.id.btn_navigate);
        progressBar = findViewById(R.id.progress_bar);
        cbCashCollected = findViewById(R.id.cb_cash_collected);
        btnUpdateStatus.setOnClickListener(v -> handleStatusUpdate());
        btnNavigate.setOnClickListener(v -> startNavigation());

    }
    private void setupObservers() {
        viewModel.getLoading().observe(this, isLoading ->
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(this, error -> {
            if (error != null) Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        });

        viewModel.getOrderDetails().observe(this, order -> {
            if (order != null) {
                currentOrder = order;
                updateUI(order);
            }
        });

        viewModel.getUpdateSuccess().observe(this, success -> {
            if (success != null && success) {
                Toast.makeText(this, "Status Updated!", Toast.LENGTH_SHORT).show();
                viewModel.fetchOrderDetails(orderId); // Refresh details
            }
        });
    }

    private void updateUI(Order order) {
        tvCustomerName.setText(order.getCustomerName() != null ? order.getCustomerName() : "Customer Name Not Found");
        tvCustomerAddress.setText(order.getDeliveryAddress() != null ? order.getDeliveryAddress() : "Address Not Available");
        tvOrderTotal.setText(String.format(Locale.US, "Total: ₹%.2f (%s)", order.getTotalAmount(), order.getPaymentMethod()));
        if (order.getCustomerPhone() != null && !order.getCustomerPhone().isEmpty()) {
            tvCustomerPhone.setText(order.getCustomerPhone());
            tvCustomerPhone.setVisibility(View.VISIBLE);
        } else {
            tvCustomerPhone.setVisibility(View.GONE);
        }
        // Dynamic Payment Status Logic
        String paymentStatus = order.getPaymentStatus();
        if (paymentStatus != null) {
            tvPaymentStatus.setVisibility(View.VISIBLE);
            switch (paymentStatus.toUpperCase()) {
                case "PAID":
                    tvPaymentStatus.setText("PAID");
                    tvPaymentStatus.setBackgroundResource(R.drawable.status_background_paid);
                    break;
                case "PENDING":
                    tvPaymentStatus.setText("PENDING");
                    tvPaymentStatus.setBackgroundResource(R.drawable.status_background_pending);
                    break;
                case "FAILED":
                    tvPaymentStatus.setText("FAILED");
                    tvPaymentStatus.setBackgroundResource(R.drawable.status_background_cancelled);
                    break;
                default:
                    tvPaymentStatus.setText(paymentStatus);
                    tvPaymentStatus.setBackground(null);
                    break;
            }
        } else {
            tvPaymentStatus.setVisibility(View.GONE);
        }

        updateStatusUI(order.getStatus());

        if (gMap != null) {
            updateMapLocation(order);
        }
    }
    private void updateMapLocation(Order order) {
        if (order.getLatitude() != null && order.getLongitude() != null) {
            LatLng customerLocation = new LatLng(order.getLatitude(), order.getLongitude());
            gMap.clear();
            gMap.addMarker(new MarkerOptions().position(customerLocation).title("Delivery Location"));
            gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(customerLocation, 15));
        }
    }
    private void updateStatusUI(String status) {
        cbCashCollected.setVisibility(View.GONE);
        cbCashCollected.setOnCheckedChangeListener(null);
        cbCashCollected.setChecked(false);

        tvOrderStatus.setText(String.format("Status: %s", status.replace("_", " ")));

        switch (status.toUpperCase()) {
            case "ACCEPTED":
            case "READY_FOR_PICKUP":
                btnUpdateStatus.setText("Mark as Out for Delivery");
                btnUpdateStatus.setEnabled(true);
                break;
            case "OUT_FOR_DELIVERY":
                btnUpdateStatus.setText("Mark as Delivered");
                if ("COD".equalsIgnoreCase(currentOrder.getPaymentMethod())) {
                    cbCashCollected.setVisibility(View.VISIBLE);
                    btnUpdateStatus.setEnabled(false);
                    cbCashCollected.setOnCheckedChangeListener((buttonView, isChecked) -> btnUpdateStatus.setEnabled(isChecked));
                } else {
                    btnUpdateStatus.setEnabled(true);
                }
                break;
            case "DELIVERED":
            case "CANCELLED":
            case "REJECTED":
                btnUpdateStatus.setText(status.replace("_", " "));
                btnUpdateStatus.setEnabled(false);
                break;
            default:
                btnUpdateStatus.setText("Status Unknown");
                btnUpdateStatus.setEnabled(false);
                break;
        }
    }

    private void handleStatusUpdate() {
        if (currentOrder == null || currentOrder.getStatus() == null) {
            return;
        }

        String currentStatus = currentOrder.getStatus().toUpperCase();
        String nextOrderStatus = "";
        String nextPaymentStatus = null;

        if (currentStatus.equals("ACCEPTED") || currentStatus.equals("READY_FOR_PICKUP")) {
            nextOrderStatus = "OUT_FOR_DELIVERY";
        } else if (currentStatus.equals("OUT_FOR_DELIVERY")) {
            if ("COD".equalsIgnoreCase(currentOrder.getPaymentMethod()) && !cbCashCollected.isChecked()) {
                Toast.makeText(this, "Please confirm you have collected the cash.", Toast.LENGTH_SHORT).show();
                return;
            }
            nextOrderStatus = "DELIVERED";
            if ("COD".equalsIgnoreCase(currentOrder.getPaymentMethod())) {
                nextPaymentStatus = "PAID";
            }
        }

        if (!nextOrderStatus.isEmpty()) {
            viewModel.updateOrderStatus(orderId, nextOrderStatus, nextPaymentStatus);
        }
    }

    private void startNavigation() {
        if (currentOrder != null && currentOrder.getLatitude() != null && currentOrder.getLongitude() != null) {
            double lat = currentOrder.getLatitude();
            double lon = currentOrder.getLongitude();
            String uriString = String.format(Locale.US, "geo:%f,%f?q=%f,%f(%s)", lat, lon, lat, lon, "Delivery Location");
            Uri gmmIntentUri = Uri.parse(uriString);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Toast.makeText(this, "Google Maps is not installed.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Location data unavailable.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> finish());
    }
}
