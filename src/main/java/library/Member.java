package library;

/**
 * A member of the library, identified by his or her number.
 */
public class Member {

    private final String number;
    private final String name;

    public Member(String number, String name) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("The member number is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The member name is required");
        }
        this.number = number;
        this.name = name;
    }

    public String getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Member)) {
            return false;
        }
        return number.equals(((Member) o).number);
    }

    @Override
    public int hashCode() {
        return number.hashCode();
    }

    @Override
    public String toString() {
        return number + " - " + name;
    }
}
