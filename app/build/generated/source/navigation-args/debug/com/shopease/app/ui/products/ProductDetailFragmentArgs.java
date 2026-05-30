package com.shopease.app.ui.products;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.lifecycle.SavedStateHandle;
import androidx.navigation.NavArgs;
import java.lang.IllegalArgumentException;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.HashMap;

public class ProductDetailFragmentArgs implements NavArgs {
  private final HashMap arguments = new HashMap();

  private ProductDetailFragmentArgs() {
  }

  @SuppressWarnings("unchecked")
  private ProductDetailFragmentArgs(HashMap argumentsMap) {
    this.arguments.putAll(argumentsMap);
  }

  @NonNull
  @SuppressWarnings("unchecked")
  public static ProductDetailFragmentArgs fromBundle(@NonNull Bundle bundle) {
    ProductDetailFragmentArgs __result = new ProductDetailFragmentArgs();
    bundle.setClassLoader(ProductDetailFragmentArgs.class.getClassLoader());
    if (bundle.containsKey("productId")) {
      int productId;
      productId = bundle.getInt("productId");
      __result.arguments.put("productId", productId);
    } else {
      throw new IllegalArgumentException("Required argument \"productId\" is missing and does not have an android:defaultValue");
    }
    return __result;
  }

  @NonNull
  @SuppressWarnings("unchecked")
  public static ProductDetailFragmentArgs fromSavedStateHandle(
      @NonNull SavedStateHandle savedStateHandle) {
    ProductDetailFragmentArgs __result = new ProductDetailFragmentArgs();
    if (savedStateHandle.contains("productId")) {
      int productId;
      productId = savedStateHandle.get("productId");
      __result.arguments.put("productId", productId);
    } else {
      throw new IllegalArgumentException("Required argument \"productId\" is missing and does not have an android:defaultValue");
    }
    return __result;
  }

  @SuppressWarnings("unchecked")
  public int getProductId() {
    return (int) arguments.get("productId");
  }

  @SuppressWarnings("unchecked")
  @NonNull
  public Bundle toBundle() {
    Bundle __result = new Bundle();
    if (arguments.containsKey("productId")) {
      int productId = (int) arguments.get("productId");
      __result.putInt("productId", productId);
    }
    return __result;
  }

  @SuppressWarnings("unchecked")
  @NonNull
  public SavedStateHandle toSavedStateHandle() {
    SavedStateHandle __result = new SavedStateHandle();
    if (arguments.containsKey("productId")) {
      int productId = (int) arguments.get("productId");
      __result.set("productId", productId);
    }
    return __result;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
        return true;
    }
    if (object == null || getClass() != object.getClass()) {
        return false;
    }
    ProductDetailFragmentArgs that = (ProductDetailFragmentArgs) object;
    if (arguments.containsKey("productId") != that.arguments.containsKey("productId")) {
      return false;
    }
    if (getProductId() != that.getProductId()) {
      return false;
    }
    return true;
  }

  @Override
  public int hashCode() {
    int result = 1;
    result = 31 * result + getProductId();
    return result;
  }

  @Override
  public String toString() {
    return "ProductDetailFragmentArgs{"
        + "productId=" + getProductId()
        + "}";
  }

  public static final class Builder {
    private final HashMap arguments = new HashMap();

    @SuppressWarnings("unchecked")
    public Builder(@NonNull ProductDetailFragmentArgs original) {
      this.arguments.putAll(original.arguments);
    }

    @SuppressWarnings("unchecked")
    public Builder(int productId) {
      this.arguments.put("productId", productId);
    }

    @NonNull
    public ProductDetailFragmentArgs build() {
      ProductDetailFragmentArgs result = new ProductDetailFragmentArgs(arguments);
      return result;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public Builder setProductId(int productId) {
      this.arguments.put("productId", productId);
      return this;
    }

    @SuppressWarnings({"unchecked","GetterOnBuilder"})
    public int getProductId() {
      return (int) arguments.get("productId");
    }
  }
}
