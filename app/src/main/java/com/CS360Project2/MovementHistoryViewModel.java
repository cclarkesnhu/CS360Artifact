package com.CS360Project2;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

public class MovementHistoryViewModel extends ViewModel {

    private final MovementRepository movementRepository;

    private final MutableLiveData<List<MovementRecord>> records = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> loadError = new MutableLiveData<>();

    public MovementHistoryViewModel(MovementRepository movementRepository) {
        this.movementRepository = movementRepository;
    }

    public LiveData<List<MovementRecord>> getRecords() { return records; }
    public LiveData<Event<Boolean>> getLoadError() { return loadError; }

    /** Pass null for all products. */
    public void load(String productId) {
        movementRepository.getHistory(productId, new RepositoryCallback<List<MovementRecord>>() {
            @Override
            public void onSuccess(List<MovementRecord> result) {
                records.setValue(result);
            }

            @Override
            public void onError(Exception e) {
                loadError.setValue(new Event<>(true));
            }
        });
    }
}