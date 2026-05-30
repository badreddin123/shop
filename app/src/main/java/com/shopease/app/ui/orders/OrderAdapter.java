package com.shopease.app.ui.orders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.data.model.Order;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private List<Order> orders = new ArrayList<>();
    private final OnOrderClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.orderIdText.setText(String.format("Order #%s", Order.formatId(order.getId())));
        holder.dateText.setText(order.getCreatedAt() != null ?
                dateFormat.format(order.getCreatedAt()) : "");
        holder.totalText.setText(order.getFormattedTotal());
        holder.statusText.setText(order.getStatus());
        holder.itemCountText.setText(String.format("%d item(s)", order.getItemCount()));

        int statusColor;
        switch (order.getStatus() != null ? order.getStatus() : "") {
            case "Delivered":
                statusColor = holder.itemView.getContext().getColor(R.color.success_green);
                break;
            case "Shipped":
                statusColor = holder.itemView.getContext().getColor(R.color.info_blue);
                break;
            case "Confirmed":
                statusColor = holder.itemView.getContext().getColor(R.color.secondary);
                break;
            case "Cancelled":
                statusColor = holder.itemView.getContext().getColor(R.color.error);
                break;
            default:
                statusColor = holder.itemView.getContext().getColor(R.color.warning_orange);
        }
        holder.statusText.setTextColor(statusColor);

        holder.cardView.setOnClickListener(v -> listener.onOrderClick(order));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void submitList(List<Order> list) {
        this.orders = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView orderIdText, dateText, totalText, statusText, itemCountText;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            orderIdText = itemView.findViewById(R.id.orderIdText);
            dateText = itemView.findViewById(R.id.dateText);
            totalText = itemView.findViewById(R.id.totalText);
            statusText = itemView.findViewById(R.id.statusText);
            itemCountText = itemView.findViewById(R.id.itemCountText);
        }
    }
}
