import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Common account operations. All monetary amounts use two decimal places. */
public abstract class Account {
    private final String accountNumber;
    private final byte[] salt = new byte[16];
    private final byte[] pinHash;
    private BigDecimal balance;
    private final List<Transaction> transactions = new ArrayList<>();

    protected Account(String accountNumber, String pin, BigDecimal openingBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty())
            throw new IllegalArgumentException("Account number is required.");
        if (pin == null || !pin.matches("[0-9]{4,12}"))
            throw new IllegalArgumentException("PIN must contain 4 to 12 digits.");
        this.accountNumber = accountNumber;
        this.balance = money(openingBalance);
        if (balance.signum() < 0) throw new IllegalArgumentException("Opening balance cannot be negative.");
        new SecureRandom().nextBytes(salt);
        this.pinHash = hashPin(pin);
        transactions.add(new Transaction("OPENING", balance, balance));
    }
    private byte[] hashPin(String pin) {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, 120000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception e) { throw new IllegalStateException("PIN verification unavailable.", e); }
        finally { spec.clearPassword(); }
    }
    public final void verifyPin(String pin) throws InvalidPINException {
        if (pin == null || !MessageDigest.isEqual(pinHash, hashPin(pin))) throw new InvalidPINException();
    }
    protected static BigDecimal money(BigDecimal value) {
        if (value == null) throw new IllegalArgumentException("Amount is required.");
        try { return value.setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException e) { throw new IllegalArgumentException("Amounts may have at most two decimal places.", e); }
    }
    protected static BigDecimal positiveAmount(BigDecimal amount) {
        amount = money(amount);
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive.");
        return amount;
    }
    public String getAccountNumber() { return accountNumber; }
    public synchronized BigDecimal getBalance() { return balance; }
    public synchronized List<Transaction> getTransactionLog() {
        return Collections.unmodifiableList(new ArrayList<>(transactions));
    }
    public synchronized void deposit(BigDecimal amount) {
        amount = positiveAmount(amount);
        balance = balance.add(amount);
        transactions.add(new Transaction("DEPOSIT", amount, balance));
    }
    public synchronized void withdraw(BigDecimal amount, String pin)
            throws InvalidPINException, InsufficientFundsException {
        verifyPin(pin);
        amount = positiveAmount(amount);
        BigDecimal next = balance.subtract(amount);
        if (next.compareTo(minimumBalance()) < 0)
            throw new InsufficientFundsException("Withdrawal exceeds available funds.");
        balance = next;
        transactions.add(new Transaction("WITHDRAWAL", amount, balance));
    }
    protected abstract BigDecimal minimumBalance();
    /** Applies interest for a fraction of a year, using simple interest. */
    public abstract BigDecimal applyInterest(BigDecimal years);
    protected synchronized BigDecimal creditInterest(BigDecimal annualRate, BigDecimal years) {
        if (years == null || years.signum() < 0) throw new IllegalArgumentException("Years must be non-negative.");
        BigDecimal interest = balance.max(BigDecimal.ZERO).multiply(annualRate).multiply(years)
                .setScale(2, RoundingMode.HALF_UP);
        balance = balance.add(interest);
        transactions.add(new Transaction("INTEREST", interest, balance));
        return interest;
    }
    protected static BigDecimal rate(BigDecimal rate) {
        if (rate == null || rate.signum() < 0) throw new IllegalArgumentException("Rate must be non-negative.");
        return rate;
    }
}
