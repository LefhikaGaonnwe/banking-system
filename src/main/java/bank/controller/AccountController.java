package bank.controller;

import bank.model.*;
import bank.persistence.AccountDAO;
import bank.persistence.CustomerDAO;
import bank.persistence.TransactionDAO;

import java.util.List;

/** Mediates between the account screens and the domain model + DAOs. */
public class AccountController {
    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public AccountController(CustomerDAO customerDAO, AccountDAO accountDAO, TransactionDAO transactionDAO) {
        this.customerDAO = customerDAO;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    public List<Account> refresh(Customer customer) { return accountDAO.findByCustomer(customer); }

    public Account openAccount(Customer customer, AccountType type, String branch, String initialDeposit,
                               String employer, String employerAddress) {
        if (type == null) throw new BankException("Select an account type.");
        double initial = initialDeposit == null || initialDeposit.isBlank() ? 0 : parseAmount(initialDeposit);
        Account a = AccountFactory.open(type, customer, branch == null || branch.isBlank() ? "Gaborone Main" : branch.trim(),
                initial, employer, employerAddress);
        accountDAO.create(a);
        if (initial > 0)
            transactionDAO.create(new Transaction(a.getAccountNumber(), Transaction.Type.DEPOSIT, initial, "Initial deposit"));
        return a;
    }

    public void deposit(Customer customer, String accountNumber, String amountText) {
        accountDAO.findByCustomer(customer); // reload so we never act on a stale balance
        Account a = customer.findAccount(accountNumber);
        Transaction t = a.deposit(parseAmount(amountText));
        accountDAO.updateBalance(a);
        transactionDAO.create(t);
    }

    public void withdraw(Customer customer, String accountNumber, String amountText) {
        accountDAO.findByCustomer(customer); // reload so we never act on a stale balance
        Account a = customer.findAccount(accountNumber);
        Transaction t = a.withdraw(parseAmount(amountText));
        accountDAO.updateBalance(a);
        transactionDAO.create(t);
    }

    public List<Transaction> history(String accountNumber) { return transactionDAO.findByAccount(accountNumber); }

    /** Pays monthly interest to every InterestBearing account of every customer (polymorphism). */
    public String payMonthlyInterest() {
        int paidAccounts = 0;
        double total = 0;
        for (Customer c : customerDAO.findAll()) {
            for (Account a : accountDAO.findByCustomer(c)) {
                if (a instanceof InterestBearing ib) {
                    Transaction t = ib.payInterest();
                    if (t != null) {
                        accountDAO.updateBalance(a);
                        transactionDAO.create(t);
                        paidAccounts++;
                        total += t.getAmount();
                    }
                }
            }
        }
        return String.format("Interest paid to %d account(s), total BWP %,.2f", paidAccounts, total);
    }

    private static double parseAmount(String text) {
        try {
            return Double.parseDouble(text.trim().replace(",", ""));
        } catch (RuntimeException e) {
            throw new BankException("Enter a valid numeric amount.");
        }
    }
}
