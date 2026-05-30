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

public class ProductListFragmentArgs implements NavArgs {
  private final HashMap arguments = new HashMap();

  private ProductListFragmentArgs() {
  }

  @SuppressWarnings("unchecked")
  private ProductListFragmentArgs(HashMap argumentsMap) {
    this.arguments.putAll(argumentsMap);
  }

  @NonNull
  @SuppressWarnings("unchecked")
  public static ProductListFragmentArgs fromBundle(@NonNull Bundle bundle) {
    ProductListFragmentArgs __result = new ProductListFragmentArgs();
    bundle.setClassLoader(ProductListFragmentArgs.class.getClassLoader());
    if (bundle.containsKey("categoryId")) {
      String categoryId;
      categoryId = bundle.getString("categoryId");
      if (categoryId == null) {
        throw new IllegalArgumentException("Argument \"categoryId\" is marked as non-null but was passed a null value.");
      }
      __result.arguments.put("categoryId", categoryId);
    } else {
      __result.arguments.put("categoryId", "all");
    }
    if (bundle.containsKey("categoryName")) {
      String categoryName;
      categoryName = bundle.getString("categoryName");
      if (categoryName == null) {
        throw new IllegalArgumentException("Argument \"categoryName\" is marked as non-null but was passed a null value.");
      }
      __result.arguments.put("categoryName", categoryName);
    } else {
      __result.arguments.put("categoryName", "All Products");
    }
    return __result;
  }

  @NonNull
  @SuppressWarnings("unchecked")
  public static ProductListFragmentArgs fromSavedStateHandle(
      @NonNull SavedStateHandle savedStateHandle) {
    ProductListFragmentArgs __result = new ProductListFragmentArgs();
    if (savedStateHandle.contains("categoryId")) {
      String categoryId;
      categoryId = savedStateHandle.get("categoryId");
      if (categoryId == null) {
        throw new IllegalArgumentException("Argument \"categoryId\" is marked as non-null but was passed a null value.");
      }
      __result.arguments.put("categoryId", categoryId);
    } else {
      __result.arguments.put("categoryId", "all");
    }
    if (savedStateHandle.contains("categoryName")) {
      String categoryName;
      categoryName = savedStateHandle.get("categoryName");
      if (categoryName == null) {
        throw new IllegalArgumentException("Argument \"categoryName\" is marked as non-null but was passed a null value.");
      }
      __result.arguments.put("categoryName", categoryName);
    } else {
      __result.arguments.put("categoryName", "All Products");
    }
    return __result;
  }

  @SuppressWarnings("unchecked")
  @NonNull
  public String getCategoryId() {
    return (String) arguments.get("categoryId");
  }

  @SuppressWarnings("unchecked")
  @NonNull
  public String getCategoryName() {
    return (String) arguments.get("categoryName");
  }

  @SuppressWarnings("unchecked")
  @NonNull
  public Bundle toBundle() {
    Bundle __result = new Bundle();
    if (arguments.containsKey("categoryId")) {
      String categoryId = (String) arguments.get("categoryId");
      __result.putString("categoryId", categoryId);
    } else {
      __result.putString("categoryId", "all");
    }
    if (arguments.containsKey("categoryName")) {
      String categoryName = (String) arguments.get("categoryName");
      __result.putString("categoryName", categoryName);
    } else {
      __result.putString("categoryName", "All Products");
    }
    return __result;
  }

  @SuppressWarnings("unchecked")
  @NonNull
  public SavedStateHandle toSavedStateHandle() {
    SavedStateHandle __result = new SavedStateHandle();
    if (arguments.containsKey("categoryId")) {
      String categoryId = (String) arguments.get("categoryId");
      __result.set("categoryId", categoryId);
    } else {
      __result.set("categoryId", "all");
    }
    if (arguments.containsKey("categoryName")) {
      String categoryName = (String) arguments.get("categoryName");
      __result.set("categoryName", categoryName);
    } else {
      __result.set("categoryName", "All Products");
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
    ProductListFragmentArgs that = (ProductListFragmentArgs) object;
    if (arguments.containsKey("categoryId") != that.arguments.containsKey("categoryId")) {
      return false;
    }
    if (getCategoryId() != null ? !getCategoryId().equals(that.getCategoryId()) : that.getCategoryId() != null) {
      return false;
    }
    if (arguments.containsKey("categoryName") != that.arguments.containsKey("categoryName")) {
      return false;
    }
    if (getCategoryName() != null ? !getCategoryName().equals(that.getCategoryName()) : that.getCategoryName() != null) {
      return false;
    }
    return true;
  }

  @Override
  public int hashCode() {
    int result = 1;
    result = 31 * result + (getCategoryId() != null ? getCategoryId().hashCode() : 0);
    result = 31 * result + (getCategoryName() != null ? getCategoryName().hashCode() : 0);
    return result;
  }

  @Override
  public String toString() {
    return "ProductListFragmentArgs{"
        + "categoryId=" + getCategoryId()
        + ", categoryName=" + getCategoryName()
        + "}";
  }

  public static final class Builder {
    private final HashMap arguments = new HashMap();

    @SuppressWarnings("unchecked")
    public Builder(@NonNull ProductListFragmentArgs original) {
      this.arguments.putAll(original.arguments);
    }

    public Builder() {
    }

    @NonNull
    public ProductListFragmentArgs build() {
      ProductListFragmentArgs result = new ProductListFragmentArgs(arguments);
      return result;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public Builder setCategoryId(@NonNull String categoryId) {
      if (categoryId == null) {
        throw new IllegalArgumentException("Argument \"categoryId\" is marked as non-null but was passed a null value.");
      }
      this.arguments.put("categoryId", categoryId);
      return this;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public Builder setCategoryName(@NonNull String categoryName) {
      if (categoryName == null) {
        throw new IllegalArgumentException("Argument \"categoryName\" is marked as non-null but was passed a null value.");
      }
      this.arguments.put("categoryName", categoryName);
      return this;
    }

    @SuppressWarnings({"unchecked","GetterOnBuilder"})
    @NonNull
    public String getCategoryId() {
      return (String) arguments.get("categoryId");
    }

    @SuppressWarnings({"unchecked","GetterOnBuilder"})
    @NonNull
    public String getCategoryName() {
      return (String) arguments.get("categoryName");
    }
  }
}
