package com.CS360Project2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class GoodsMovementActivity extends BaseAuthActivity {

    private GoodsMovementViewModel viewModel;
    private EditText editProductId, editQuantity;
    private TextView tvProductInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goods_movement);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(GoodsMovementViewModel.class);
        viewModel.setCurrentUserId(new SessionManager(this).getUserId());

        editProductId = findViewById(R.id.editProductId);
        editQuantity = findViewById(R.id.editQuantity);
        tvProductInfo = findViewById(R.id.tvProductInfo);
        Button btnCheckId = findViewById(R.id.btnCheckId);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnSubtract = findViewById(R.id.btnSubtract);
        Button btnSetQuantity = findViewById(R.id.btnSetQuantity);

        // State: survives rotation because LiveData re-delivers the latest value
        viewModel.getSelectedProduct().observe(this, product ->
                tvProductInfo.setText(product == null ? "" : getString(R.string.product_info,
                        product.getName(), product.getVendor(), product.getQuantity())));

        // One-shot events
        viewModel.getMessage().observe(this, event -> {
            Integer messageRes = event.getContentIfNotHandled();
            if (messageRes != null) {
                Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getClearQuantityInput().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) editQuantity.setText("");
        });

        viewModel.getLowStockAlert().observe(this, event -> {
            Product product = event.getContentIfNotHandled();
            if (product != null) NotificationHelper.showLowStock(this, product);
        });

        btnCheckId.setOnClickListener(v ->
                viewModel.checkProduct(editProductId.getText().toString()));
        btnAdd.setOnClickListener(v -> viewModel.addOne());
        btnSubtract.setOnClickListener(v -> viewModel.subtractOne());
        btnSetQuantity.setOnClickListener(v ->
                viewModel.setQuantity(editQuantity.getText().toString()));
    }
}