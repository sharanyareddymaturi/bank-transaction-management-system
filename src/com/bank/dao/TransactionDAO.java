package com.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.bank.model.Transaction;
import com.bank.util.DBConnection;

public class TransactionDAO {

    // Get all transactions for a given account
    public List<Transaction> getTransactionsByAccount(int accountId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                    rs.getInt("account_id"),
                    rs.getString("transaction_type"),
                    rs.getBigDecimal("amount")
                );
                t.setTransactionId(rs.getInt("transaction_id"));
                t.setTransactionDate(rs.getTimestamp("transaction_date"));
                transactions.add(t);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }
}