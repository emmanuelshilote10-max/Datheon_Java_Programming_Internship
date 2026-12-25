import java.util.Objects;

/** A catalog entry; availability is determined by the number of copies on loan. */
public class Book {
    private final String isbn, title, author;
    private final int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, int copies) {
        this.isbn = requireText(isbn, "ISBN");
        this.title = requireText(title, "Title");
        this.author = requireText(author, "Author");
        if (copies < 1) throw new IllegalArgumentException("Copies must be positive.");
        this.totalCopies = copies;
        this.availableCopies = copies;
    }
    static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " is required.");
        if (value.trim().isEmpty()) throw new IllegalArgumentException(name + " is required.");
        return value.trim();
    }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public boolean isAvailable() { return availableCopies > 0; }
    public String getStatus() { return isAvailable() ? "Available" : "Checked out"; }
    void checkoutCopy() {
        if (!isAvailable()) throw new IllegalStateException("No copies are available.");
        availableCopies--;
    }
    void returnCopy() {
        if (availableCopies >= totalCopies) throw new IllegalStateException("All copies are already in the library.");
        availableCopies++;
    }
    @Override public String toString() {
        return String.format("%s | %s | %s | %s (%d/%d available)", isbn, title, author, getStatus(), availableCopies, totalCopies);
    }
}
