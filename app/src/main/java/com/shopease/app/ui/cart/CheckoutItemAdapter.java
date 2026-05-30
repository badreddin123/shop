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
import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CheckoutItemAdapter extends RecyclerView.Adapter<CheckoutItemAdapter.ViewHolder> {

    private List<CartItem> items = new ArrayList<>();

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checkout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.titleText.setText(item.getTitle());
        holder.priceText.setText(item.getFormattedPrice());
        holder.quantityText.setText("Qty: " + item.getQuantity());
        holder.totalText.setText(item.getFormattedTotalPrice());

        Glide.with(holder.itemView.getContext())
                .load(item.getImage())
                .transform(new CenterCrop(), new RoundedCorners(8))
                .placeholder(com.shopease.app.R.drawable.ic_cart_badge)
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<CartItem> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleText, priceText, quantityText, totalText;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.checkoutItemImage);
            titleText = itemView.findViewById(R.id.checkoutItemTitle);
            priceText = itemView.findViewById(R.id.checkoutItemPrice);
            quantityText = itemView.findViewById(R.id.checkoutItemQuantity);
            totalText = itemView.findViewById(R.id.checkoutItemTotal);
        }
    }
}
