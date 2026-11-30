package com.CS360Project2;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GoodsMovementActivity extends AppCompatActivity {

    EditText editProductId, editQuantity;
    TextView tvProductInfo;
    Button btnCheckId, btnAdd, btnSubtract, btnSetQuantity;

    DatabaseHelper db;
    SessionManager session;
    String selectedProductId = null;
    String selectedName, selectedVendor;
    int selectedQuantity = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goods_movement);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        editProductId = findViewById(R.id.editProductId);
        editQuantity = findViewById(R.id.editQuantity);
        tvProductInfo = findViewById(R.id.tvProductInfo);
        btnCheckId = findViewById(R.id.btnCheckId);
        btnAdd = findViewById(R.id.btnAdd);
        btnSubtract = findViewById(R.id.btnSubtract);
        btnSetQuantity = findViewById(R.id.btnSetQuantity);

        // ==========================
        // CHECK PRODUCT ID
        // ==========================
        btnCheckId.setOnClickListener(v -> {

            String id = editProductId.getText().toString().trim();

            if (id.isEmpty()) {
                Toast.makeText(this, "Enter Product ID", Toast.LENGTH_SHORT).show();
                return;
            }

            try (Cursor cursor = db.getProductById(id)) {
                if (cursor.moveToFirst()) {
                    selectedProductId = cursor.getString(0);
                    selectedName = cursor.getString(1);
                    selectedVendor = cursor.getString(2);
                    selectedQuantity = cursor.getInt(3);

                    updateProductInfo();
                } else {
                    selectedProductId = null;
                    tvProductInfo.setText("");
                    Toast.makeText(this, "Product ID not found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // ==========================
        // ADD 1
        // ==========================
        btnAdd.setOnClickListener(v -> {
            if (!checkProductSelected()) return;
            applyChange(selectedQuantity + 1, "ADD");
        });

        // ==========================
        // SUBTRACT 1
        // ==========================
        btnSubtract.setOnClickListener(v -> {
            if (!checkProductSelected()) return;
            if (selectedQuantity > 0) applyChange(selectedQuantity - 1, "SUBTRACT");
        });

        // ==========================
        // SET NEW QUANTITY
        // ==========================
        btnSetQuantity.setOnClickListener(v -> {
            if (!checkProductSelected()) return;

            String qtyStr = editQuantity.getText().toString().trim();
            if (qtyStr.isEmpty()) {
                Toast.makeText(this, "Enter quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            int newQty;
            try {
                newQty = Integer.parseInt(qtyStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Quantity is too large", Toast.LENGTH_SHORT).show();
                return;
            }

            if (applyChange(newQty, "SET")) editQuantity.setText("");
        });
    }

    // ==========================
    // HELPER METHODS
    // ==========================
    private boolean checkProductSelected() {
        if (selectedProductId == null) {
            Toast.makeText(this, "Check a valid Product ID first", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void updateProductInfo() {
        tvProductInfo.setText(
                "Name: " + selectedName +
                        "\nVendor: " + selectedVendor +
                        "\nCurrent Qty: " + selectedQuantity
        );
    }

    private boolean applyChange(int newQty, String type) {
        if (db.applyMovement(selectedProductId, newQty, session.getUserId(), type)) {
            selectedQuantity = newQty;
            updateProductInfo();
            return true;
        }
        Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        return false;
    }
}