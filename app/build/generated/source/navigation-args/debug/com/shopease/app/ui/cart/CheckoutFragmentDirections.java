package com.shopease.app.ui.cart;

import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.shopease.app.R;

public class CheckoutFragmentDirections {
  private CheckoutFragmentDirections() {
  }

  @NonNull
  public static NavDirections actionCheckoutFragmentToOrderSuccessFragment() {
    return new ActionOnlyNavDirections(R.id.action_checkoutFragment_to_orderSuccessFragment);
  }
}
