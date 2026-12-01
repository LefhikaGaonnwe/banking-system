package bank.persistence;

import bank.model.BankException;
import bank.model.Transaction;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD (create/read) operations for the transactions table. */
public class TransactionDAO {
    private final Database db;

    public TransactionDAO(Database db) { this.db = db; }

    public void create(Transaction t) {
        String sql = "INSERT INTO transactions(account_number, tx_type, amount, description, created_at) VALUES (?,?,?,?,?)";
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getAccountNumber());
            ps.setString(2, t.getType().name());
            ps.setBigDecimal(3, BigDecimal.valueOf(t.getAmount()));
            ps.setString(4, t.getDescription());
            ps.setTimestamp(5, Timestamp.valueOf(t.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) t.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new BankException("Could not save transaction: " + e.getMessage(), e);
        }
    }

    public List<Transaction> findByAccount(String accountNumber) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY id DESC";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(rs.getInt("id"), rs.getString("account_number"),
                            Transaction.Type.valueOf(rs.getString("tx_type")),
                            rs.getBigDecimal("amount").doubleValue(), rs.getString("description"),
                            rs.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new BankException("Could not read transactions: " + e.getMessage(), e);
        }
        return list;
    }
}
