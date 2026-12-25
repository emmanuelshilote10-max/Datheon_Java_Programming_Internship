import java.math.BigDecimal;

public final class CheckingAccount extends Account {
    private final BigDecimal overdraftLimit;
    private final BigDecimal annualInterestRate;
    public CheckingAccount(String accountNumber, String pin, BigDecimal openingBalance,
                           BigDecimal overdraftLimit, BigDecimal annualInterestRate) {
        super(accountNumber, pin, openingBalance);
        this.overdraftLimit = money(overdraftLimit);
        if (this.overdraftLimit.signum() < 0) throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        this.annualInterestRate = rate(annualInterestRate);
    }
    public BigDecimal getOverdraftLimit() { return overdraftLimit; }
    @Override protected BigDecimal minimumBalance() { return overdraftLimit.negate(); }
    @Override public BigDecimal applyInterest(BigDecimal years) { return creditInterest(annualInterestRate, years); }
}
