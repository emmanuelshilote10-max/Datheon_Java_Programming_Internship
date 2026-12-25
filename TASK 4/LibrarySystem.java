import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/** In-memory library administration with a simple interactive console. */
public class LibrarySystem {
    public static final int DEFAULT_LOAN_DAYS = 14;
    public static final BigDecimal DEFAULT_DAILY_FINE = new BigDecimal("1.00");
    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final BigDecimal dailyFine;

    public LibrarySystem(BigDecimal dailyFine) {
        if (dailyFine == null || dailyFine.signum() < 0) throw new IllegalArgumentException("Daily fine must be non-negative.");
        this.dailyFine = dailyFine;
    }
    public Map<String, Book> getBooks() { return Collections.unmodifiableMap(books); }
    public Map<String, Member> getMembers() { return Collections.unmodifiableMap(members); }
    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book is required.");
        if (books.putIfAbsent(book.getIsbn(), book) != null) throw new IllegalArgumentException("ISBN already exists.");
    }
    public void addMember(Member member) {
        if (member == null) throw new IllegalArgumentException("Member is required.");
        if (members.putIfAbsent(member.getId(), member) != null) throw new IllegalArgumentException("Member ID already exists.");
    }
    public List<Book> search(String title, String author, Boolean available) {
        String t = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);
        String a = author == null ? "" : author.trim().toLowerCase(Locale.ROOT);
        List<Book> result = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(t)
                    && book.getAuthor().toLowerCase(Locale.ROOT).contains(a)
                    && (available == null || book.isAvailable() == available)) result.add(book);
        }
        return result;
    }
    public Loan checkout(String memberId, String isbn, LocalDate checkoutDate, LocalDate dueDate) {
        Member member = member(memberId);
        Book book = book(isbn);
        if (checkoutDate == null || dueDate == null || dueDate.isBefore(checkoutDate))
            throw new IllegalArgumentException("Due date must be on or after checkout date.");
        if (member.getLoans().containsKey(isbn)) throw new IllegalArgumentException("Member already has this title on loan.");
        book.checkoutCopy();
        Loan loan = new Loan(book, checkoutDate, dueDate);
        member.addLoan(loan);
        return loan;
    }
    public ReturnReceipt returnBook(String memberId, String isbn, LocalDate returnDate) {
        Member member = member(memberId);
        Loan loan = member.getLoans().get(isbn);
        if (loan == null) throw new IllegalArgumentException("This member does not have that book on loan.");
        if (returnDate == null || returnDate.isBefore(loan.checkoutDate))
            throw new IllegalArgumentException("Return date cannot be before checkout date.");
        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate, returnDate));
        BigDecimal fine = dailyFine.multiply(BigDecimal.valueOf(overdueDays));
        loan.book.returnCopy();
        member.removeLoan(isbn);
        return new ReturnReceipt(loan, returnDate, overdueDays, fine);
    }
    private Book book(String isbn) {
        Book book = books.get(isbn);
        if (book == null) throw new IllegalArgumentException("Unknown ISBN.");
        return book;
    }
    private Member member(String id) {
        Member member = members.get(id);
        if (member == null) throw new IllegalArgumentException("Unknown member ID.");
        return member;
    }
    public static final class Loan {
        private final Book book;
        private final LocalDate checkoutDate, dueDate;
        private Loan(Book book, LocalDate checkoutDate, LocalDate dueDate) { this.book = book; this.checkoutDate = checkoutDate; this.dueDate = dueDate; }
        public Book getBook() { return book; }
        public LocalDate getCheckoutDate() { return checkoutDate; }
        public LocalDate getDueDate() { return dueDate; }
        @Override public String toString() { return book.getTitle() + " (" + book.getIsbn() + ") | Checked out: " + checkoutDate + " | Due: " + dueDate; }
    }
    public static final class ReturnReceipt {
        private final Loan loan;
        private final LocalDate returnDate;
        private final long overdueDays;
        private final BigDecimal fine;
        private ReturnReceipt(Loan loan, LocalDate returnDate, long overdueDays, BigDecimal fine) { this.loan = loan; this.returnDate = returnDate; this.overdueDays = overdueDays; this.fine = fine; }
        public Loan getLoan() { return loan; }
        public LocalDate getReturnDate() { return returnDate; }
        public long getOverdueDays() { return overdueDays; }
        public BigDecimal getFine() { return fine; }
    }
    /** Load the supplied catalog format, including quoted CSV fields. */
    public void loadCatalog(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null || !header.replace("\uFEFF", "").trim().equalsIgnoreCase("isbn,title,author,genre,year,copies_available"))
                throw new IOException("Unexpected catalog header.");
            String line; int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                try {
                    List<String> fields = parseCsv(line);
                    if (fields.size() != 6) throw new IllegalArgumentException("Expected six fields.");
                    addBook(new Book(fields.get(0), fields.get(1), fields.get(2), Integer.parseInt(fields.get(5).trim())));
                } catch (IllegalArgumentException e) { throw new IOException("Invalid catalog line " + lineNumber + ": " + e.getMessage(), e); }
            }
        }
    }
    private static List<String> parseCsv(String line) {
        List<String> fields = new ArrayList<>(); StringBuilder field = new StringBuilder(); boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { field.append('"'); i++; }
                else quoted = !quoted;
            } else if (c == ',' && !quoted) { fields.add(field.toString()); field.setLength(0); }
            else field.append(c);
        }
        if (quoted) throw new IllegalArgumentException("Unclosed quoted field.");
        fields.add(field.toString()); return fields;
    }
    private static String prompt(Scanner scanner, String text) { System.out.print(text); return scanner.nextLine().trim(); }
    public static void main(String[] args) {
        LibrarySystem library = new LibrarySystem(DEFAULT_DAILY_FINE);
        Path catalog = Paths.get(args.length > 0 ? args[0] : "books_catalog.csv");
        if (Files.exists(catalog)) {
            try { library.loadCatalog(catalog); System.out.println("Loaded " + library.books.size() + " catalog entries."); }
            catch (IOException e) { System.err.println("Could not load catalog: " + e.getMessage()); return; }
        } else System.out.println("Catalog file not found; starting with an empty catalog.");
        System.out.println("Session-only data. Default loan: " + DEFAULT_LOAN_DAYS + " days; daily late fee: " + DEFAULT_DAILY_FINE + ".");
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n1 List/search books  2 Add book  3 Register member  4 Checkout  5 Return  6 List members/loans  0 Exit");
            if (!scanner.hasNextLine()) break;
            String choice = prompt(scanner, "Choice: ");
            try {
                switch (choice) {
                    case "1": {
                        String title = prompt(scanner, "Title contains (blank for any): ");
                        String author = prompt(scanner, "Author contains (blank for any): ");
                        String status = prompt(scanner, "Availability (all/available/checked out): ").toLowerCase(Locale.ROOT);
                        Boolean available;
                        if (status.isEmpty() || status.equals("all")) available = null;
                        else if (status.equals("available")) available = true;
                        else if (status.equals("checked out")) available = false;
                        else throw new IllegalArgumentException("Enter all, available, or checked out.");
                        List<Book> results = library.search(title, author, available);
                        if (results.isEmpty()) System.out.println("No matching books.");
                        for (Book b : results) System.out.println(b);
                        break;
                    }
                    case "2": library.addBook(new Book(prompt(scanner, "ISBN: "), prompt(scanner, "Title: "), prompt(scanner, "Author: "), Integer.parseInt(prompt(scanner, "Number of copies: ")))); System.out.println("Book added."); break;
                    case "3": library.addMember(new Member(prompt(scanner, "Member ID: "), prompt(scanner, "Name: "))); System.out.println("Member registered."); break;
                    case "4": {
                        String id = prompt(scanner, "Member ID: "), isbn = prompt(scanner, "ISBN: ");
                        LocalDate today = LocalDate.now();
                        Loan loan = library.checkout(id, isbn, today, today.plusDays(DEFAULT_LOAN_DAYS));
                        System.out.println("Checked out. " + loan); break;
                    }
                    case "5": {
                        String id = prompt(scanner, "Member ID: "), isbn = prompt(scanner, "ISBN: ");
                        ReturnReceipt receipt = library.returnBook(id, isbn, LocalDate.now());
                        System.out.println("Returned. Overdue days: " + receipt.getOverdueDays() + "; fine: " + receipt.getFine().toPlainString()); break;
                    }
                    case "6":
                        if (library.members.isEmpty()) System.out.println("No registered members.");
                        for (Member m : library.members.values()) { System.out.println(m); for (Loan loan : m.getLoans().values()) System.out.println("  " + loan); } break;
                    case "0": return;
                    default: System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) { System.out.println("Error: " + e.getMessage()); }
            catch (java.util.NoSuchElementException e) { System.out.println("\nInput closed."); return; }
        }
    }
}
