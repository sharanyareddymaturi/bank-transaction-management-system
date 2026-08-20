package com.bank.dao;

import java.math.BigDecimal;
import com.bank.exception.InsufficientFundsException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bank.model.Account;
import com.bank.util.DBConnection;

public class AccountDAO {

    // 1. Open a new account
    public boolean createAccount(Account account) {
        String sql = "INSERT INTO accounts (customer_id, account_type, balance) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, account.getCustomerId());
            pstmt.setString(2, account.getAccountType());
            pstmt.setBigDecimal(3, account.getBalance());

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Get account balance
    public BigDecimal getBalance(int accountId) {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getBigDecimal("balance");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
 // 3. Deposit money (with logging)
    public boolean deposit(int accountId, BigDecimal amount) {
        String updateSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        String logSql = "INSERT INTO transactions (account_id, transaction_type, amount) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                 PreparedStatement logStmt = conn.prepareStatement(logSql)) {

                updateStmt.setBigDecimal(1, amount);
                updateStmt.setInt(2, accountId);
                int rows = updateStmt.executeUpdate();

                logStmt.setInt(1, accountId);
                logStmt.setString(2, "DEPOSIT");
                logStmt.setBigDecimal(3, amount);
                logStmt.executeUpdate();

                conn.commit();
                return rows > 0;

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

 // 4. Withdraw money (checks sufficient balance first, throws exception if insufficient)
    public boolean withdraw(int accountId, BigDecimal amount) throws InsufficientFundsException {
        BigDecimal currentBalance = getBalance(accountId);

        if (currentBalance == null) {
            throw new InsufficientFundsException("Account not found.");
        }

        if (currentBalance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                "Insufficient balance. Available: " + currentBalance + ", Requested: " + amount
            );
        }

        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
        String logSql = "INSERT INTO transactions (account_id, transaction_type, amount) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                 PreparedStatement logStmt = conn.prepareStatement(logSql)) {

                updateStmt.setBigDecimal(1, amount);
                updateStmt.setInt(2, accountId);
                int rows = updateStmt.executeUpdate();

                logStmt.setInt(1, accountId);
                logStmt.setString(2, "WITHDRAW");
                logStmt.setBigDecimal(3, amount);
                logStmt.executeUpdate();

                conn.commit();
                return rows > 0;

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



    // 5. Transfer money between two accounts (with transaction safety)
    public boolean transferMoney(int fromAccountId, int toAccountId, BigDecimal amount) throws InsufficientFundsException{
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // start transaction

         // Step 1: Check sufficient balance
            BigDecimal fromBalance = getBalanceWithConnection(conn, fromAccountId);
            if (fromBalance == null || fromBalance.compareTo(amount) < 0) {
                conn.rollback();
                throw new InsufficientFundsException(
                    "Insufficient balance for transfer. Available: " + fromBalance + ", Requested: " + amount
                );
            }

            // Step 2: Deduct from sender
            String deductSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
            try (PreparedStatement deductStmt = conn.prepareStatement(deductSql)) {
                deductStmt.setBigDecimal(1, amount);
                deductStmt.setInt(2, fromAccountId);
                deductStmt.executeUpdate();
            }

            // Step 3: Add to receiver
            String addSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
            try (PreparedStatement addStmt = conn.prepareStatement(addSql)) {
                addStmt.setBigDecimal(1, amount);
                addStmt.setInt(2, toAccountId);
                addStmt.executeUpdate();
            }
            
            // Step 4: Log both legs of the transaction
            String logSql = "INSERT INTO transactions (account_id, transaction_type, amount) VALUES (?, ?, ?)";
            try (PreparedStatement logStmt = conn.prepareStatement(logSql)) {
                // Debit entry for sender
                logStmt.setInt(1, fromAccountId);
                logStmt.setString(2, "TRANSFER_OUT");
                logStmt.setBigDecimal(3, amount);
                logStmt.executeUpdate();

                // Credit entry for receiver
                logStmt.setInt(1, toAccountId);
                logStmt.setString(2, "TRANSFER_IN");
                logStmt.setBigDecimal(3, amount);
                logStmt.executeUpdate();
            }

            // Step 5: Both succeeded → commit
            conn.commit();
            System.out.println("Transfer successful!");
            return true;

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // undo everything on failure
                System.out.println("Transfer failed. Rolled back.");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;

        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // restore default behavior
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Helper method: get balance using an existing connection (needed inside the transaction)
    private BigDecimal getBalanceWithConnection(Connection conn, int accountId) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("balance");
            }
        }
        return null;
    }
}
