package com.shopease.app.ui.profile;

import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.shopease.app.R;

public class ProfileFragmentDirections {
  private ProfileFragmentDirections() {
  }

  @NonNull
  public static NavDirections actionProfileFragmentToOrdersFragment() {
    return new ActionOnlyNavDirections(R.id.action_profileFragment_to_ordersFragment);
  }

  @NonNull
  public static NavDirections actionProfileFragmentToFavoritesFragment() {
    return new ActionOnlyNavDirections(R.id.action_profileFragment_to_favoritesFragment);
  }

  @NonNull
  public static NavDirections actionProfileFragmentToLoginFragment() {
    return new ActionOnlyNavDirections(R.id.action_profileFragment_to_loginFragment);
  }

  @NonNull
  public static NavDirections actionProfileFragmentToAboutFragment() {
    return new ActionOnlyNavDirections(R.id.action_profileFragment_to_aboutFragment);
  }
}
