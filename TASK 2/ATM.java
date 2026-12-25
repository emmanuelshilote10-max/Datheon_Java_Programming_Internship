import java.math.BigDecimal;

/** ATM operations require a customer account and a valid PIN. */
public final class ATM {
    public BigDecimal balance(Customer customer, String accountNumber, String pin) throws InvalidPINException {
        Account account = customer.getAccount(accountNumber);
        account.verifyPin(pin);
        return account.getBalance();
    }
    public void deposit(Customer customer, String accountNumber, String pin, BigDecimal amount) throws InvalidPINException {
        Account account = customer.getAccount(accountNumber);
        account.verifyPin(pin);
        account.deposit(amount);
    }
    public void withdraw(Customer customer, String accountNumber, String pin, BigDecimal amount)
            throws InvalidPINException, InsufficientFundsException {
        customer.getAccount(accountNumber).withdraw(amount, pin);
    }
}
