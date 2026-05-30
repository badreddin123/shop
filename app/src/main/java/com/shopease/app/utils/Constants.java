package com.shopease.app.utils;

public class Constants {
    public static final String BASE_URL = "https://fakestoreapi.com/";
    public static final String FIREBASE_USERS_COLLECTION = "users";
    public static final String FIREBASE_ORDERS_COLLECTION = "orders";
    public static final String FIREBASE_CART_COLLECTION = "cart";
    public static final String FIREBASE_FAVORITES_COLLECTION = "favorites";
    public static final String PREF_NAME = "shopease_prefs";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_NAME = "user_name";
    public static final String DELIVERY_FEE = "delivery_fee";
    public static final double FREE_DELIVERY_THRESHOLD = 50.0;
    public static final double STANDARD_DELIVERY_FEE = 4.99;
    public static final int CONNECT_TIMEOUT = 30;
    public static final int READ_TIMEOUT = 30;
    public static final int WRITE_TIMEOUT = 30;
    public static final String DATE_FORMAT = "MMM dd, yyyy";
    public static final String TIME_FORMAT = "hh:mm a";
}
