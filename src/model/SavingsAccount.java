package model;

public class SavingsAccount extends Account {
    public SavingsAccount(String accountNumber, String fullName) {
        super(accountNumber, fullName);
    }

    @Override
    public String toString() {
        return String.format("Savings Account [%s] | Holder: %s", 
                             getAccountNumber(), getFullName());
    }
}