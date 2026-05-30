package com.shopease.app.data.remote;

import com.shopease.app.data.model.Product;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("products")
    Call<List<Product>> getAllProducts();

    @GET("products/{id}")
    Call<Product> getProductById(@Path("id") int id);

    @GET("products/categories")
    Call<List<String>> getAllCategories();

    @GET("products/category/{category}")
    Call<List<Product>> getProductsByCategory(@Path("category") String category);

    @GET("products")
    Call<List<Product>> getProductsSorted(@Query("sort") String sort);

    @GET("products")
    Call<List<Product>> getProductsWithLimit(@Query("limit") int limit);
}
