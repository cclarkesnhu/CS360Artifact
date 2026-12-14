package com.CS360Project2;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public class ViewModelFactory implements ViewModelProvider.Factory {

    private final Application application;

    public ViewModelFactory(Application application) {
        this.application = application;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        DatabaseHelper db = DatabaseHelper.getInstance(application);
        AppExecutors executors = AppExecutors.getInstance();

        UserRepository users = new UserRepository(db, executors);
        ProductRepository products = new ProductRepository(db, executors);
        MovementRepository movements = new MovementRepository(db, executors);

        if (modelClass.isAssignableFrom(LoginViewModel.class)) {
            return modelClass.cast(new LoginViewModel(users, products));
        }
        if (modelClass.isAssignableFrom(InventoryViewModel.class)) {
            return modelClass.cast(new InventoryViewModel(products));
        }
        if (modelClass.isAssignableFrom(GoodsMovementViewModel.class)) {
            return modelClass.cast(new GoodsMovementViewModel(products, movements));
        }
        if (modelClass.isAssignableFrom(MovementHistoryViewModel.class)) {
            return modelClass.cast(new MovementHistoryViewModel(movements));
        }
        if (modelClass.isAssignableFrom(RegisterViewModel.class)) {
            return modelClass.cast(new RegisterViewModel(users));
        }
        if (modelClass.isAssignableFrom(ReorderViewModel.class)) {
            return modelClass.cast(new ReorderViewModel(products));
        }
        if (modelClass.isAssignableFrom(AddProductViewModel.class)) {
            return modelClass.cast(new AddProductViewModel(products));
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}