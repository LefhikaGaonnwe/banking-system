package bank.model;

/**
 * Abstract base class for every account (abstraction + inheritance).
 * An account cannot exist without an owning Customer.
 */
public abstract class Account {
    private final String accountNumber;
    private final Customer owner;
    private final String branch;
    private double balance;

    protected Account(String accountNumber, Customer owner, String branch, double balance) {
        if (owner == null) throw new BankException("An account cannot exist without a customer.");
        if (accountNumber == null || accountNumber.isBlank()) throw new BankException("Account number required.");
        if (balance < 0) throw new BankException("Opening balance cannot be negative.");
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.branch = branch == null ? "" : branch;
        this.balance = balance;
        owner.addAccount(this);
    }

    public abstract AccountType getType();

    /** Each account type decides whether / how withdrawals are allowed (overriding). */
    public abstract Transaction withdraw(double amount);

    /** Overloaded deposit methods. */
    public Transaction deposit(double amount) { return deposit(amount, "Deposit"); }

    public Transaction deposit(double amount, String description) {
        requirePositive(amount);
        balance = round(balance + amount);
        return new Transaction(accountNumber, Transaction.Type.DEPOSIT, amount, description);
    }

    protected Transaction debit(double amount, String description) {
        requirePositive(amount);
        if (amount > balance) throw new BankException(
                String.format("Insufficient funds. Available balance: BWP %,.2f", balance));
        balance = round(balance - amount);
        return new Transaction(accountNumber, Transaction.Type.WITHDRAWAL, amount, description);
    }

    protected Transaction creditInterest(double monthlyRate) {
        double interest = round(balance * monthlyRate);
        if (interest <= 0) return null;
        balance = round(balance + interest);
        return new Transaction(accountNumber, Transaction.Type.INTEREST, interest,
                String.format("Monthly interest @ %.2f%%", monthlyRate * 100));
    }

    private static void requirePositive(double amount) {
        if (amount <= 0 || Double.isNaN(amount)) throw new BankException("Amount must be greater than zero.");
    }

    protected static double round(double v) { return Math.round(v * 100.0) / 100.0; }

    public String getAccountNumber() { return accountNumber; }
    public Customer getOwner() { return owner; }
    public String getBranch() { return branch; }
    public double getBalance() { return balance; }

    @Override
    public String toString() {
        return String.format("%s %s [BWP %,.2f]", getType(), accountNumber, balance);
    }
}
