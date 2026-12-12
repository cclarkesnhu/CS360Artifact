package com.CS360Project2;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class InventoryActivity extends BaseAuthActivity {

    private InventoryViewModel viewModel;
    private InventoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(InventoryViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        viewModel.getProducts().observe(this, adapter::setProductList);

        viewModel.getLoadError().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) {
                Toast.makeText(this, R.string.inventory_load_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Reload when returning from Goods Movement
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadProducts();
    }
}