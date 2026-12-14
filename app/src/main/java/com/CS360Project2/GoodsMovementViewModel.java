package com.CS360Project2;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import android.util.Log;
import java.util.Locale;

public class GoodsMovementViewModel extends ViewModel {

    private static final String TYPE_ADD = "ADD";
    private static final String TYPE_SUBTRACT = "SUBTRACT";
    private static final String TYPE_SET = "SET";

    private final ProductRepository productRepository;
    private final MovementRepository movementRepository;

    private final MutableLiveData<Product> selectedProduct = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> clearQuantityInput = new MutableLiveData<>();
    private final MutableLiveData<Event<Product>> lowStockAlert = new MutableLiveData<>();

    private long currentUserId = -1;
    private boolean busy = false;

    public GoodsMovementViewModel(ProductRepository productRepository,
                                  MovementRepository movementRepository) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        loadNameIndex();
    }

    public LiveData<Product> getSelectedProduct() { return selectedProduct; }
    public LiveData<Event<Integer>> getMessage() { return message; }
    public LiveData<Event<Boolean>> getClearQuantityInput() { return clearQuantityInput; }
    public LiveData<Event<Product>> getLowStockAlert() { return lowStockAlert; }

    private final MutableLiveData<ProductNameTrie> nameIndex = new MutableLiveData<>();

    public LiveData<ProductNameTrie> getNameIndex() { return nameIndex; }

    public void setCurrentUserId(long userId) {
        this.currentUserId = userId;
    }

    public void checkProduct(String rawId) {
        String id = rawId == null ? "" : rawId.trim().toUpperCase(Locale.ROOT);
        if (id.isEmpty()) {
            showMessage(R.string.enter_product_id);
            return;
        }

        productRepository.findById(id, new RepositoryCallback<Product>() {
            @Override
            public void onSuccess(Product product) {
                selectedProduct.setValue(product);          // null clears the display
                if (product == null) showMessage(R.string.product_not_found);
            }

            @Override
            public void onError(Exception e) {
                showMessage(R.string.generic_error);
            }
        });
    }

    public void addOne() {
        Product p = requireSelected();
        if (p != null) applyChange(p, p.getQuantity() + 1, TYPE_ADD);
    }

    public void subtractOne() {
        Product p = requireSelected();
        if (p == null) return;
        if (p.getQuantity() == 0) {
            showMessage(R.string.quantity_already_zero);
            return;
        }
        applyChange(p, p.getQuantity() - 1, TYPE_SUBTRACT);
    }

    public void setQuantity(String raw) {
        Product p = requireSelected();
        if (p == null) return;

        if (raw == null || raw.trim().isEmpty()) {
            showMessage(R.string.enter_quantity);
            return;
        }
        Integer quantity = Validator.parseQuantity(raw);
        if (quantity == null) {
            showMessage(R.string.invalid_quantity);
            return;
        }
        applyChange(p, quantity, TYPE_SET);
    }

    private Product requireSelected() {
        Product p = selectedProduct.getValue();
        if (p == null) showMessage(R.string.check_product_first);
        return p;
    }

    private void applyChange(Product current, int newQty, String type) {
        if (busy) return;       // ignore taps while a change is in flight
        busy = true;

        movementRepository.applyMovement(current.getId(), newQty, currentUserId, type,
                new RepositoryCallback<MovementResult>() {
                    @Override
                    public void onSuccess(MovementResult result) {
                        busy = false;
                        if (result == null) {
                            showMessage(R.string.update_failed);
                            return;
                        }

                        Product updated = new Product(current.getName(), current.getId(),
                                current.getVendor(), result.getNewQty());
                        selectedProduct.setValue(updated);

                        if (TYPE_SET.equals(type)) clearQuantityInput.setValue(new Event<>(true));

                        if (StockPolicy.shouldAlert(result.getOldQty(), result.getNewQty())) {
                            lowStockAlert.setValue(new Event<>(updated));
                        }
                    }

                    @Override
                    public void onError(Exception e) {
                        busy = false;
                        showMessage(R.string.update_failed);
                    }
                });
    }

    private void showMessage(int stringRes) {
        message.setValue(new Event<>(stringRes));
    }

    private void loadNameIndex() {
        productRepository.buildNameIndex(new RepositoryCallback<ProductNameTrie>() {
            @Override
            public void onSuccess(ProductNameTrie trie) {
                nameIndex.setValue(trie);
            }

            @Override
            public void onError(Exception e) {
                // Autocomplete is a convenience; entering the ID by hand still works
                Log.e("GoodsMovementVM", "Could not build name index", e);
            }
        });
    }
}