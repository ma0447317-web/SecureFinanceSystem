package services;

import model.*;
import java.util.*;

public class AccountService {
    private Map<String, Account> accounts = new HashMap<>();

    public void createAccount(String userId, String accNum, String name, String email) {
        Account newAcc = new SavingsAccount(accNum, name);
        accounts.put(userId, newAcc);
    }

    public Account getAccount(String userId) {
        return accounts.get(userId);
    }
}