package library;

import java.time.LocalDate;

/**
 * The loan of a copy to a member. The due date is 14 days after the start date.
 */
public class Loan {

    public static final int LOAN_DAYS = 14;

    private final Member member;
    private final Copy copy;
    private final LocalDate startDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Member member, Copy copy, LocalDate startDate) {
        if (member == null || copy == null || startDate == null) {
            throw new IllegalArgumentException("The member, the copy and the start date are required");
        }
        this.member = member;
        this.copy = copy;
        this.startDate = startDate;
        this.dueDate = startDate.plusDays(LOAN_DAYS);
    }

    public Member getMember() {
        return member;
    }

    public Copy getCopy() {
        return copy;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    /** A loan is open while the copy has not been returned. */
    public boolean isOpen() {
        return returnDate == null;
    }

    /** An open loan is late when {@code today} is after the due date. A returned loan is never late. */
    public boolean isLate(LocalDate today) {
        return isOpen() && today.isAfter(dueDate);
    }

    /** Closes the loan; the library calls it when the copy is returned. */
    void close(LocalDate date) {
        if (!isOpen()) {
            throw new IllegalStateException("The loan is already closed");
        }
        this.returnDate = date;
    }

    @Override
    public String toString() {
        return member.getNumber() + " -> " + copy.getInventoryNumber()
                + " (due " + dueDate + (isOpen() ? "" : ", returned " + returnDate) + ")";
    }
}
