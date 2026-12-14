package com.CS360Project2;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Locale;

public class AddProductViewModel extends ViewModel {

    public enum Status {
        SUCCESS, EMPTY_FIELDS, INVALID_ID, TEXT_TOO_LONG, INVALID_QUANTITY, DUPLICATE_ID, ERROR
    }

    private final ProductRepository productRepository;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Status>> result = new MutableLiveData<>();
    private long currentUserId = -1;

    public AddProductViewModel(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<Event<Status>> getResult() { return result; }

    public void setCurrentUserId(long userId) {
        this.currentUserId = userId;
    }

    public void addProduct(String rawId, String rawName, String rawVendor, String rawQuantity) {
        if (Boolean.TRUE.equals(loading.getValue())) return;

        String id = rawId == null ? "" : rawId.trim().toUpperCase(Locale.ROOT);
        String name = rawName == null ? "" : rawName.trim();
        String vendor = rawVendor == null ? "" : rawVendor.trim();
        String quantityText = rawQuantity == null ? "" : rawQuantity.trim();

        if (id.isEmpty() || name.isEmpty() || vendor.isEmpty() || quantityText.isEmpty()) {
            post(Status.EMPTY_FIELDS);
            return;
        }
        if (!Validator.isValidProductId(id)) {
            post(Status.INVALID_ID);
            return;
        }
        if (!Validator.isValidText(name, Validator.MAX_TEXT_LENGTH)
                || !Validator.isValidText(vendor, Validator.MAX_TEXT_LENGTH)) {
            post(Status.TEXT_TOO_LONG);
            return;
        }
        Integer quantity = Validator.parseQuantity(quantityText);
        if (quantity == null) {
            post(Status.INVALID_QUANTITY);
            return;
        }

        loading.setValue(true);
        productRepository.addProduct(id, name, vendor, quantity, currentUserId,
                new RepositoryCallback<DatabaseHelper.AddProductResult>() {
                    @Override
                    public void onSuccess(DatabaseHelper.AddProductResult outcome) {
                        loading.setValue(false);
                        post(outcome == DatabaseHelper.AddProductResult.ADDED
                                ? Status.SUCCESS : Status.DUPLICATE_ID);
                    }

                    @Override
                    public void onError(Exception e) {
                        loading.setValue(false);
                        post(Status.ERROR);
                    }
                });
    }

    private void post(Status status) {
        result.setValue(new Event<>(status));
    }
}