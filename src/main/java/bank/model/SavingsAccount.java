package bank.model;

/** Savings: pays 0.05% monthly interest, NO withdrawals. */
public class SavingsAccount extends Account implements InterestBearing {
    public static final double MONTHLY_RATE = 0.0005;

    public SavingsAccount(String number, Customer owner, String branch, double balance) {
        super(number, owner, branch, balance);
    }

    @Override public AccountType getType() { return AccountType.SAVINGS; }

    @Override
    public Transaction withdraw(double amount) {
        throw new BankException("Withdrawals are not allowed from a Savings account.");
    }

    @Override public double getMonthlyRate() { return MONTHLY_RATE; }
    @Override public Transaction payInterest() { return creditInterest(MONTHLY_RATE); }
}
