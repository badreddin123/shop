package com.shopease.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.shopease.app.R;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.ui.auth.LoginFragment;
import com.shopease.app.ui.cart.CartFragment;
import com.shopease.app.ui.favorites.FavoritesFragment;
import com.shopease.app.ui.home.HomeFragment;
import com.shopease.app.ui.orders.OrdersFragment;
import com.shopease.app.ui.profile.ProfileFragment;
import com.shopease.app.ui.search.SearchFragment;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements
        NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNav;
    private Toolbar toolbar;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;
    private AuthRepository authRepository;

    private static final Set<Integer> authFragments = new HashSet<Integer>() {{
        add(R.id.loginFragment);
        add(R.id.registerFragment);
        add(R.id.splashFragment);
    }};

    private static final Set<Integer> bottomNavFragments = new HashSet<Integer>() {{
        add(R.id.homeFragment);
        add(R.id.searchFragment);
        add(R.id.cartFragment);
        add(R.id.profileFragment);
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        authRepository = AuthRepository.getInstance(this);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(this);

        bottomNav = findViewById(R.id.bottomNav);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.homeFragment, R.id.searchFragment, R.id.cartFragment,
                R.id.profileFragment, R.id.favoritesFragment, R.id.ordersFragment)
                .setOpenableLayout(drawerLayout)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        setupBottomNav();
        setupDrawerToggle();

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            updateUiForDestination(destination);
        });

        if (authRepository.isLoggedIn()) {
            if (navController.getCurrentDestination() != null &&
                    navController.getCurrentDestination().getId() == R.id.splashFragment) {
                navController.navigate(R.id.action_splashFragment_to_homeFragment);
            }
        }
    }

    private void setupBottomNav() {
        NavigationUI.setupWithNavController(bottomNav, navController);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.homeFragment) {
                navController.navigate(R.id.homeFragment);
                drawerLayout.closeDrawers();
                return true;
            } else if (itemId == R.id.searchFragment) {
                navController.navigate(R.id.searchFragment);
                drawerLayout.closeDrawers();
                return true;
            } else if (itemId == R.id.cartFragment) {
                if (!authRepository.isLoggedIn()) {
                    navController.navigate(R.id.loginFragment);
                    return true;
                }
                navController.navigate(R.id.cartFragment);
                drawerLayout.closeDrawers();
                return true;
            } else if (itemId == R.id.profileFragment) {
                if (!authRepository.isLoggedIn()) {
                    navController.navigate(R.id.loginFragment);
                    return true;
                }
                navController.navigate(R.id.profileFragment);
                drawerLayout.closeDrawers();
                return true;
            }
            return false;
        });
    }

    private void setupDrawerToggle() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    private void updateUiForDestination(NavDestination destination) {
        int id = destination.getId();

        if (authFragments.contains(id)) {
            bottomNav.setVisibility(View.GONE);
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            }
        } else {
            bottomNav.setVisibility(View.VISIBLE);
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        if (bottomNavFragments.contains(id)) {
            bottomNav.setVisibility(View.VISIBLE);
        } else {
            bottomNav.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            navController.navigate(R.id.homeFragment);
        } else if (itemId == R.id.nav_favorites) {
            if (!authRepository.isLoggedIn()) {
                navController.navigate(R.id.loginFragment);
            } else {
                navController.navigate(R.id.favoritesFragment);
            }
        } else if (itemId == R.id.nav_orders) {
            if (!authRepository.isLoggedIn()) {
                navController.navigate(R.id.loginFragment);
            } else {
                navController.navigate(R.id.ordersFragment);
            }
        } else if (itemId == R.id.nav_cart) {
            if (!authRepository.isLoggedIn()) {
                navController.navigate(R.id.loginFragment);
            } else {
                navController.navigate(R.id.cartFragment);
            }
        } else if (itemId == R.id.nav_about) {
            navController.navigate(R.id.aboutFragment);
        } else if (itemId == R.id.nav_share) {
            shareApp();
        } else if (itemId == R.id.nav_settings) {
            navController.navigate(R.id.profileFragment);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out ShopEase - the best shopping app!");
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    public void updateCartBadge(int count) {
        if (bottomNav != null) {
            BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.cartFragment);
            if (count > 0) {
                badge.setVisible(true);
                badge.setNumber(count);
            } else {
                badge.setVisible(false);
            }
        }
    }
}
