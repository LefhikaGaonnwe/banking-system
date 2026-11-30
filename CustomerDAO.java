package bank.persistence;

import bank.model.BankException;
import bank.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CRUD operations for the customers table. */
public class CustomerDAO {
    private final Database db;

    public CustomerDAO(Database db) { this.db = db; }

    // CREATE
    public void create(Customer c) {
        String sql = "INSERT INTO customers(first_name, surname, address, username, password_hash) VALUES (?,?,?,?,?)";
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getSurname());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getUsername());
            ps.setString(5, c.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new BankException("Could not save customer: " + e.getMessage(), e);
        }
    }

    // READ
    public Optional<Customer> findByUsername(String username) {
        return queryOne("SELECT * FROM customers WHERE username = ?", username);
    }

    public Optional<Customer> findById(int id) {
        return queryOne("SELECT * FROM customers WHERE id = ?", id);
    }

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();
        try (Connection con = db.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers ORDER BY id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new BankException("Could not read customers: " + e.getMessage(), e);
        }
        return list;
    }

    // UPDATE (address is the only mutable field in the model; username/password handled separately)
    public void updateAddress(int customerId, String newAddress) {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE customers SET address = ? WHERE id = ?")) {
            ps.setString(1, newAddress);
            ps.setInt(2, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not update customer: " + e.getMessage(), e);
        }
    }

    // DELETE (accounts and transactions cascade)
    public void delete(int customerId) {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM customers WHERE id = ?")) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BankException("Could not delete customer: " + e.getMessage(), e);
        }
    }

    private Optional<Customer> queryOne(String sql, Object param) {
        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new BankException("Could not read customer: " + e.getMessage(), e);
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        Customer c = new Customer(rs.getString("first_name"), rs.getString("surname"),
                rs.getString("address"), rs.getString("username"), rs.getString("password_hash"));
        c.setId(rs.getInt("id"));
        return c;
    }
}
