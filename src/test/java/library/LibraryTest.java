package library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryTest {

    private static final String ISBN = "978-0-00-000001-1";
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);

    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.addBook(new Book(ISBN, "Software Engineering", 2016));
        library.addCopy(ISBN, "C-001");
        library.registerMember(new Member("M-01", "First member"));
    }

    /** Adds the copies C-002 ... C-006, so that the library owns six copies. */
    private void addFiveMoreCopies() {
        for (int i = 2; i <= 6; i++) {
            library.addCopy(ISBN, "C-00" + i);
        }
    }

    /** M-01 borrows C-001 ... C-005. */
    private void lendFiveCopies() {
        for (int i = 1; i <= 5; i++) {
            library.lend("M-01", "C-00" + i, DAY);
        }
    }

    // ---------------------------------------------------------------- lending

    @Test
    void lendingMakesTheCopyUnavailable() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(library.findCopy("C-001").isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
    }

    @Test
    void lendingCreatesAnOpenLoanForTheMember() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertTrue(loan.isOpen());
        assertEquals("M-01", loan.getMember().getNumber());
        assertEquals("C-001", loan.getCopy().getInventoryNumber());
        assertEquals(DAY, loan.getStartDate());
        assertNull(loan.getReturnDate());
        assertEquals(1, library.countOpenLoans("M-01"));
    }

    @Test
    void aCopyThatIsNotAvailableCannotBeLent() {
        library.registerMember(new Member("M-02", "Second member"));
        library.lend("M-01", "C-001", DAY);
        assertThrows(IllegalStateException.class, () -> library.lend("M-02", "C-001", DAY));
        assertEquals(0, library.countOpenLoans("M-02"));
    }

    @Test
    void aMemberCannotHaveMoreThanFiveLoansInProgress() {
        addFiveMoreCopies();
        lendFiveCopies();
        assertEquals(5, library.countOpenLoans("M-01"));
        assertThrows(IllegalStateException.class, () -> library.lend("M-01", "C-006", DAY));
        assertTrue(library.findCopy("C-006").isAvailable());
        assertEquals(5, library.countOpenLoans("M-01"));
    }

    @Test
    void aMemberCanBorrowAgainAfterReturningACopy() {
        addFiveMoreCopies();
        lendFiveCopies();
        library.returnCopy("C-001", DAY.plusDays(3));
        Loan loan = library.lend("M-01", "C-006", DAY.plusDays(3));
        assertTrue(loan.isOpen());
        assertEquals(5, library.countOpenLoans("M-01"));
    }

    @Test
    void anUnknownMemberCannotBorrow() {
        assertThrows(IllegalArgumentException.class, () -> library.lend("M-99", "C-001", DAY));
        assertTrue(library.findCopy("C-001").isAvailable());
    }

    @Test
    void anUnknownCopyCannotBeLent() {
        assertThrows(IllegalArgumentException.class, () -> library.lend("M-01", "C-999", DAY));
        assertEquals(0, library.countOpenLoans("M-01"));
    }

    // ---------------------------------------------------------------- returning

    @Test
    void returningACopyClosesTheLoanAndMakesTheCopyAvailable() {
        library.lend("M-01", "C-001", DAY);
        Loan loan = library.returnCopy("C-001", DAY.plusDays(5));
        assertFalse(loan.isOpen());
        assertEquals(DAY.plusDays(5), loan.getReturnDate());
        assertTrue(library.findCopy("C-001").isAvailable());
        assertEquals(0, library.countOpenLoans("M-01"));
    }

    @Test
    void aReturnedCopyCanBeLentAgain() {
        library.registerMember(new Member("M-02", "Second member"));
        library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(1));
        Loan loan = library.lend("M-02", "C-001", DAY.plusDays(2));
        assertTrue(loan.isOpen());
        assertEquals(2, library.getLoans().size());
    }

    @Test
    void returningACopyThatIsNotOnLoanIsRefused() {
        assertThrows(IllegalStateException.class, () -> library.returnCopy("C-001", DAY));
    }

    @Test
    void returningACopyTwiceIsRefused() {
        library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(1));
        assertThrows(IllegalStateException.class, () -> library.returnCopy("C-001", DAY.plusDays(2)));
    }

    @Test
    void returningAnUnknownCopyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> library.returnCopy("C-999", DAY));
    }

    // ---------------------------------------------------------------- late loans

    @Test
    void aLoanIsLateOnlyAfterItsDueDate() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(loan.isLate(DAY));
        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }

    @Test
    void aReturnedLoanIsNeverLate() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(20));
        assertFalse(loan.isLate(DAY.plusDays(30)));
    }

    // ---------------------------------------------------------------- registration

    @Test
    void aCopyNeedsAnExistingBook() {
        assertThrows(IllegalArgumentException.class, () -> library.addCopy("unknown-isbn", "C-002"));
    }

    @Test
    void registeringTheSameBookCopyOrMemberTwiceIsRefused() {
        assertThrows(IllegalStateException.class,
                () -> library.addBook(new Book(ISBN, "Another title", 2020)));
        assertThrows(IllegalStateException.class, () -> library.addCopy(ISBN, "C-001"));
        assertThrows(IllegalStateException.class,
                () -> library.registerMember(new Member("M-01", "Same number")));
    }

    @Test
    void booksWithTheSameIsbnAreEqual() {
        Book first = new Book(ISBN, "Software Engineering", 2016);
        Book sameIsbn = new Book(ISBN, "Another title", 2020);
        Book otherIsbn = new Book("978-0-00-000002-8", "Software Engineering", 2016);
        assertEquals(first, sameIsbn);
        assertEquals(first.hashCode(), sameIsbn.hashCode());
        assertNotEquals(first, otherIsbn);
    }

    // ---------------------------------------------------------------- search

    @Test
    void searchFindsTheBooksWhoseTitleContainsTheKeywordIgnoringCase() {
        library.addBook(new Book("978-0-00-000002-8", "Software Testing", 2019));
        library.addBook(new Book("978-0-00-000003-5", "Databases", 2020));

        List<Book> found = library.searchByTitle("SOFTWARE");

        assertEquals(2, found.size());
        assertTrue(found.contains(library.findBook(ISBN)));
        assertTrue(found.contains(library.findBook("978-0-00-000002-8")));
    }

    @Test
    void searchMatchesAKeywordInsideTheTitle() {
        List<Book> found = library.searchByTitle("engineer");

        assertEquals(1, found.size());
        assertEquals(ISBN, found.get(0).getIsbn());
    }

    @Test
    void searchReturnsAnEmptyListWhenNoTitleMatches() {
        assertTrue(library.searchByTitle("cooking").isEmpty());
    }

    @Test
    void searchWithoutKeywordIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> library.searchByTitle(null));
    }
}