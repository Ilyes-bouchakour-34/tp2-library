package library;

/**
 * A physical copy of a book, identified by its inventory number.
 * A copy is available unless it is currently on loan.
 */
public class Copy {

    private final String inventoryNumber;
    private final Book book;
    private boolean available = true;

    public Copy(String inventoryNumber, Book book) {
        if (inventoryNumber == null || inventoryNumber.isBlank()) {
            throw new IllegalArgumentException("The inventory number is required");
        }
        if (book == null) {
            throw new IllegalArgumentException("The book is required");
        }
        this.inventoryNumber = inventoryNumber;
        this.book = book;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public Book getBook() {
        return book;
    }

    public boolean isAvailable() {
        return available;
    }

    /** Only the library changes the availability (lend / return). */
    void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return inventoryNumber + " - " + book.getTitle();
    }
}
