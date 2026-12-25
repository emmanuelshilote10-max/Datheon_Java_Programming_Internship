import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Customer {
    private final String customerId;
    private final String name;
    private final List<Account> accounts = new ArrayList<>();
    public Customer(String customerId, String name) {
        if (customerId == null || customerId.trim().isEmpty() || name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Customer ID and name are required.");
        this.customerId = customerId;
        this.name = name;
    }
    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public synchronized void addAccount(Account account) {
        if (account == null) throw new IllegalArgumentException("Account is required.");
        for (Account existing : accounts)
            if (existing.getAccountNumber().equals(account.getAccountNumber()))
                throw new IllegalArgumentException("Duplicate account number.");
        accounts.add(account);
    }
    public synchronized List<Account> getAccounts() {
        return Collections.unmodifiableList(new ArrayList<>(accounts));
    }
    public synchronized Account getAccount(String accountNumber) {
        for (Account account : accounts) if (account.getAccountNumber().equals(accountNumber)) return account;
        throw new IllegalArgumentException("Account not found for customer.");
    }
}
