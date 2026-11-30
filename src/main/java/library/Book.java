package library;// edited by the second student

/**
 * A book of the catalogue. Two books are equal when their ISBNs are equal.
 */
public class Book {

    private final String isbn;
    private final String title;
    private final int year;

    public Book(String isbn, String title, int year) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("The ISBN is required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("The title is required");
        }
        this.isbn = isbn;
        this.title = title;
        this.year = year;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book)) {
            return false;
        }
        Book other = (Book) o;
        return isbn.equals(other.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return title + " (" + year + ", ISBN " + isbn + ")";
    }
}
