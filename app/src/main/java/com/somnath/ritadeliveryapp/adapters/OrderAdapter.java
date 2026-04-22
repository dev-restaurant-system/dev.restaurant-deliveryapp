package com.somnath.ritadeliveryapp.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.somnath.ritadeliveryapp.R;
import com.somnath.ritadeliveryapp.models.delivery.Order;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private final List<Order> orders = new ArrayList<>();
    private final OnOrderClickListener listener;
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
        void onMarkOfflineDelivered(Order order);
    }
    public OrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }
    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order, listener);
    }
    @Override
    public int getItemCount() {
        return orders.size();
    }
    public void setOrders(List<Order> newOrders) {
        this.orders.clear();
        if (newOrders != null) {
            this.orders.addAll(newOrders);
        }
        notifyDataSetChanged();
    }
    public void removeOrder(Order order) {
        int position = -1;
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(order.getId())) {
                position = i;
                break;
            }
        }
        if (position != -1) {
            orders.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, orders.size());
        }
    }
    static class OrderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCustomerName, tvAddress, tvTotal, tvCustomerPhone,tvOrderId;
        private final Button btnMarkDelivered;
        private final MaterialCardView orderCardView;
        private final Context context;
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvAddress = itemView.findViewById(R.id.tv_order_address);
            tvTotal = itemView.findViewById(R.id.tv_order_total);
            btnMarkDelivered = itemView.findViewById(R.id.btn_mark_delivered);
            orderCardView = itemView.findViewById(R.id.order_card_view);
            tvCustomerPhone = itemView.findViewById(R.id.tv_customer_phone);
            tvOrderId = itemView.findViewById(R.id.tv_order_id); // Add this line

        }
        public void bind(final Order order, final OnOrderClickListener listener) {
            tvCustomerName.setText(order.getCustomerName());
            tvOrderId.setText("Order ID: " + order.getId());
            tvAddress.setText(order.getDeliveryAddress());
            tvTotal.setText(String.format(Locale.US, "₹%.2f", order.getTotalAmount()));
            if (order.getCustomerPhone() != null && !order.getCustomerPhone().isEmpty()) {
                tvCustomerPhone.setText(order.getCustomerPhone());
                tvCustomerPhone.setVisibility(View.VISIBLE);
            } else {
                tvCustomerPhone.setVisibility(View.GONE);
            }

            String orderType = order.getOrderType();
            Log.d("OrderAdapterDebug", "Order ID: " + order.getId() + ", OrderType from server: '" + orderType + "'");

            if (orderType != null &&
                    ("offline".equalsIgnoreCase(orderType) ||
                            "dine-in".equalsIgnoreCase(orderType) ||
                            "OFFLINE_DELIVERY".equalsIgnoreCase(orderType))) {

                orderCardView.setCardBackgroundColor(ContextCompat.getColor(context, R.color.offline_order_background));
                btnMarkDelivered.setVisibility(View.VISIBLE);
                itemView.setClickable(false);
                btnMarkDelivered.setOnClickListener(v -> listener.onMarkOfflineDelivered(order));

            } else {
                orderCardView.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
                btnMarkDelivered.setVisibility(View.GONE);
                itemView.setClickable(true);
                itemView.setOnClickListener(v -> listener.onOrderClick(order));
            }
        }
    }
}
