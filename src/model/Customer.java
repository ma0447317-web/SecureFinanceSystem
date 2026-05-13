package model;

import enums.Role;

public class Customer extends User {
    private String customerId;

    public Customer(String username, String password, String customerId) {
        super(username, password, Role.CUSTOMER);
        this.customerId = customerId;
    }

    public String getCustomerId() { return customerId; }
}