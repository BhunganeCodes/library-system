package za.co.bhunganecodes.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import za.co.bhunganecodes.library.model.Author;
import za.co.bhunganecodes.library.model.Book;
import za.co.bhunganecodes.library.model.Loan;
import za.co.bhunganecodes.library.model.Loan.LoanStatus;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TDD tests for {@link Loan}.
 *
 * Run with: mvn clean test -Dtest=LoanTest
 */
@DisplayName("Loan")
class LoanTest {

    private Book book;
    private Loan loan;

    @BeforeEach
    void setUp() {
        Author achebe = new Author("Chinua Achebe", 1930);
        book = new Book("Things Fall Apart", new ArrayList<>(List.of(achebe)), "978-0-435-90554-6", 2);
        loan = new Loan(1, "Thabo", book);
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("loanId() returns the id passed to the constructor")
        void loanId_returnsConstructorValue() {
            assertEquals(1, loan.loanId());
        }

        @Test
        @DisplayName("memberName() returns the name passed to the constructor")
        void memberName_returnsConstructorValue() {
            assertEquals("Thabo", loan.memberName());
        }

        @Test
        @DisplayName("book() returns the book passed to the constructor")
        void book_returnsConstructorValue() {
            assertSame(book, loan.book());
        }

        @Test
        @DisplayName("status is ACTIVE on construction")
        void status_initiallyActive() {
            assertEquals(LoanStatus.ACTIVE, loan.status());
        }

        @Test
        @DisplayName("Constructor calls checkOut(): availableCopies decrements by 1")
        void constructor_callsCheckOut() {
            // book had 2 copies; loan constructor should have called checkOut()
            assertEquals(1, book.availableCopies());
        }
    }

    @Nested
    @DisplayName("returnBook()")
    class ReturnBookTests {

        @Test
        @DisplayName("returnBook() sets status to RETURNED")
        void returnBook_setsStatusReturned() {
            loan.returnBook();
            assertEquals(LoanStatus.RETURNED, loan.status());
        }

        @Test
        @DisplayName("returnBook() calls checkIn(): availableCopies increments by 1")
        void returnBook_callsCheckIn() {
            loan.returnBook();
            assertEquals(2, book.availableCopies());
        }

        @Test
        @DisplayName("returnBook() throws IllegalStateException if called twice")
        void returnBook_twice_throws() {
            loan.returnBook();
            assertThrows(IllegalStateException.class, () -> loan.returnBook());
        }

        @Test
        @DisplayName("returnBook() does not change loanId or memberName")
        void returnBook_doesNotChangeLoanIdOrMemberName() {
            loan.returnBook();
            assertEquals(1, loan.loanId());
            assertEquals("Thabo", loan.memberName());
        }
    }

    @Nested
    @DisplayName("toString()")
    class ToStringTests {

        @Test
        @DisplayName("toString() contains the loan ID")
        void toString_containsLoanId() {
            assertTrue(loan.toString().contains("1"));
        }

        @Test
        @DisplayName("toString() contains the member name")
        void toString_containsMemberName() {
            assertTrue(loan.toString().contains("Thabo"));
        }

        @Test
        @DisplayName("toString() contains the book title")
        void toString_containsBookTitle() {
            assertTrue(loan.toString().contains("Things Fall Apart"));
        }

        @Test
        @DisplayName("toString() contains the status ACTIVE on a fresh loan")
        void toString_containsActiveStatus() {
            assertTrue(loan.toString().contains("ACTIVE"));
        }

        @Test
        @DisplayName("toString() shows RETURNED after returnBook()")
        void toString_afterReturn_showsReturned() {
            loan.returnBook();
            assertTrue(loan.toString().contains("RETURNED"),
                    "Expected 'RETURNED' in: " + loan.toString());
        }
    }
}
