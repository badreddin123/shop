package com.shopease.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.local.AppDatabase;
import com.shopease.app.data.local.ProductDao;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.remote.FirebaseDatabaseManager;
import com.shopease.app.data.remote.RetrofitClient;
import com.shopease.app.utils.NetworkUtils;
import com.shopease.app.utils.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductRepository {
    private static ProductRepository instance;
    private final ProductDao productDao;
    private final RetrofitClient retrofitClient;
    private final FirebaseDatabaseManager dbManager;
    private final Context context;
    private final ExecutorService executor;

    private ProductRepository(Context context) {
        this.context = context.getApplicationContext();
        this.productDao = AppDatabase.getInstance(context).productDao();
        this.retrofitClient = RetrofitClient.getInstance();
        this.dbManager = FirebaseDatabaseManager.getInstance();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public static synchronized ProductRepository getInstance(Context context) {
        if (instance == null) {
            instance = new ProductRepository(context.getApplicationContext());
        }
        return instance;
    }

    public LiveData<Resource<List<Product>>> getAllProducts() {
        MutableLiveData<Resource<List<Product>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        if (!NetworkUtils.isNetworkAvailable(context)) {
            executor.execute(() -> {
                List<Product> cached = productDao.getAllProducts();
                if (cached != null && !cached.isEmpty()) {
                    result.postValue(Resource.success(cached));
                } else {
                    result.postValue(Resource.error("No internet connection"));
                }
            });
            return result;
        }

        retrofitClient.getApiService().getAllProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    executor.execute(() -> {
                        productDao.deleteAll();
                        productDao.insertAll(products);
                        result.postValue(Resource.success(products));
                    });
                } else {
                    loadCachedProducts(result);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                loadCachedProducts(result);
            }
        });

        return result;
    }

    public LiveData<Resource<Product>> getProductById(int productId) {
        MutableLiveData<Resource<Product>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        if (!NetworkUtils.isNetworkAvailable(context)) {
            executor.execute(() -> {
                Product cached = productDao.getProductById(productId);
                if (cached != null) {
                    result.postValue(Resource.success(cached));
                } else {
                    result.postValue(Resource.error("No internet connection"));
                }
            });
            return result;
        }

        retrofitClient.getApiService().getProductById(productId).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Product product = response.body();
                    executor.execute(() -> {
                        productDao.insert(product);
                        result.postValue(Resource.success(product));
                    });
                } else {
                    loadCachedProduct(productId, result);
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                loadCachedProduct(productId, result);
            }
        });

        return result;
    }

    public LiveData<Resource<List<Product>>> getProductsByCategory(String category) {
        MutableLiveData<Resource<List<Product>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        if ("all".equals(category)) {
            LiveData<Resource<List<Product>>> allResult = getAllProducts();
            allResult.observeForever(data -> result.postValue(data));
            return result;
        }

        if (!NetworkUtils.isNetworkAvailable(context)) {
            executor.execute(() -> {
                List<Product> cached = productDao.getProductsByCategory(category);
                if (cached != null && !cached.isEmpty()) {
                    result.postValue(Resource.success(cached));
                } else {
                    result.postValue(Resource.error("No internet connection"));
                }
            });
            return result;
        }

        retrofitClient.getApiService().getProductsByCategory(category).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    executor.execute(() -> {
                        productDao.insertAll(products);
                        result.postValue(Resource.success(products));
                    });
                } else {
                    loadCachedByCategory(category, result);
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                loadCachedByCategory(category, result);
            }
        });

        return result;
    }

    public LiveData<Resource<List<Product>>> searchProducts(String query) {
        MutableLiveData<Resource<List<Product>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        executor.execute(() -> {
            List<Product> localResults = productDao.searchProducts(query);
            result.postValue(Resource.success(localResults));
        });

        if (NetworkUtils.isNetworkAvailable(context)) {
            retrofitClient.getApiService().getAllProducts().enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Product> filtered = new ArrayList<>();
                        String lowerQuery = query.toLowerCase();
                        for (Product p : response.body()) {
                            if ((p.getTitle() != null && p.getTitle().toLowerCase().contains(lowerQuery)) ||
                                (p.getDescription() != null && p.getDescription().toLowerCase().contains(lowerQuery)) ||
                                (p.getCategory() != null && p.getCategory().toLowerCase().contains(lowerQuery))) {
                                filtered.add(p);
                            }
                        }
                        executor.execute(() -> {
                            productDao.insertAll(response.body());
                            result.postValue(Resource.success(filtered));
                        });
                    }
                }

                @Override
                public void onFailure(Call<List<Product>> call, Throwable t) {}
            });
        }

        return result;
    }

    public LiveData<Resource<List<Product>>> getFavoriteProducts(String userId) {
        MutableLiveData<Resource<List<Product>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        dbManager.getFavoriteIds(userId, new FirebaseDatabaseManager.DatabaseCallback<List<Integer>>() {
            @Override
            public void onSuccess(List<Integer> ids) {
                executor.execute(() -> {
                    List<Product> favorites = new ArrayList<>();
                    for (Integer id : ids) {
                        Product p = productDao.getProductById(id);
                        if (p != null) {
                            p.setFavorite(true);
                            favorites.add(p);
                        }
                    }
                    result.postValue(Resource.success(favorites));
                    if (result.hasActiveObservers() && (favorites == null || favorites.isEmpty())) {
                        result.postValue(Resource.success(new ArrayList<>()));
                    }
                });
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    public LiveData<Resource<Boolean>> toggleFavorite(String userId, int productId) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        dbManager.toggleFavorite(userId, productId, new FirebaseDatabaseManager.DatabaseCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isFavorite) {
                executor.execute(() -> {
                    productDao.setFavorite(productId, isFavorite);
                    result.postValue(Resource.success(isFavorite));
                });
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    private void loadCachedProducts(MutableLiveData<Resource<List<Product>>> result) {
        executor.execute(() -> {
            List<Product> cached = productDao.getAllProducts();
            if (cached != null && !cached.isEmpty()) {
                result.postValue(Resource.success(cached));
            } else {
                result.postValue(Resource.error("Failed to load products"));
            }
        });
    }

    private void loadCachedProduct(int productId, MutableLiveData<Resource<Product>> result) {
        executor.execute(() -> {
            Product cached = productDao.getProductById(productId);
            if (cached != null) {
                result.postValue(Resource.success(cached));
            } else {
                result.postValue(Resource.error("Failed to load product"));
            }
        });
    }

    private void loadCachedByCategory(String category, MutableLiveData<Resource<List<Product>>> result) {
        executor.execute(() -> {
            List<Product> cached = "all".equals(category)
                    ? productDao.getAllProducts()
                    : productDao.getProductsByCategory(category);
            if (cached != null && !cached.isEmpty()) {
                result.postValue(Resource.success(cached));
            } else {
                result.postValue(Resource.error("Failed to load products"));
            }
        });
    }
}
