package com.shopease.app.ui.cart;

import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.shopease.app.R;

public class CartFragmentDirections {
  private CartFragmentDirections() {
  }

  @NonNull
  public static NavDirections actionCartFragmentToCheckoutFragment() {
    return new ActionOnlyNavDirections(R.id.action_cartFragment_to_checkoutFragment);
  }
}
