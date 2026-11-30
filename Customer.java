package bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A bank customer. Owns one or many accounts (encapsulated list). */
public class Customer {
    private int id;
    private final String firstName;
    private final String surname;
    private final String address;
    private final String username;
    private final String passwordHash;
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String firstName, String surname, String address, String username, String passwordHash) {
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return firstName + " " + surname; }

    public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }
    void addAccount(Account a) { accounts.add(a); }
    public void clearAccounts() { accounts.clear(); }

    public Account findAccount(String accountNumber) {
        return accounts.stream().filter(a -> a.getAccountNumber().equals(accountNumber)).findFirst()
                .orElseThrow(() -> new BankException("Account " + accountNumber + " not found for this customer."));
    }

    public double getTotalBalance() { return accounts.stream().mapToDouble(Account::getBalance).sum(); }

    @Override
    public String toString() { return getFullName() + " (" + username + ")"; }
}
