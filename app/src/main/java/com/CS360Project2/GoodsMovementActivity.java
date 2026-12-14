package com.CS360Project2;

import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

public class GoodsMovementActivity extends BaseAuthActivity {

    private GoodsMovementViewModel viewModel;
    private EditText editProductId, editQuantity;
    private TextView tvProductInfo;

    private ProductSuggestionAdapter suggestionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goods_movement);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(GoodsMovementViewModel.class);
        viewModel.setCurrentUserId(session.getUserId());

        editProductId = findViewById(R.id.editProductId);
        editQuantity = findViewById(R.id.editQuantity);
        tvProductInfo = findViewById(R.id.tvProductInfo);
        Button btnCheckId = findViewById(R.id.btnCheckId);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnSubtract = findViewById(R.id.btnSubtract);
        Button btnSetQuantity = findViewById(R.id.btnSetQuantity);

        // Name search (trie-backed autocomplete)
        AutoCompleteTextView autoProductName = findViewById(R.id.autoProductName);
        suggestionAdapter = new ProductSuggestionAdapter(this);
        autoProductName.setAdapter(suggestionAdapter);

        // Hand the trie to the adapter once the ViewModel has built it
        viewModel.getNameIndex().observe(this, suggestionAdapter::setTrie);

        // Picking a suggestion fills the ID field and runs the same check as the button
        autoProductName.setOnItemClickListener((parent, view, position, rowId) -> {
            ProductSuggestion picked = suggestionAdapter.getItem(position);
            editProductId.setText(picked.getId());
            viewModel.checkProduct(picked.getId());

            InputMethodManager imm = getSystemService(InputMethodManager.class);
            imm.hideSoftInputFromWindow(autoProductName.getWindowToken(), 0);
        });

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