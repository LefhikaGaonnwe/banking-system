package bank.model;

/** Cheque: salary account for employed customers; employer details are mandatory. */
public class ChequeAccount extends Account {
    private final String employer;
    private final String employerAddress;

    public ChequeAccount(String number, Customer owner, String branch, double balance,
                         String employer, String employerAddress) {
        super(number, owner, branch, balance);
        if (employer == null || employer.isBlank() || employerAddress == null || employerAddress.isBlank())
            throw new BankException("A Cheque account requires the employer name and employer address.");
        this.employer = employer;
        this.employerAddress = employerAddress;
    }

    public String getEmployer() { return employer; }
    public String getEmployerAddress() { return employerAddress; }

    @Override public AccountType getType() { return AccountType.CHEQUE; }

    @Override
    public Transaction withdraw(double amount) { return debit(amount, "Withdrawal"); }
}
