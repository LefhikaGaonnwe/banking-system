package bank.model;

/** Unchecked exception used for every business-rule or persistence failure. */
public class BankException extends RuntimeException {
    public BankException(String message) { super(message); }
    public BankException(String message, Throwable cause) { super(message, cause); }
}
