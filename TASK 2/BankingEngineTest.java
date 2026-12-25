import java.math.BigDecimal;

public class BankingEngineTest {
    private static BigDecimal m(String n) { return new BigDecimal(n); }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    public static void main(String[] args) throws Exception {
        Customer customer = new Customer("C1", "Alex");
        SavingsAccount savings = new SavingsAccount("S1", "1234", m("100"), m("0.05"));
        CheckingAccount checking = new CheckingAccount("C1", "5678", m("20"), m("50"), m("0.01"));
        customer.addAccount(savings); customer.addAccount(checking);
        ATM atm = new ATM();
        atm.deposit(customer, "S1", "1234", m("20"));
        atm.withdraw(customer, "S1", "1234", m("20"));
        check(savings.applyInterest(m("1")).equals(m("5.00")), "savings interest");
        int before = savings.getTransactionLog().size();
        try { atm.withdraw(customer, "S1", "0000", m("1")); throw new AssertionError("PIN accepted"); }
        catch (InvalidPINException expected) { }
        try { atm.withdraw(customer, "S1", "1234", m("106")); throw new AssertionError("overdrawn savings"); }
        catch (InsufficientFundsException expected) { }
        check(savings.getBalance().equals(m("105.00")) && savings.getTransactionLog().size() == before, "failed transactions changed state");
        atm.withdraw(customer, "C1", "5678", m("70"));
        check(checking.getBalance().equals(m("-50.00")), "overdraft boundary");
        try { atm.withdraw(customer, "C1", "5678", m("0.01")); throw new AssertionError("overdraft exceeded"); }
        catch (InsufficientFundsException expected) { }
        check(checking.applyInterest(m("1")).equals(m("0.00")), "negative balance interest");
        try { savings.deposit(m("0.001")); throw new AssertionError("fractional cent accepted"); }
        catch (IllegalArgumentException expected) { }
        try { savings.getTransactionLog().clear(); throw new AssertionError("mutable log"); }
        catch (UnsupportedOperationException expected) { }
        check(atm.balance(customer, "S1", "1234").equals(m("105.00")), "ATM balance");
        System.out.println("All banking engine tests passed.");
    }
}
