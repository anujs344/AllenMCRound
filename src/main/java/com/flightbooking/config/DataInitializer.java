package com.flightbooking.config;

import com.flightbooking.model.User;
import com.flightbooking.repository.InMemoryStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final InMemoryStore store;

    public DataInitializer(InMemoryStore store) {
        this.store = store;
    }

    @Override
    public void run(String... args) {
        store.putUser(new User("u1", "CUSTOMER"));
    }
}
