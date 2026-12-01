package bank.model;

import java.util.concurrent.ThreadLocalRandom;

/** Factory: creates NEW accounts (with rule checks) or RESTORES accounts loaded from the database. */
public final class AccountFactory {
    private AccountFactory() {}

    public static Account open(AccountType type, Customer owner, String branch, double initialDeposit,
                               String employer, String employerAddress) {
        if (initialDeposit < 0) throw new BankException("Initial deposit cannot be negative.");
        if (type == AccountType.INVESTMENT && initialDeposit < InvestmentAccount.MIN_OPENING_DEPOSIT)
            throw new BankException("An Investment account requires an initial deposit of at least BWP500.00.");
        return build(type, newNumber(type), owner, branch, initialDeposit, employer, employerAddress);
    }

    public static Account restore(AccountType type, String number, Customer owner, String branch,
                                  double balance, String employer, String employerAddress) {
        return build(type, number, owner, branch, balance, employer, employerAddress);
    }

    private static Account build(AccountType type, String number, Customer owner, String branch,
                                 double balance, String employer, String employerAddress) {
        if (type == AccountType.CHEQUE && (isBlank(employer) || isBlank(employerAddress)))
            throw new BankException("A Cheque account requires the employer name and employer address.");
        return switch (type) {
            case SAVINGS -> new SavingsAccount(number, owner, branch, balance);
            case INVESTMENT -> new InvestmentAccount(number, owner, branch, balance);
            case CHEQUE -> new ChequeAccount(number, owner, branch, balance, employer, employerAddress);
        };
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    private static String newNumber(AccountType type) {
        String prefix = switch (type) { case SAVINGS -> "SAV"; case INVESTMENT -> "INV"; case CHEQUE -> "CHQ"; };
        return prefix + ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
    }
}
