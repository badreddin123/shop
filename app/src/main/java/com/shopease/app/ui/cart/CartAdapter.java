package com.shopease.app.ui.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.google.android.material.button.MaterialButton;
import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<CartItem> items = new ArrayList<>();
    private final OnQuantityChangeListener quantityListener;
    private final OnRemoveListener removeListener;

    public interface OnQuantityChangeListener {
        void onQuantityChange(CartItem item, int newQuantity);
    }

    public interface OnRemoveListener {
        void onRemove(CartItem item);
    }

    public CartAdapter(OnQuantityChangeListener quantityListener, OnRemoveListener removeListener) {
        this.quantityListener = quantityListener;
        this.removeListener = removeListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.titleText.setText(item.getTitle());
        holder.priceText.setText(item.getFormattedPrice());
        holder.totalText.setText(item.getFormattedTotalPrice());
        holder.quantityText.setText(String.valueOf(item.getQuantity()));

        Glide.with(holder.itemView.getContext())
                .load(item.getImage())
                .transform(new CenterCrop(), new RoundedCorners(8))
                .placeholder(com.shopease.app.R.drawable.ic_cart_badge)
                .into(holder.imageView);

        holder.increaseButton.setOnClickListener(v ->
                quantityListener.onQuantityChange(item, item.getQuantity() + 1));

        holder.decreaseButton.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                quantityListener.onQuantityChange(item, item.getQuantity() - 1);
            } else {
                removeListener.onRemove(item);
            }
        });

        holder.removeButton.setOnClickListener(v -> removeListener.onRemove(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<CartItem> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<CartItem> getCurrentItems() {
        return items;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleText, priceText, totalText, quantityText;
        MaterialButton increaseButton, decreaseButton, removeButton;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.cartItemImage);
            titleText = itemView.findViewById(R.id.cartItemTitle);
            priceText = itemView.findViewById(R.id.cartItemPrice);
            totalText = itemView.findViewById(R.id.cartItemTotal);
            quantityText = itemView.findViewById(R.id.quantityText);
            increaseButton = itemView.findViewById(R.id.increaseButton);
            decreaseButton = itemView.findViewById(R.id.decreaseButton);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
    }
}
