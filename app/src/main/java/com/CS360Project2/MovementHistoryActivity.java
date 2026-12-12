package com.CS360Project2;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MovementHistoryActivity extends BaseAuthActivity {

    public static final String EXTRA_PRODUCT_ID = "product_id";

    private MovementHistoryViewModel viewModel;
    private String productIdFilter;   // null = all products

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movement_history);

        productIdFilter = getIntent().getStringExtra(EXTRA_PRODUCT_ID);
        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(MovementHistoryViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.historyRecyclerView);
        TextView tvEmpty = findViewById(R.id.tvEmptyHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        MovementAdapter adapter = new MovementAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        viewModel.getRecords().observe(this, records -> {
            adapter.setRecords(records);
            tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getLoadError().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) {
                Toast.makeText(this, R.string.history_load_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.load(productIdFilter);
    }
}