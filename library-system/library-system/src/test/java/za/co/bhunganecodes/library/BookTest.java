package za.co.bhunganecodes.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import za.co.bhunganecodes.library.model.Author;
import za.co.bhunganecodes.library.model.Book;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TDD tests for {@link Book}.
 *
 * Run with: mvn clean test -Dtest=BookTest
 */
@DisplayName("Book")
class BookTest {

    private Author achebe;
    private Book book;

    @BeforeEach
    void setUp() {
        achebe = new Author("Chinua Achebe", 1930);
        book = new Book("Things Fall Apart", new ArrayList<>(List.of(achebe)), "978-0-435-90554-6", 3);
    }

    @Nested
    @DisplayName("Constructor and accessors")
    class ConstructorTests {

        @Test
        @DisplayName("title() returns the title passed to the constructor")
        void title_returnsConstructorValue() {
            assertEquals("Things Fall Apart", book.title());
        }

        @Test
        @DisplayName("isbn() returns the ISBN passed to the constructor")
        void isbn_returnsConstructorValue() {
            assertEquals("978-0-435-90554-6", book.isbn());
        }

        @Test
        @DisplayName("totalCopies() returns the total copies passed to the constructor")
        void totalCopies_returnsConstructorValue() {
            assertEquals(3, book.totalCopies());
        }

        @Test
        @DisplayName("availableCopies() equals totalCopies() on construction")
        void availableCopies_initiallyEqualsTotalCopies() {
            assertEquals(book.totalCopies(), book.availableCopies());
        }

        @Test
        @DisplayName("Constructor throws IllegalArgumentException when totalCopies < 1")
        void constructor_zeroCopies_throws() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Book("Bad Book", List.of(achebe), "000", 0));
        }

        @Test
        @DisplayName("Constructor throws IllegalArgumentException when totalCopies is negative")
        void constructor_negativeCopies_throws() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Book("Bad Book", List.of(achebe), "000", -5));
        }
    }

    @Nested
    @DisplayName("authors() — defensive copy")
    class AuthorsDefensiveCopyTests {

        @Test
        @DisplayName("authors() returns a list with the correct authors")
        void authors_returnsCorrectList() {
            assertEquals(1, book.authors().size());
            assertEquals("Chinua Achebe", book.authors().get(0).fullName());
        }

        @Test
        @DisplayName("Mutating the list returned by authors() does not affect the book's internal list")
        void authors_returnedList_isDefensiveCopy() {
            List<Author> returned = book.authors();
            returned.clear();
            assertEquals(1, book.authors().size());
        }

        @Test
        @DisplayName("Mutating the list passed to the constructor does not affect the book's internal list")
        void constructor_inputList_isDefensiveCopy() {
            List<Author> input = new ArrayList<>(List.of(achebe));
            Book b = new Book("Test", input, "111", 1);
            input.clear();
            assertEquals(1, b.authors().size());
        }
    }

    @Nested
    @DisplayName("checkOut()")
    class CheckOutTests {

        @Test
        @DisplayName("checkOut() decrements availableCopies by 1")
        void checkOut_decrementsAvailable() {
            book.checkOut();
            assertEquals(2, book.availableCopies());
        }

        @Test
        @DisplayName("checkOut() can be called up to totalCopies times")
        void checkOut_canBorrowAllCopies() {
            book.checkOut();
            book.checkOut();
            book.checkOut();
            assertEquals(0, book.availableCopies());
        }

        @Test
        @DisplayName("checkOut() throws IllegalStateException when no copies are available")
        void checkOut_noCopiesAvailable_throws() {
            book.checkOut();
            book.checkOut();
            book.checkOut();
            assertThrows(IllegalStateException.class, () -> book.checkOut());
        }

        @Test
        @DisplayName("checkOut() does not change totalCopies")
        void checkOut_doesNotChangeTotalCopies() {
            book.checkOut();
            assertEquals(3, book.totalCopies());
        }
    }

    @Nested
    @DisplayName("checkIn()")
    class CheckInTests {

        @Test
        @DisplayName("checkIn() increments availableCopies by 1 after a checkOut")
        void checkIn_incrementsAvailable() {
            book.checkOut();
            book.checkIn();
            assertEquals(3, book.availableCopies());
        }

        @Test
        @DisplayName("checkIn() throws IllegalStateException when all copies are already available")
        void checkIn_allAvailable_throws() {
            assertThrows(IllegalStateException.class, () -> book.checkIn());
        }
    }

    @Nested
    @DisplayName("toString()")
    class ToStringTests {

        @Test
        @DisplayName("toString() contains the book title")
        void toString_containsTitle() {
            assertTrue(book.toString().contains("Things Fall Apart"));
        }

        @Test
        @DisplayName("toString() contains the author's toString")
        void toString_containsAuthor() {
            assertTrue(book.toString().contains("Chinua Achebe (b. 1930)"));
        }

        @Test
        @DisplayName("toString() contains the ISBN")
        void toString_containsIsbn() {
            assertTrue(book.toString().contains("978-0-435-90554-6"));
        }

        @Test
        @DisplayName("toString() shows correct available/total copies format after a checkOut")
        void toString_showsAvailableAfterCheckOut() {
            book.checkOut();
            assertTrue(book.toString().contains("2/3 available"),
                    "Expected '2/3 available' in: " + book.toString());
        }

        @Test
        @DisplayName("toString() uses ' & ' to join multiple authors")
        void toString_multipleAuthors_joinedWithAmpersand() {
            Author co = new Author("Co-Author", 1980);
            Book multi = new Book("Co-written Book", new ArrayList<>(List.of(achebe, co)), "999", 1);
            assertTrue(multi.toString().contains(" & "),
                    "Expected ' & ' between authors in: " + multi.toString());
        }
    }
}
