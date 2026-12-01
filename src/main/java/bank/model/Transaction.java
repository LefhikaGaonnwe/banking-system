package bank.model;

import java.time.LocalDateTime;

public class Transaction {
    public enum Type { DEPOSIT, WITHDRAWAL, INTEREST }

    private int id;
    private final String accountNumber;
    private final Type type;
    private final double amount;
    private final String description;
    private final LocalDateTime createdAt;

    public Transaction(String accountNumber, Type type, double amount, String description) {
        this(0, accountNumber, type, amount, description, LocalDateTime.now());
    }

    public Transaction(int id, String accountNumber, Type type, double amount,
                       String description, LocalDateTime createdAt) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAccountNumber() { return accountNumber; }
    public Type getType() { return type; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("%s | %-10s | BWP %,.2f | %s",
                createdAt.toString().replace('T', ' ').substring(0, 16), type, amount, description);
    }
}
