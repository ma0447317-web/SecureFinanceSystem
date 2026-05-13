package services;

import model.Account;

public class TransactionService {
    public void deposit(Account acc, double amount) {
        acc.setBalance(acc.getBalance() + amount);
    }

    public void withdraw(Account acc, double amount) throws Exception {
        if (amount > acc.getBalance()) {
            throw new Exception("Insufficient funds. Current balance: $" + acc.getBalance());
        }
        acc.setBalance(acc.getBalance() - amount);
    }
}