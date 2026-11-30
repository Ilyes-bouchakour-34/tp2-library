package library;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BookTest {

    @Test
    void aBookKeepsItsTitle() {
        assertEquals("Git", new Book("978-0-00-000009-0", "Git", 2020).getTitle());
    }
}