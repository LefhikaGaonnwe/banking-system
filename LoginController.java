package bank.controller;

import bank.model.BankException;
import bank.model.Customer;
import bank.persistence.AccountDAO;
import bank.persistence.CustomerDAO;

/** Handles authentication on behalf of LoginView. */
public class LoginController {
    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;

    public LoginController(CustomerDAO customerDAO, AccountDAO accountDAO) {
        this.customerDAO = customerDAO;
        this.accountDAO = accountDAO;
    }

    public Customer login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new BankException("Enter your username and password.");
        Customer c = customerDAO.findByUsername(username.trim())
                .filter(cu -> cu.getPasswordHash().equals(PasswordUtil.hash(password)))
                .orElseThrow(() -> new BankException("Invalid username or password."));
        accountDAO.findByCustomer(c);
        return c;
    }
}
