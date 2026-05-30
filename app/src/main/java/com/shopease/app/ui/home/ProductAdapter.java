package com.shopease.app.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.shopease.app.R;
import com.shopease.app.data.model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<Product> products = new ArrayList<>();
    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.titleText.setText(product.getTitle());
        holder.priceText.setText(product.getFormattedPrice());

        if (product.getRating() != null) {
            holder.ratingBar.setRating((float) product.getRating().getRate());
            holder.ratingCount.setText("(" + product.getRating().getCount() + ")");
        }

        Glide.with(holder.itemView.getContext())
                .load(product.getImage())
                .transform(new CenterCrop(), new RoundedCorners(12))
                .placeholder(com.shopease.app.R.drawable.ic_cart_badge)
                .into(holder.imageView);

        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void submitList(List<Product> list) {
        this.products = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleText, priceText, ratingCount;
        RatingBar ratingBar;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.productImage);
            titleText = itemView.findViewById(R.id.productTitle);
            priceText = itemView.findViewById(R.id.productPrice);
            ratingBar = itemView.findViewById(R.id.productRating);
            ratingCount = itemView.findViewById(R.id.ratingCount);
        }
    }
}
