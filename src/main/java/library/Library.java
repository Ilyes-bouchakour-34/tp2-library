package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * The library: registers books, copies and members, and manages the loans.
 * <ul>
 *   <li>an unknown number causes an {@link IllegalArgumentException};</li>
 *   <li>a refused operation causes an {@link IllegalStateException}.</li>
 * </ul>
 */
public class Library {

    public static final int MAX_OPEN_LOANS = 5;

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Copy> copies = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    // ---------------------------------------------------------------- registration

    public void addBook(Book book) {
        Objects.requireNonNull(book, "book");
        if (books.containsKey(book.getIsbn())) {
            throw new IllegalStateException("Book already registered: " + book.getIsbn());
        }
        books.put(book.getIsbn(), book);
    }

    public Copy addCopy(String isbn, String inventoryNumber) {
        Book book = findBook(isbn);
        if (copies.containsKey(inventoryNumber)) {
            throw new IllegalStateException("Copy already registered: " + inventoryNumber);
        }
        Copy copy = new Copy(inventoryNumber, book);
        copies.put(inventoryNumber, copy);
        return copy;
    }

    public void registerMember(Member member) {
        Objects.requireNonNull(member, "member");
        if (members.containsKey(member.getNumber())) {
            throw new IllegalStateException("Member already registered: " + member.getNumber());
        }
        members.put(member.getNumber(), member);
    }

    // ---------------------------------------------------------------- queries

    public Book findBook(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        }
        return book;
    }

    public Copy findCopy(String inventoryNumber) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown inventory number: " + inventoryNumber);
        }
        return copy;
    }

    public Member findMember(String memberNumber) {
        Member member = members.get(memberNumber);
        if (member == null) {
            throw new IllegalArgumentException("Unknown member number: " + memberNumber);
        }
        return member;
    }

    public int countOpenLoans(String memberNumber) {
        int count = 0;
        for (Loan loan : loans) {
            if (loan.isOpen() && loan.getMember().getNumber().equals(memberNumber)) {
                count++;
            }
        }
        return count;
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    // ---------------------------------------------------------------- search

    /**
     * Returns the books whose title contains the keyword, ignoring case.
     *
     * @throws IllegalArgumentException if the keyword is null
     */
    public List<Book> searchByTitle(String keyword) {
        if (keyword == null) {
            throw new IllegalArgumentException("The keyword is required");
        }
        String needle = keyword.toLowerCase(Locale.ROOT);
        List<Book> result = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(needle)) {
                result.add(book);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- loans

    /**
     * Lends a copy to a member.
     *
     * @throws IllegalArgumentException if the member or the copy is unknown
     * @throws IllegalStateException    if the copy is not available or the member
     *                                  already has {@value #MAX_OPEN_LOANS} loans in progress
     */
    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Objects.requireNonNull(today, "today");
        Member member = findMember(memberNumber);
        Copy copy = findCopy(inventoryNumber);
        if (!copy.isAvailable()) {
            throw new IllegalStateException("The copy " + inventoryNumber + " is not available");
        }
        if (countOpenLoans(memberNumber) >= MAX_OPEN_LOANS) {
            throw new IllegalStateException("The member " + memberNumber
                    + " already has " + MAX_OPEN_LOANS + " loans in progress");
        }
        Loan loan = new Loan(member, copy, today);
        copy.setAvailable(false);
        loans.add(loan);
        return loan;
    }

    /**
     * Records the return of a copy.
     *
     * @throws IllegalArgumentException if the copy is unknown
     * @throws IllegalStateException    if the copy is not on loan
     */
    public Loan returnCopy(String inventoryNumber, LocalDate today) {
        Objects.requireNonNull(today, "today");
        Copy copy = findCopy(inventoryNumber);
        for (Loan loan : loans) {
            if (loan.isOpen() && loan.getCopy().equals(copy)) {
                loan.close(today);
                copy.setAvailable(true);
                return loan;
            }
        }
        throw new IllegalStateException("The copy " + inventoryNumber + " is not on loan");
    }
}
