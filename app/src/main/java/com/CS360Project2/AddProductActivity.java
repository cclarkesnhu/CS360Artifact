package com.CS360Project2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

public class AddProductActivity extends BaseAuthActivity {

    private AddProductViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(AddProductViewModel.class);
        viewModel.setCurrentUserId(session.getUserId());

        EditText editId = findViewById(R.id.addProductId);
        EditText editName = findViewById(R.id.addProductName);
        EditText editVendor = findViewById(R.id.addProductVendor);
        EditText editQuantity = findViewById(R.id.addProductQuantity);
        Button btnSubmit = findViewById(R.id.btnAddProductSubmit);

        viewModel.isLoading().observe(this, loading -> btnSubmit.setEnabled(!loading));

        viewModel.getResult().observe(this, event -> {
            AddProductViewModel.Status status = event.getContentIfNotHandled();
            if (status != null) handleResult(status);
        });

        btnSubmit.setOnClickListener(v -> viewModel.addProduct(
                editId.getText().toString(),
                editName.getText().toString(),
                editVendor.getText().toString(),
                editQuantity.getText().toString()));
    }

    private void handleResult(AddProductViewModel.Status status) {
        switch (status) {
            case SUCCESS:
                toast(getString(R.string.add_success));
                finish();   // back to the menu
                break;
            case EMPTY_FIELDS:
                toast(getString(R.string.add_fill_fields));
                break;
            case INVALID_ID:
                toast(getString(R.string.add_invalid_id));
                break;
            case TEXT_TOO_LONG:
                toast(getString(R.string.add_text_too_long, Validator.MAX_TEXT_LENGTH));
                break;
            case INVALID_QUANTITY:
                toast(getString(R.string.invalid_quantity));
                break;
            case DUPLICATE_ID:
                toast(getString(R.string.add_duplicate_id));
                break;
            case ERROR:
                toast(getString(R.string.generic_error));
                break;
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}