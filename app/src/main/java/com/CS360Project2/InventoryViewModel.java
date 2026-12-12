package com.CS360Project2;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

public class InventoryViewModel extends ViewModel {

    private final ProductRepository productRepository;

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> loadError = new MutableLiveData<>();

    public InventoryViewModel(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public LiveData<List<Product>> getProducts() { return products; }
    public LiveData<Event<Boolean>> getLoadError() { return loadError; }

    public void loadProducts() {
        productRepository.getAllProducts(new RepositoryCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                products.setValue(result);
            }

            @Override
            public void onError(Exception e) {
                loadError.setValue(new Event<>(true));
            }
        });
    }
}