package com.CS360Project2;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

public class MainMenuActivity extends BaseAuthActivity {

    private Button btnGoodsMovement, btnInventoryList, btnMovementHistory, btnLogout, btnReorder, btnAddProduct;

    // Must be registered as a field (before the activity is STARTED), not inside onCreate
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        // Ask for notification permission once, if we don't have it yet
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        btnGoodsMovement = findViewById(R.id.btnGoodsMovement);
        btnInventoryList = findViewById(R.id.btnInventoryList);
        btnMovementHistory = findViewById(R.id.btnMovementHistory);
        btnLogout = findViewById(R.id.btnLogout);
        btnReorder = findViewById(R.id.btnReorder);
        btnAddProduct = findViewById(R.id.btnAddProduct);

        // Open Goods Movement screen
        btnGoodsMovement.setOnClickListener(v ->
                startActivity(new Intent(this, GoodsMovementActivity.class)));

        // Open Inventory screen
        btnInventoryList.setOnClickListener(v ->
                startActivity(new Intent(this, InventoryActivity.class)));

        // Open Movement History screen
        btnMovementHistory.setOnClickListener(v ->
                startActivity(new Intent(this, MovementHistoryActivity.class)));
        // Open Reorder Menu with a Hash
        btnReorder.setOnClickListener(v ->
                startActivity(new Intent(this, ReorderActivity.class)));
        // Opens Add Product screen
        btnAddProduct.setOnClickListener(v ->
                startActivity(new Intent(this, AddProductActivity.class)));

        // Log out (clears the session and returns to the login screen)
        btnLogout.setOnClickListener(v -> logout());
    }
}