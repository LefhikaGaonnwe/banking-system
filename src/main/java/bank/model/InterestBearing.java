package bank.model;

/** Interface implemented by accounts that earn interest (polymorphism via interface). */
public interface InterestBearing {
    /** Monthly interest rate as a fraction, e.g. 0.05 = 5%. */
    double getMonthlyRate();

    /** Credits one month of interest. Returns the transaction, or null if the interest is zero. */
    Transaction payInterest();
}
