package com.shopease.app.ui.home;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.shopease.app.R;
import java.lang.IllegalArgumentException;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.HashMap;

public class HomeFragmentDirections {
  private HomeFragmentDirections() {
  }

  @NonNull
  public static ActionHomeFragmentToProductDetailFragment actionHomeFragmentToProductDetailFragment(
      int productId) {
    return new ActionHomeFragmentToProductDetailFragment(productId);
  }

  @NonNull
  public static ActionHomeFragmentToProductListFragment actionHomeFragmentToProductListFragment() {
    return new ActionHomeFragmentToProductListFragment();
  }

  @NonNull
  public static NavDirections actionHomeFragmentToCartFragment() {
    return new ActionOnlyNavDirections(R.id.action_homeFragment_to_cartFragment);
  }

  @NonNull
  public static NavDirections actionHomeFragmentToSearchFragment() {
    return new ActionOnlyNavDirections(R.id.action_homeFragment_to_searchFragment);
  }

  public static class ActionHomeFragmentToProductDetailFragment implements NavDirections {
    private final HashMap arguments = new HashMap();

    @SuppressWarnings("unchecked")
    private ActionHomeFragmentToProductDetailFragment(int productId) {
      this.arguments.put("productId", productId);
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public ActionHomeFragmentToProductDetailFragment setProductId(int productId) {
      this.arguments.put("productId", productId);
      return this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NonNull
    public Bundle getArguments() {
      Bundle __result = new Bundle();
      if (arguments.containsKey("productId")) {
        int productId = (int) arguments.get("productId");
        __result.putInt("productId", productId);
      }
      return __result;
    }

    @Override
    public int getActionId() {
      return R.id.action_homeFragment_to_productDetailFragment;
    }

    @SuppressWarnings("unchecked")
    public int getProductId() {
      return (int) arguments.get("productId");
    }

    @Override
    public boolean equals(Object object) {
      if (this == object) {
          return true;
      }
      if (object == null || getClass() != object.getClass()) {
          return false;
      }
      ActionHomeFragmentToProductDetailFragment that = (ActionHomeFragmentToProductDetailFragment) object;
      if (arguments.containsKey("productId") != that.arguments.containsKey("productId")) {
        return false;
      }
      if (getProductId() != that.getProductId()) {
        return false;
      }
      if (getActionId() != that.getActionId()) {
        return false;
      }
      return true;
    }

    @Override
    public int hashCode() {
      int result = 1;
      result = 31 * result + getProductId();
      result = 31 * result + getActionId();
      return result;
    }

    @Override
    public String toString() {
      return "ActionHomeFragmentToProductDetailFragment(actionId=" + getActionId() + "){"
          + "productId=" + getProductId()
          + "}";
    }
  }

  public static class ActionHomeFragmentToProductListFragment implements NavDirections {
    private final HashMap arguments = new HashMap();

    private ActionHomeFragmentToProductListFragment() {
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public ActionHomeFragmentToProductListFragment setCategoryId(@NonNull String categoryId) {
      if (categoryId == null) {
        throw new IllegalArgumentException("Argument \"categoryId\" is marked as non-null but was passed a null value.");
      }
      this.arguments.put("categoryId", categoryId);
      return this;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public ActionHomeFragmentToProductListFragment setCategoryName(@NonNull String categoryName) {
      if (categoryName == null) {
        throw new IllegalArgumentException("Argument \"categoryName\" is marked as non-null but was passed a null value.");
      }
      this.arguments.put("categoryName", categoryName);
      return this;
    }

    @Override
    @SuppressWarnings("unchecked")
    @NonNull
    public Bundle getArguments() {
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

    @Override
    public int getActionId() {
      return R.id.action_homeFragment_to_productListFragment;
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

    @Override
    public boolean equals(Object object) {
      if (this == object) {
          return true;
      }
      if (object == null || getClass() != object.getClass()) {
          return false;
      }
      ActionHomeFragmentToProductListFragment that = (ActionHomeFragmentToProductListFragment) object;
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
      if (getActionId() != that.getActionId()) {
        return false;
      }
      return true;
    }

    @Override
    public int hashCode() {
      int result = 1;
      result = 31 * result + (getCategoryId() != null ? getCategoryId().hashCode() : 0);
      result = 31 * result + (getCategoryName() != null ? getCategoryName().hashCode() : 0);
      result = 31 * result + getActionId();
      return result;
    }

    @Override
    public String toString() {
      return "ActionHomeFragmentToProductListFragment(actionId=" + getActionId() + "){"
          + "categoryId=" + getCategoryId()
          + ", categoryName=" + getCategoryName()
          + "}";
    }
  }
}
