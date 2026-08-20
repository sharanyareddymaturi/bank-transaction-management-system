package com.bank.main;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import com.bank.dao.AccountDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.TransactionDAO;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.exception.InsufficientFundsException;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static CustomerDAO customerDAO = new CustomerDAO();
    static AccountDAO accountDAO = new AccountDAO();
    static TransactionDAO transactionDAO = new TransactionDAO();

    public static void main(String[] args) {

        boolean running = true;

        while (running) {
            System.out.println("\n===== BANK MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Customer");
            System.out.println("2. Create Account");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer");
            System.out.println("6. View Balance");
            System.out.println("7. View Transaction History");
            System.out.println("8. View All Customers");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");

            int choice = readInt();

            switch (choice) {
                case 1 -> addCustomer();
                case 2 -> createAccount();
                case 3 -> deposit();
                case 4 -> withdraw();
                case 5 -> transfer();
                case 6 -> viewBalance();
                case 7 -> viewHistory();
                case 8 -> viewAllCustomers();
                case 9 -> {
                    running = false;
                    System.out.println("Thank you for using Bank Management System!");
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }

        sc.close();
    }

    static void addCustomer() {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter phone: ");
        String phone = sc.nextLine();

        Customer customer = new Customer(0, name, email, phone);
        boolean added = customerDAO.addCustomer(customer);

        System.out.println(added ? "✅ Customer added successfully!" : "❌ Failed to add customer.");
    }

    static void createAccount() {
        System.out.print("Enter customer ID: ");
        int customerId = readInt();
        System.out.print("Enter account type (SAVINGS/CURRENT): ");
        String type = sc.nextLine();
        System.out.print("Enter initial deposit amount: ");
        BigDecimal amount = readBigDecimal();

        Account account = new Account(0, customerId, type, amount);
        boolean created = accountDAO.createAccount(account);

        System.out.println(created ? "✅ Account created successfully!" : "❌ Failed to create account.");
    }

    static void deposit() {
        System.out.print("Enter account ID: ");
        int accountId = readInt();
        System.out.print("Enter amount to deposit: ");
        BigDecimal amount = readBigDecimal();

        boolean success = accountDAO.deposit(accountId, amount);
        System.out.println(success ? "✅ Deposit successful!" : "❌ Deposit failed.");
    }

    static void withdraw() {
        System.out.print("Enter account ID: ");
        int accountId = readInt();
        System.out.print("Enter amount to withdraw: ");
        BigDecimal amount = readBigDecimal();

        try {
            boolean success = accountDAO.withdraw(accountId, amount);
            System.out.println(success ? "✅ Withdrawal successful!" : "❌ Withdrawal failed.");
        } catch (InsufficientFundsException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    static void transfer() {
        System.out.print("Enter sender account ID: ");
        int fromId = readInt();
        System.out.print("Enter receiver account ID: ");
        int toId = readInt();
        System.out.print("Enter amount to transfer: ");
        BigDecimal amount = readBigDecimal();

        try {
            accountDAO.transferMoney(fromId, toId, amount);
        } catch (InsufficientFundsException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }


    static void viewBalance() {
        System.out.print("Enter account ID: ");
        int accountId = readInt();

        BigDecimal balance = accountDAO.getBalance(accountId);
        if (balance != null) {
            System.out.println("Balance: " + balance);
        } else {
            System.out.println("❌ Account not found.");
        }
    }

    static void viewHistory() {
        System.out.print("Enter account ID: ");
        int accountId = readInt();

        List<Transaction> history = transactionDAO.getTransactionsByAccount(accountId);

        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("\n--- Transaction History ---");
        for (Transaction t : history) {
            System.out.println(
                t.getTransactionDate() + " | " +
                t.getTransactionType() + " | ₹" +
                t.getAmount()
            );
        }
    }

    static void viewAllCustomers() {
        List<Customer> customers = customerDAO.getAllCustomers();

        System.out.println("\n--- All Customers ---");
        for (Customer c : customers) {
            System.out.println(
                "ID: " + c.getCustomerId() +
                ", Name: " + c.getName() +
                ", Email: " + c.getEmail() +
                ", Phone: " + c.getPhone()
            );
        }
    }

    // Helper: safely read an integer
    static int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Invalid input. Enter a number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine(); // consume leftover newline
        return value;
    }

    // Helper: safely read a BigDecimal
    static BigDecimal readBigDecimal() {
        while (!sc.hasNextBigDecimal()) {
            System.out.print("Invalid input. Enter an amount: ");
            sc.next();
        }
        BigDecimal value = sc.nextBigDecimal();
        sc.nextLine(); // consume leftover newline
        return value;
    }
}