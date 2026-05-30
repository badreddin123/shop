package com.shopease.app.data.local;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.shopease.app.data.model.CartItem;

import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;

public class Converters {

    private static final Gson gson = new Gson();

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date != null ? date.getTime() : null;
    }

    @TypeConverter
    public static Date timestampToDate(Long timestamp) {
        return timestamp != null ? new Date(timestamp) : null;
    }

    @TypeConverter
    public static String cartItemsToJson(List<CartItem> items) {
        return items != null ? gson.toJson(items) : "[]";
    }

    @TypeConverter
    public static List<CartItem> jsonToCartItems(String json) {
        if (json == null) return new java.util.ArrayList<>();
        Type type = new TypeToken<List<CartItem>>() {}.getType();
        return gson.fromJson(json, type);
    }
}
