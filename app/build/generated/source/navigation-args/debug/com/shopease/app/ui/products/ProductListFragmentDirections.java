package com.shopease.app.ui.products;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.navigation.NavDirections;
import com.shopease.app.R;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.HashMap;

public class ProductListFragmentDirections {
  private ProductListFragmentDirections() {
  }

  @NonNull
  public static ActionProductListFragmentToProductDetailFragment actionProductListFragmentToProductDetailFragment(
      int productId) {
    return new ActionProductListFragmentToProductDetailFragment(productId);
  }

  public static class ActionProductListFragmentToProductDetailFragment implements NavDirections {
    private final HashMap arguments = new HashMap();

    @SuppressWarnings("unchecked")
    private ActionProductListFragmentToProductDetailFragment(int productId) {
      this.arguments.put("productId", productId);
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public ActionProductListFragmentToProductDetailFragment setProductId(int productId) {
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
      return R.id.action_productListFragment_to_productDetailFragment;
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
      ActionProductListFragmentToProductDetailFragment that = (ActionProductListFragmentToProductDetailFragment) object;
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
      return "ActionProductListFragmentToProductDetailFragment(actionId=" + getActionId() + "){"
          + "productId=" + getProductId()
          + "}";
    }
  }
}
