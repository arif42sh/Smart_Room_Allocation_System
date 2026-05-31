package com.bravo42.crpilot.viewmodel;

import androidx.lifecycle.ViewModel;
import com.bravo42.crpilot.repository.AuthRepository;

public class AuthViewModel extends ViewModel {
    private final AuthRepository repository;

    public AuthViewModel(AuthRepository repository) {
        this.repository = repository;
    }

    public AuthRepository getRepository() {
        return repository;
    }
}
