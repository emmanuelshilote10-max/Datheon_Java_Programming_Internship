import java.math.BigDecimal;

public final class SavingsAccount extends Account {
    private final BigDecimal annualInterestRate;
    public SavingsAccount(String accountNumber, String pin, BigDecimal openingBalance, BigDecimal annualInterestRate) {
        super(accountNumber, pin, openingBalance);
        this.annualInterestRate = rate(annualInterestRate);
    }
    @Override protected BigDecimal minimumBalance() { return BigDecimal.ZERO; }
    @Override public BigDecimal applyInterest(BigDecimal years) { return creditInterest(annualInterestRate, years); }
}
