package com.CS360Project2;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ReorderActivity extends BaseAuthActivity {

    private ReorderViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reorder);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(ReorderViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.reorderRecyclerView);
        TextView tvEmpty = findViewById(R.id.tvEmptyReorder);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        InventoryAdapter adapter = new InventoryAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        viewModel.getItems().observe(this, products -> {
            adapter.setProductList(products);
            tvEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getLoadError().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) {
                Toast.makeText(this, R.string.reorder_load_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load();
    }
}