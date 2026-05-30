package com.shopease.app.ui.search;

import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.data.model.Product;
import com.shopease.app.ui.products.ProductListAdapter;
import com.shopease.app.utils.PreferencesManager;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.ProductViewModel;

import java.util.Arrays;
import java.util.List;

public class SearchFragment extends Fragment {

    private ProductViewModel productViewModel;
    private NavController navController;
    private PreferencesManager prefs;

    private TextInputEditText searchInput;
    private RecyclerView searchResultsRecycler;
    private View recentSearchesContainer, emptyState;
    private ChipGroup recentChipGroup, popularChipGroup;
    private ProductListAdapter searchAdapter;

    private Handler searchHandler = new Handler();
    private Runnable searchRunnable;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        navController = Navigation.findNavController(view);
        prefs = PreferencesManager.getInstance(requireContext());

        initViews(view);
        setupRecyclerView();
        setupSearchInput();
        setupPopularSearches();
        loadRecentSearches();
        observeViewModel();
    }

    private void initViews(View view) {
        searchInput = view.findViewById(R.id.searchInput);
        searchResultsRecycler = view.findViewById(R.id.searchResultsRecycler);
        recentSearchesContainer = view.findViewById(R.id.recentSearchesContainer);
        emptyState = view.findViewById(R.id.emptyState);
        recentChipGroup = view.findViewById(R.id.recentChipGroup);
        popularChipGroup = view.findViewById(R.id.popularChipGroup);
    }

    private void setupRecyclerView() {
        searchAdapter = new ProductListAdapter(product -> {
            Bundle args = new Bundle();
            args.putInt("productId", product.getId());
            navController.navigate(R.id.action_searchFragment_to_productDetailFragment, args);
        });
        searchResultsRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        searchResultsRecycler.setAdapter(searchAdapter);
    }

    private void setupSearchInput() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                searchRunnable = () -> {
                    String query = s.toString().trim();
                    if (!query.isEmpty()) {
                        prefs.saveSearchQuery(query);
                        productViewModel.searchProducts(query);
                        showResultsView();
                    } else {
                        showRecentView();
                    }
                };
                searchHandler.postDelayed(searchRunnable, 500);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupPopularSearches() {
        List<String> popular = Arrays.asList("Electronics", "Fashion", "Jewelery", "Shoes", "Accessories");
        for (String term : popular) {
            Chip chip = new Chip(requireContext());
            chip.setText(term);
            chip.setClickable(true);
            chip.setCheckable(false);
            chip.setOnClickListener(v -> {
                searchInput.setText(term);
                searchInput.setSelection(term.length());
            });
            popularChipGroup.addView(chip);
        }
    }

    private void loadRecentSearches() {
        recentChipGroup.removeAllViews();
        String[] recent = prefs.getRecentSearches();
        if (recent.length == 0) {
            recentSearchesContainer.findViewById(R.id.recentTitle).setVisibility(View.GONE);
            recentChipGroup.setVisibility(View.GONE);
            return;
        }
        recentSearchesContainer.findViewById(R.id.recentTitle).setVisibility(View.VISIBLE);
        recentChipGroup.setVisibility(View.VISIBLE);

        for (String term : recent) {
            Chip chip = new Chip(requireContext());
            chip.setText(term);
            chip.setCloseIconVisible(true);
            chip.setOnClickListener(v -> {
                searchInput.setText(term);
                searchInput.setSelection(term.length());
            });
            chip.setOnCloseIconClickListener(v -> {
                recentChipGroup.removeView(chip);
            });
            recentChipGroup.addView(chip);
        }
    }

    private void showResultsView() {
        searchResultsRecycler.setVisibility(View.VISIBLE);
        recentSearchesContainer.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
    }

    private void showRecentView() {
        searchResultsRecycler.setVisibility(View.GONE);
        recentSearchesContainer.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);
        loadRecentSearches();
    }

    private void observeViewModel() {
        productViewModel.getSearchResults().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                if (resource.data.isEmpty()) {
                    searchResultsRecycler.setVisibility(View.GONE);
                    emptyState.setVisibility(View.VISIBLE);
                    recentSearchesContainer.setVisibility(View.GONE);
                } else {
                    searchResultsRecycler.setVisibility(View.VISIBLE);
                    emptyState.setVisibility(View.GONE);
                    recentSearchesContainer.setVisibility(View.GONE);
                    searchAdapter.submitList(resource.data);
                }
            }
        });
    }
}
