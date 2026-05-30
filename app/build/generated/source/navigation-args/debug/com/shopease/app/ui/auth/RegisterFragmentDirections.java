package com.shopease.app.ui.auth;

import androidx.annotation.NonNull;
import androidx.navigation.ActionOnlyNavDirections;
import androidx.navigation.NavDirections;
import com.shopease.app.R;

public class RegisterFragmentDirections {
  private RegisterFragmentDirections() {
  }

  @NonNull
  public static NavDirections actionRegisterFragmentToHomeFragment() {
    return new ActionOnlyNavDirections(R.id.action_registerFragment_to_homeFragment);
  }
}
