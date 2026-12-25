import java.math.BigDecimal;
import java.time.Instant;

/** Immutable record of a successful account transaction. */
public final class Transaction {
    private final Instant timestamp;
    private final String type;
    private final BigDecimal amount;
    private final BigDecimal resultingBalance;

    public Transaction(String type, BigDecimal amount, BigDecimal resultingBalance) {
        this.timestamp = Instant.now();
        this.type = type;
        this.amount = amount;
        this.resultingBalance = resultingBalance;
    }
    public Instant getTimestamp() { return timestamp; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getResultingBalance() { return resultingBalance; }
    @Override public String toString() {
        return timestamp + " | " + type + " | " + amount + " | balance: " + resultingBalance;
    }
}
