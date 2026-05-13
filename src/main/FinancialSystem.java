package main;

import services.*;
import model.*;
import utils.*;
import security.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class FinancialSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static AccountService accountService = new AccountService();
    private static TransactionService transService = new TransactionService();
    private static LoanService loanService = new LoanService();
    
    // User storage for RBAC and Lockout
    private static Map<String, User> users = new HashMap<>();
    private static User currentUser = null;

    public static void main(String[] args) {
        setupInitialData(); // Load files and set up admin
        
        System.out.println("=== BAHRIA UNIVERSITY SECURE BANKING SYSTEM ===");
        
        if (!loginProcess()) return;

        boolean running = true;
        while (running) {
            if (currentUser.getRole().equals("ADMIN")) {
                running = adminMenu();
            } else {
                running = customerMenu();
            }
        }
    }

    private static boolean loginProcess() {
        while (true) {
            System.out.print("\nUsername: ");
            String username = scanner.nextLine();
            User user = users.get(username);

            if (user != null && user.isLocked()) {
                System.out.println("❌ Account Locked! Too many failed attempts.");
                return false;
            }

            System.out.print("Password: ");
            String pass = scanner.nextLine();
            String hashedInput = PasswordHasher.hashPassword(pass);

            if (user != null && user.getPassword().equals(hashedInput)) {
                currentUser = user;
                user.resetAttempts();
                System.out.println("✔ Login Successful. Welcome, " + user.getFullName());
                return true;
            } else {
                if (user != null) user.incrementFailedAttempts();
                System.out.println("❌ Invalid credentials. (Attempt " + 
                                   (user != null ? "tracked" : "invalid") + ")");
                System.out.print("Try again? (y/n): ");
                if (!scanner.nextLine().equalsIgnoreCase("y")) return false;
            }
        }
    }

    private static boolean customerMenu() {
        showCustomerMenu();
        int choice = getSafeInt("Selection: ");
        Account acc = accountService.getAccount(currentUser.getUsername());

        switch (choice) {
            case 1: // Open Account
                if (acc == null) {
                    String accNum = AccountNumberGenerator.generate();
                    accountService.createAccount(currentUser.getUsername(), accNum, currentUser.getFullName(), "n/a");
                    FileHandler.saveActivity("NEW_ACC:" + currentUser.getUsername() + ":" + accNum + ":" + currentUser.getFullName());
                    System.out.println("✔ Account opened: " + accNum);
                } else System.out.println("❌ You already have an account.");
                break;

            case 2: // Balance Report
                if (acc != null) printReport(currentUser.getUsername(), acc);
                else System.out.println("❌ No account found.");
                break;

            case 3: // Deposit
                if (acc != null) {
                    double amt = getSafeDouble("Amount: ");
                    transService.deposit(acc, amt);
                    acc.addTransaction("DEPOSIT", amt);
                    FileHandler.saveActivity("TRANS:" + currentUser.getUsername() + ":DEP:" + amt);
                }
                break;

            case 4: // Fund Transfer (Module 3)
                if (acc != null) {
                    System.out.print("Target Username: ");
                    String target = scanner.nextLine();
                    Account toAcc = accountService.getAccount(target);
                    double tAmt = getSafeDouble("Transfer Amount: ");
                    if (toAcc != null && acc.getBalance() >= tAmt) {
                        acc.setBalance(acc.getBalance() - tAmt);
                        toAcc.setBalance(toAcc.getBalance() + tAmt);
                        acc.addTransaction("TRF TO " + target, tAmt);
                        toAcc.addTransaction("TRF FROM " + currentUser.getUsername(), tAmt);
                        System.out.println("✔ Transfer Complete.");
                    } else System.out.println("❌ Transfer Failed.");
                }
                break;

            case 5: // Loan EMI (Module 4)
                if (acc != null) {
                    double p = getSafeDouble("Loan Amount: ");
                    double r = 10.5; // Example Annual Rate
                    int t = getSafeInt("Duration (Months): ");
                    double emi = loanService.calculateEMI(p, r, t);
                    System.out.printf("Calculated Monthly EMI: $%.2f\n", emi);
                }
                break;

            case 6: // Mini Statement (Module 6)
                if (acc != null) showMiniStatement(acc);
                break;

            case 7: return false; // Logout
        }
        return true;
    }

    private static boolean adminMenu() {
        System.out.println("\n--- ADMIN DASHBOARD ---");
        System.out.println("1. View Flagged Transactions");
        System.out.println("2. System Summary");
        System.out.println("3. Logout");
        int choice = getSafeInt("Selection: ");
        if (choice == 2) {
            System.out.println("Total Registered Users: " + users.size());
        }
        return choice != 3;
    }

    private static void showCustomerMenu() {
        System.out.println("\n--- BANKING MENU ---");
        System.out.println("1. Open Account");
        System.out.println("2. Official Statement");
        System.out.println("3. Deposit");
        System.out.println("4. Fund Transfer");
        System.out.println("5. Loan EMI Calculator");
        System.out.println("6. Mini Statement (Last 5)");
        System.out.println("7. Logout");
    }

    private static void showMiniStatement(Account acc) {
        List<Transaction> list = acc.getTransactions();
        int start = Math.max(0, list.size() - 5);
        System.out.println("\n--- MINI STATEMENT ---");
        for (int i = start; i < list.size(); i++) {
            System.out.println(list.get(i));
        }
    }

    private static void setupInitialData() {
        // Create Default Admin
        users.put("admin", new User("admin", PasswordHasher.hashPassword("admin123"), "System Admin", "ADMIN"));
        
        // Create Default Customer for testing
        users.put("hafsa", new User("hafsa", PasswordHasher.hashPassword("pass123"), "Hafsa", "CUSTOMER"));

        loadSystemData();
    }

    private static void loadSystemData() {
        List<String> logs = FileHandler.loadAllActivities();
        for (String log : logs) {
            String[] p = log.split(":");
            try {
                if (p[0].equals("NEW_ACC")) {
                    accountService.createAccount(p[1], p[2], p[3], "n/a");
                } else if (p[0].equals("TRANS")) {
                    Account a = accountService.getAccount(p[1]);
                    if (a != null) {
                        double val = Double.parseDouble(p[3]);
                        if (p[2].equals("DEP")) a.setBalance(a.getBalance() + val);
                        if (p[2].equals("WITH")) a.setBalance(a.getBalance() - val);
                        a.addTransaction(p[2], val);
                    }
                }
            } catch (Exception e) {}
        }
    }

    private static void printReport(String user, Account acc) {
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        System.out.println("\n====================================================");
        System.out.println("             OFFICIAL BANK STATEMENT                ");
        System.out.println("====================================================");
        System.out.printf(" DATE: %-20s | STATUS: %s\n", date, acc.getStatus());
        System.out.println("----------------------------------------------------");
        System.out.printf(" HOLDER: %-20s | USER ID: %s\n", acc.getFullName().toUpperCase(), user.toUpperCase());
        System.out.printf(" ACC #:  %-20s | TYPE:    SAVINGS\n", acc.getMaskedAccountNumber());
        System.out.println("----------------------------------------------------");
        System.out.printf(" CURRENT BALANCE:    $%-15.2f\n", acc.getBalance());
        System.out.println("====================================================\n");
    }

    private static int getSafeInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int val = scanner.nextInt();
                scanner.nextLine();
                return val;
            } catch (Exception e) {
                System.out.println("Invalid input.");
                scanner.nextLine();
            }
        }
    }

    private static double getSafeDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double val = scanner.nextDouble();
                scanner.nextLine();
                if (val <= 0) throw new Exception();
                return val;
            } catch (Exception e) {
                System.out.println("Invalid amount.");
                scanner.nextLine();
            }
        }
    }
}