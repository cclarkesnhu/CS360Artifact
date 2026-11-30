package com.CS360Project2;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MovementHistoryActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "product_id";

    RecyclerView recyclerView;
    TextView tvEmpty;
    MovementAdapter adapter;
    DatabaseHelper db;
    String productIdFilter;   // null = show all products

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movement_history);

        db = new DatabaseHelper(this);
        productIdFilter = getIntent().getStringExtra(EXTRA_PRODUCT_ID);

        recyclerView = findViewById(R.id.historyRecyclerView);
        tvEmpty = findViewById(R.id.tvEmptyHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MovementAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<MovementRecord> records = loadHistory();
        adapter.setRecords(records);
        tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<MovementRecord> loadHistory() {
        List<MovementRecord> records = new ArrayList<>();

        // Column order comes from DatabaseHelper.getMovementHistory():
        // 0 timestamp, 1 product name, 2 type, 3 delta, 4 oldQty, 5 newQty, 6 username
        try (Cursor c = db.getMovementHistory(productIdFilter)) {
            while (c.moveToNext()) {
                records.add(new MovementRecord(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getInt(3),
                        c.getInt(4),
                        c.getInt(5),
                        c.isNull(6) ? null : c.getString(6)));
            }
        }
        return records;
    }
}