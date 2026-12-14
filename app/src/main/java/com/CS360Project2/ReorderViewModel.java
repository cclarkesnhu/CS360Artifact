package com.CS360Project2;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

public class ReorderViewModel extends ViewModel {

    private final ProductRepository productRepository;

    private final MutableLiveData<List<Product>> items = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> loadError = new MutableLiveData<>();

    public ReorderViewModel(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public LiveData<List<Product>> getItems() { return items; }
    public LiveData<Event<Boolean>> getLoadError() { return loadError; }

    public void load() {
        productRepository.getReorderList(ReorderPlanner.DEFAULT_LIMIT,
                new RepositoryCallback<List<Product>>() {
                    @Override
                    public void onSuccess(List<Product> result) {
                        items.setValue(result);
                    }

                    @Override
                    public void onError(Exception e) {
                        loadError.setValue(new Event<>(true));
                    }
                });
    }
}