package bank.persistence;

import bank.model.BankException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates connections and the database schema (customers, accounts, transactions). */
public class Database {
    private final String url;

    public Database(String url) {
        this.url = url;
        createSchema();
    }

    /** File-based H2 database stored in ./data (survives restarts). */
    public static Database file() { return new Database("jdbc:h2:./data/bank"); }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    private void createSchema() {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    id            INT AUTO_INCREMENT PRIMARY KEY,
                    first_name    VARCHAR(50)  NOT NULL,
                    surname       VARCHAR(50)  NOT NULL,
                    address       VARCHAR(150) NOT NULL,
                    username      VARCHAR(40)  NOT NULL UNIQUE,
                    password_hash VARCHAR(64)  NOT NULL
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number   VARCHAR(20) PRIMARY KEY,
                    customer_id      INT NOT NULL,
                    account_type     VARCHAR(12) NOT NULL,
                    branch           VARCHAR(50),
                    balance          DECIMAL(15,2) NOT NULL,
                    employer         VARCHAR(100),
                    employer_address VARCHAR(150),
                    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id             INT AUTO_INCREMENT PRIMARY KEY,
                    account_number VARCHAR(20) NOT NULL,
                    tx_type        VARCHAR(12) NOT NULL,
                    amount         DECIMAL(15,2) NOT NULL,
                    description    VARCHAR(100),
                    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
                )""");
        } catch (SQLException e) {
            throw new BankException("Could not create database schema: " + e.getMessage(), e);
        }
    }
}
