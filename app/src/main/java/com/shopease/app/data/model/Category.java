package com.shopease.app.data.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Category {
    private String id;
    private String name;
    private String imageUrl;
    private int iconResId;
    private int productCount;

    public Category() {}

    public Category(String id, String name, String imageUrl, int iconResId) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.iconResId = iconResId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public int getProductCount() { return productCount; }
    public void setProductCount(int productCount) { this.productCount = productCount; }

    public static List<Category> getDefaultCategories() {
        List<Category> categories = new ArrayList<>();
        categories.add(new Category("electronics", "Electronics", "https://picsum.photos/seed/electronics/200", android.R.drawable.ic_menu_compass));
        categories.add(new Category("jewelery", "Jewelery", "https://picsum.photos/seed/jewelry/200", android.R.drawable.ic_menu_gallery));
        categories.add(new Category("men's clothing", "Men's Fashion", "https://picsum.photos/seed/mensfashion/200", android.R.drawable.ic_menu_myplaces));
        categories.add(new Category("women's clothing", "Women's Fashion", "https://picsum.photos/seed/womensfashion/200", android.R.drawable.ic_menu_my_calendar));
        return categories;
    }
}
