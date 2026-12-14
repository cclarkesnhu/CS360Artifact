package com.CS360Project2;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class InventoryViewModel extends ViewModel {

    private final ProductRepository productRepository;

    private final MutableLiveData<List<Product>> visibleProducts = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> loadError = new MutableLiveData<>();

    private InventorySnapshot snapshot;      // null until the first load finishes
    private String query = "";
    private SortField sortField = SortField.NAME;
    private boolean ascending = true;

    public InventoryViewModel(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public LiveData<List<Product>> getVisibleProducts() { return visibleProducts; }
    public LiveData<Event<Boolean>> getLoadError() { return loadError; }

    public SortField getSortField() { return sortField; }
    public boolean isAscending() { return ascending; }

    public void load() {
        productRepository.loadInventorySnapshot(new RepositoryCallback<InventorySnapshot>() {
            @Override
            public void onSuccess(InventorySnapshot result) {
                snapshot = result;
                refresh();
            }

            @Override
            public void onError(Exception e) {
                loadError.setValue(new Event<>(true));
            }
        });
    }

    public void setQuery(String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        if (trimmed.equals(query)) return;
        query = trimmed;
        refresh();
    }

    public void setSortField(SortField field) {
        if (field == sortField) return;
        sortField = field;
        refresh();
    }

    public void toggleDirection() {
        ascending = !ascending;
        refresh();
    }

    /** Filter with the trie, resolve through the HashMap, then sort. */
    private void refresh() {
        if (snapshot == null) return;     // applied as soon as the first load arrives

        List<Product> result;
        if (query.isEmpty()) {
            result = new ArrayList<>(snapshot.getProducts());
        } else {
            List<ProductSuggestion> hits = snapshot.getTrie().search(query, Integer.MAX_VALUE);
            result = new ArrayList<>(hits.size());
            for (ProductSuggestion hit : hits) {
                Product product = snapshot.getById().get(hit.getId());
                if (product != null) result.add(product);
            }
        }

        result.sort(ProductSorter.comparator(sortField, ascending));
        visibleProducts.setValue(result);
    }
}