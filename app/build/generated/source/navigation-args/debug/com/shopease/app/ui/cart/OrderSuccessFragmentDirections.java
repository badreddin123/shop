package com.shopease.app.ui.cart;

import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.shopease.app.R;

public class OrderSuccessFragmentDirections {
  private OrderSuccessFragmentDirections() {
  }

  @NonNull
  public static NavDirections actionOrderSuccessFragmentToHomeFragment() {
    return new ActionOnlyNavDirections(R.id.action_orderSuccessFragment_to_homeFragment);
  }

  @NonNull
  public static NavDirections actionOrderSuccessFragmentToOrdersFragment() {
    return new ActionOnlyNavDirections(R.id.action_orderSuccessFragment_to_ordersFragment);
  }
}
