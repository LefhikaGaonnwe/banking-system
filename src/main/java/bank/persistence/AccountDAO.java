package bank.persistence;

import bank.model.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

/** CRUD operations for the accounts table. */
public class AccountDAO {
    private final Database db;

    public AccountDAO(Database db) { this.db = db; }

    // CREATE
    public void create(Account a) {
        String sql = "INSERT INTO accounts(account_number, customer_id, account_type, branch, balance, employer, employer_address) "
                   + "VALUES (?,?,?,?,?,?,?)";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setInt(2, a.getOwner().getId());
            ps.setString(3, a.getType().name());
            ps.setString(4, a.getBranch());
            ps.setBigDecimal(5, BigDecimal.valueOf(a.getBalance()));
            if (a instanceof ChequeAccount ch) {
                ps.setString(6, ch.getEmployer());
                ps.setString(7, ch.getEmployerAddress());
            } else {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not save account: " + e.getMessage(), e);
        }
    }

    // READ: reloads every account of the customer into the customer object
    public List<Account> findByCustomer(Customer customer) {
        customer.clearAccounts();
        String sql = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number";
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customer.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AccountFactory.restore(AccountType.valueOf(rs.getString("account_type")),
                            rs.getString("account_number"), customer, rs.getString("branch"),
                            rs.getBigDecimal("balance").doubleValue(),
                            rs.getString("employer"), rs.getString("employer_address"));
                }
            }
        } catch (SQLException e) {
            throw new BankException("Could not read accounts: " + e.getMessage(), e);
        }
        return customer.getAccounts();
    }

    // UPDATE
    public void updateBalance(Account a) {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE accounts SET balance = ? WHERE account_number = ?")) {
            ps.setBigDecimal(1, BigDecimal.valueOf(a.getBalance()));
            ps.setString(2, a.getAccountNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not update account: " + e.getMessage(), e);
        }
    }

    // DELETE (transactions cascade)
    public void delete(String accountNumber) {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not delete account: " + e.getMessage(), e);
        }
    }
}
