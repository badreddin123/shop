package com.shopease.app.ui.products;

import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.shopease.app.R;

public class ProductDetailFragmentDirections {
  private ProductDetailFragmentDirections() {
  }

  @NonNull
  public static NavDirections actionProductDetailFragmentToCartFragment() {
    return new ActionOnlyNavDirections(R.id.action_productDetailFragment_to_cartFragment);
  }
}
