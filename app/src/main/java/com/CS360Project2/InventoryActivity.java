package com.CS360Project2;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;

public class InventoryActivity extends BaseAuthActivity {

    private InventoryViewModel viewModel;
    private InventoryAdapter adapter;
    private Button btnDirection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(InventoryViewModel.class);

        EditText searchBox = findViewById(R.id.inventorySearch);
        ChipGroup chipGroup = findViewById(R.id.chipGroupSort);
        btnDirection = findViewById(R.id.btnSortDirection);
        TextView tvEmpty = findViewById(R.id.tvEmptyInventory);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Start the controls from the ViewModel's state so they match after rotation
        chipGroup.check(chipForField(viewModel.getSortField()));
        updateDirectionButton();

        viewModel.getVisibleProducts().observe(this, products -> {
            adapter.setProductList(products);

            boolean searching = !searchBox.getText().toString().trim().isEmpty();
            tvEmpty.setText(searching ? R.string.no_matches : R.string.no_products);
            tvEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getLoadError().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) {
                Toast.makeText(this, R.string.inventory_load_error, Toast.LENGTH_SHORT).show();
            }
        });

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setQuery(s.toString());
            }
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                viewModel.setSortField(fieldForChip(checkedIds.get(0)));
            }
        });

        btnDirection.setOnClickListener(v -> {
            viewModel.toggleDirection();
            updateDirectionButton();
        });
    }

    // Reload when returning from Goods Movement or Add Product; search and sort are kept
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load();
    }

    private void updateDirectionButton() {
        btnDirection.setText(viewModel.isAscending()
                ? R.string.sort_ascending : R.string.sort_descending);
    }

    private SortField fieldForChip(int chipId) {
        if (chipId == R.id.chipSortVendor) return SortField.VENDOR;
        if (chipId == R.id.chipSortCode) return SortField.PRODUCT_CODE;
        return SortField.NAME;
    }

    private int chipForField(SortField field) {
        switch (field) {
            case VENDOR: return R.id.chipSortVendor;
            case PRODUCT_CODE: return R.id.chipSortCode;
            default: return R.id.chipSortName;
        }
    }
}