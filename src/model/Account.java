package model;

import java.util.*;

public abstract class Account {
    private String accountNumber;
    private String fullName;
    private double balance;
    private String status = "ACTIVE"; // ACTIVE, SUSPENDED, CLOSED
    protected List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber, String fullName) {
        this.accountNumber = accountNumber;
        this.fullName = fullName;
    }

    // Module 5: Data Masking
    public String getMaskedAccountNumber() {
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }

    public void addTransaction(String type, double amount) {
        transactions.add(new Transaction(type, amount));
    }

    // Getters and Setters
    public String getAccountNumber() { return accountNumber; }
    public String getFullName() { return fullName; }
    public double getBalance() { return balance; }
    public void setBalance(double b) { this.balance = b; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public List<Transaction> getTransactions() { return transactions; }
}