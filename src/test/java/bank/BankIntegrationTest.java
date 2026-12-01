package bank;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.controller.LoginController;
import bank.model.*;
import bank.persistence.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests: controller -> core model -> DAO -> H2 database (in-memory).
 * The same controller calls are what the JavaFX views invoke, so each test mirrors a real user flow.
 */
class BankIntegrationTest {
    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;
    private LoginController login;
    private CustomerController customers;
    private AccountController accounts;

    @BeforeEach
    void setUp() {
        Database db = new Database("jdbc:h2:mem:test" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        customerDAO = new CustomerDAO(db);
        accountDAO = new AccountDAO(db);
        TransactionDAO txDAO = new TransactionDAO(db);
        login = new LoginController(customerDAO, accountDAO);
        customers = new CustomerController(customerDAO);
        accounts = new AccountController(customerDAO, accountDAO, txDAO);
        customers.register("Kabo", "Molefe", "Plot 1, Gaborone", "kabo", "secret1");
    }

    @Test
    void fullFlow_register_login_open_deposit_interest_persisted() {
        assertThrows(BankException.class, () -> login.login("kabo", "wrong"));
        Customer c = login.login("kabo", "secret1");

        Account sav = accounts.openAccount(c, AccountType.SAVINGS, "Gaborone Main", "1000", null, null);
        accounts.deposit(c, sav.getAccountNumber(), "500");          // 1500
        accounts.payMonthlyInterest();                                // +0.05% = 0.75

        Customer reloaded = login.login("kabo", "secret1");           // fresh read from the database
        assertEquals(1, reloaded.getAccounts().size());
        assertEquals(1500.75, reloaded.getAccounts().get(0).getBalance(), 0.001);
        assertEquals(3, accounts.history(sav.getAccountNumber()).size()); // initial, deposit, interest
    }

    @Test
    void customerCanHoldAllThreeAccountTypes() {
        Customer c = login.login("kabo", "secret1");
        accounts.openAccount(c, AccountType.SAVINGS, "Main", "100", null, null);
        accounts.openAccount(c, AccountType.INVESTMENT, "Main", "500", null, null);
        accounts.openAccount(c, AccountType.CHEQUE, "Main", "0", "Choppies", "Plot 7");
        assertEquals(3, login.login("kabo", "secret1").getAccounts().size());
    }

    @Test
    void investmentAccount_minimumDepositAndFivePercentInterest() {
        Customer c = login.login("kabo", "secret1");
        assertThrows(BankException.class,
                () -> accounts.openAccount(c, AccountType.INVESTMENT, "Main", "499.99", null, null));
        Account inv = accounts.openAccount(c, AccountType.INVESTMENT, "Main", "1000", null, null);
        accounts.payMonthlyInterest();
        assertEquals(1050.0, login.login("kabo", "secret1").findAccount(inv.getAccountNumber()).getBalance(), 0.001);
        accounts.withdraw(c, inv.getAccountNumber(), "50");
        assertEquals(1000.0, login.login("kabo", "secret1").findAccount(inv.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void savingsAccount_rejectsWithdrawals() {
        Customer c = login.login("kabo", "secret1");
        Account sav = accounts.openAccount(c, AccountType.SAVINGS, "Main", "1000", null, null);
        assertThrows(BankException.class, () -> accounts.withdraw(c, sav.getAccountNumber(), "10"));
        assertEquals(1000.0, login.login("kabo", "secret1").getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    void chequeAccount_requiresEmployerDetails_andRejectsOverdraft() {
        Customer c = login.login("kabo", "secret1");
        assertThrows(BankException.class, () -> accounts.openAccount(c, AccountType.CHEQUE, "Main", "0", "", ""));
        Account chq = accounts.openAccount(c, AccountType.CHEQUE, "Main", "200", "Choppies", "Plot 7");
        assertThrows(BankException.class, () -> accounts.withdraw(c, chq.getAccountNumber(), "300"));
        accounts.withdraw(c, chq.getAccountNumber(), "200");
        assertEquals(0.0, login.login("kabo", "secret1").getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    void duplicateUsername_andInvalidAmounts_areRejected() {
        assertThrows(BankException.class, () -> customers.register("A", "B", "C", "kabo", "secret1"));
        Customer c = login.login("kabo", "secret1");
        Account sav = accounts.openAccount(c, AccountType.SAVINGS, "Main", "10", null, null);
        assertThrows(BankException.class, () -> accounts.deposit(c, sav.getAccountNumber(), "abc"));
        assertThrows(BankException.class, () -> accounts.deposit(c, sav.getAccountNumber(), "-5"));
    }

    @Test
    void dao_crudOnCustomer() {
        Customer c = customerDAO.findByUsername("kabo").orElseThrow();
        customerDAO.updateAddress(c.getId(), "New Address");
        assertEquals("New Address", customerDAO.findById(c.getId()).orElseThrow().getAddress());
        customerDAO.delete(c.getId());
        assertTrue(customerDAO.findByUsername("kabo").isEmpty());
    }
}
