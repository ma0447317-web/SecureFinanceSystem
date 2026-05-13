package services;

import java.util.HashMap;
import java.util.Map;

import security.PasswordHasher;

public class AuthenticationService {
    private Map<String, String> userStorage = new HashMap<>();

    public void register(String username, String password) {
        String hashedPassword = PasswordHasher.hashPassword(password);
        userStorage.put(username, hashedPassword);
        System.out.println("User registered successfully!");
    }
}