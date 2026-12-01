package bank.model;

/** Investment: pays 5% monthly interest, withdrawals allowed, minimum opening deposit BWP500. */
public class InvestmentAccount extends Account implements InterestBearing {
    public static final double MONTHLY_RATE = 0.05;
    public static final double MIN_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(String number, Customer owner, String branch, double balance) {
        super(number, owner, branch, balance);
    }

    @Override public AccountType getType() { return AccountType.INVESTMENT; }

    @Override
    public Transaction withdraw(double amount) { return debit(amount, "Withdrawal"); }

    @Override public double getMonthlyRate() { return MONTHLY_RATE; }
    @Override public Transaction payInterest() { return creditInterest(MONTHLY_RATE); }
}
