package bank.controller;

import bank.model.BankException;
import bank.model.Customer;
import bank.persistence.CustomerDAO;

/** Customer registration. */
public class CustomerController {
    private final CustomerDAO customerDAO;

    public CustomerController(CustomerDAO customerDAO) { this.customerDAO = customerDAO; }

    public Customer register(String firstName, String surname, String address, String username, String password) {
        require(firstName, "First name");
        require(surname, "Surname");
        require(address, "Address");
        require(username, "Username");
        if (password == null || password.length() < 6)
            throw new BankException("Password must be at least 6 characters.");
        if (customerDAO.findByUsername(username.trim()).isPresent())
            throw new BankException("That username is already taken.");
        Customer c = new Customer(firstName.trim(), surname.trim(), address.trim(),
                username.trim(), PasswordUtil.hash(password));
        customerDAO.create(c);
        return c;
    }

    private static void require(String v, String field) {
        if (v == null || v.isBlank()) throw new BankException(field + " is required.");
    }
}
