package bank;

import bank.controller.AccountController;
import bank.controller.CustomerController;
import bank.model.AccountType;
import bank.model.Customer;
import bank.persistence.CustomerDAO;

/** Inserts 10 sample customers (with accounts) if the database is empty. Password for all: "password1". */
public final class SampleData {
    private SampleData() {}

    public static void seed(CustomerDAO dao, CustomerController customers, AccountController accounts) {
        if (!dao.findAll().isEmpty()) return;
        String[][] people = {
            {"Kabo", "Molefe", "Plot 101, Gaborone"}, {"Neo", "Seretse", "Plot 22, Francistown"},
            {"Thato", "Kgosi", "Plot 5, Maun"}, {"Lesedi", "Moyo", "Plot 78, Gaborone"},
            {"Tumelo", "Dube", "Plot 9, Palapye"}, {"Mpho", "Sebego", "Plot 310, Kanye"},
            {"Boitumelo", "Phiri", "Plot 44, Serowe"}, {"Onkabetse", "Tau", "Plot 63, Lobatse"},
            {"Naledi", "Mokgosi", "Plot 12, Molepolole"}, {"Tebogo", "Ndlovu", "Plot 90, Gaborone"}};
        for (int i = 0; i < people.length; i++) {
            Customer c = customers.register(people[i][0], people[i][1], people[i][2], "user" + (i + 1), "password1");
            switch (i % 3) {
                case 0 -> accounts.openAccount(c, AccountType.SAVINGS, "Gaborone Main", "1500", null, null);
                case 1 -> accounts.openAccount(c, AccountType.INVESTMENT, "Gaborone Main", "2000", null, null);
                default -> accounts.openAccount(c, AccountType.CHEQUE, "Gaborone Main", "3500",
                        "Botswana Telecom", "Plot 50, Gaborone");
            }
            if (i == 0) { // first customer demonstrates multiple accounts
                accounts.openAccount(c, AccountType.INVESTMENT, "Gaborone Main", "800", null, null);
                accounts.openAccount(c, AccountType.CHEQUE, "Gaborone Main", "1200", "Choppies", "Plot 7, Gaborone");
            }
        }
    }
}
