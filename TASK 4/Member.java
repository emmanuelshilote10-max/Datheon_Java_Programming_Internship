import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** A registered borrower and their active loans, keyed by ISBN. */
public class Member {
    private final String id, name;
    private final Map<String, LibrarySystem.Loan> loans = new LinkedHashMap<>();
    public Member(String id, String name) {
        this.id = Book.requireText(id, "Member ID");
        this.name = Book.requireText(name, "Member name");
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public Map<String, LibrarySystem.Loan> getLoans() { return Collections.unmodifiableMap(loans); }
    void addLoan(LibrarySystem.Loan loan) { loans.put(loan.getBook().getIsbn(), loan); }
    void removeLoan(String isbn) { loans.remove(isbn); }
    @Override public String toString() { return id + " | " + name + " | Active loans: " + loans.size(); }
}
