package za.co.bhunganecodes.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import za.co.bhunganecodes.library.model.Author;
import za.co.bhunganecodes.library.model.Book;
import za.co.bhunganecodes.library.model.Loan;
import za.co.bhunganecodes.library.model.Loan.LoanStatus;
import za.co.bhunganecodes.library.service.AcademicLibrary;
import za.co.bhunganecodes.library.service.Library;
import za.co.bhunganecodes.library.service.PublicLibrary;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TDD tests for {@link Library}, {@link PublicLibrary}, and {@link AcademicLibrary}.
 * <p>
 * Because {@code Library} is abstract, it is tested through its concrete subclasses.
 * </p>
 *
 * Run with: mvn clean test -Dtest=LibraryTest
 */
@DisplayName("Library (via PublicLibrary & AcademicLibrary)")
class LibraryTest {

    private PublicLibrary publicLib;
    private AcademicLibrary academicLib;

    private Book thingsFallApart;
    private Book halfOfAYellowSun;

    @BeforeEach
    void setUp() {
        publicLib   = new PublicLibrary("Johannesburg Public Library");
        academicLib = new AcademicLibrary("Wits University Library");

        thingsFallApart = new Book(
                "Things Fall Apart",
                new ArrayList<>(List.of(new Author("Chinua Achebe", 1930))),
                "978-0-435-90554-6",
                3
        );

        halfOfAYellowSun = new Book(
                "Half of a Yellow Sun",
                new ArrayList<>(List.of(new Author("Chimamanda Ngozi Adichie", 1977))),
                "978-0-007-19448-5",
                2
        );
    }

    // =========================================================================
    // libraryName()
    // =========================================================================
    @Nested
    @DisplayName("libraryName()")
    class LibraryNameTests {

        @Test
        @DisplayName("PublicLibrary returns its name correctly")
        void libraryName_publicLib() {
            assertEquals("Johannesburg Public Library", publicLib.libraryName());
        }

        @Test
        @DisplayName("AcademicLibrary returns its name correctly")
        void libraryName_academicLib() {
            assertEquals("Wits University Library", academicLib.libraryName());
        }
    }

    // =========================================================================
    // Inheritance
    // =========================================================================
    @Nested
    @DisplayName("Inheritance structure")
    class InheritanceTests {

        @Test
        @DisplayName("PublicLibrary is an instance of Library")
        void publicLib_isInstanceOfLibrary() {
            assertInstanceOf(Library.class, publicLib);
        }

        @Test
        @DisplayName("AcademicLibrary is an instance of Library")
        void academicLib_isInstanceOfLibrary() {
            assertInstanceOf(Library.class, academicLib);
        }
    }

    // =========================================================================
    // addBook() & getBook()
    // =========================================================================
    @Nested
    @DisplayName("addBook() and getBook()")
    class CatalogueTests {

        @Test
        @DisplayName("getBook() returns the book after it has been added")
        void getBook_afterAdd() {
            publicLib.addBook(thingsFallApart);
            assertNotNull(publicLib.getBook("978-0-435-90554-6"));
        }

        @Test
        @DisplayName("getBook() returns the correct Book object")
        void getBook_correctObject() {
            publicLib.addBook(thingsFallApart);
            assertSame(thingsFallApart, publicLib.getBook("978-0-435-90554-6"));
        }

        @Test
        @DisplayName("getBook() returns null for an unknown ISBN")
        void getBook_unknownIsbn_returnsNull() {
            assertNull(publicLib.getBook("000-0-000-00000-0"));
        }

        @Test
        @DisplayName("Multiple books can be added and retrieved independently")
        void addBook_multiple() {
            publicLib.addBook(thingsFallApart);
            publicLib.addBook(halfOfAYellowSun);
            assertSame(thingsFallApart,   publicLib.getBook("978-0-435-90554-6"));
            assertSame(halfOfAYellowSun,  publicLib.getBook("978-0-007-19448-5"));
        }
    }

    // =========================================================================
    // getCatalogue()
    // =========================================================================
    @Nested
    @DisplayName("getCatalogue()")
    class GetCatalogueTests {

        @Test
        @DisplayName("Returns empty map when no books have been added")
        void getCatalogue_empty() {
            assertTrue(publicLib.getCatalogue().isEmpty());
        }

        @Test
        @DisplayName("Returns map with correct number of entries after additions")
        void getCatalogue_count() {
            publicLib.addBook(thingsFallApart);
            publicLib.addBook(halfOfAYellowSun);
            assertEquals(2, publicLib.getCatalogue().size());
        }

        @Test
        @DisplayName("Returned map is unmodifiable")
        void getCatalogue_unmodifiable() {
            publicLib.addBook(thingsFallApart);
            assertThrows(UnsupportedOperationException.class,
                    () -> publicLib.getCatalogue().put("hack", thingsFallApart));
        }
    }

    // =========================================================================
    // issueLoan()
    // =========================================================================
    @Nested
    @DisplayName("issueLoan()")
    class IssueLoanTests {

        @BeforeEach
        void addBook() {
            publicLib.addBook(thingsFallApart);
        }

        @Test
        @DisplayName("Returns a non-null Loan")
        void issueLoan_returnsLoan() {
            assertNotNull(publicLib.issueLoan("Thabo", "978-0-435-90554-6"));
        }

        @Test
        @DisplayName("Returned loan has status ACTIVE")
        void issueLoan_statusActive() {
            Loan loan = publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertEquals(LoanStatus.ACTIVE, loan.status());
        }

        @Test
        @DisplayName("Returned loan references the correct member name")
        void issueLoan_correctMember() {
            Loan loan = publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertEquals("Thabo", loan.memberName());
        }

        @Test
        @DisplayName("Returned loan references the correct book")
        void issueLoan_correctBook() {
            Loan loan = publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertEquals("Things Fall Apart", loan.book().title());
        }

        @Test
        @DisplayName("First loan has ID 1")
        void issueLoan_firstId_isOne() {
            Loan loan = publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertEquals(1, loan.loanId());
        }

        @Test
        @DisplayName("Loan IDs increment with each issuance")
        void issueLoan_incrementingIds() {
            Loan l1 = publicLib.issueLoan("Thabo",  "978-0-435-90554-6");
            Loan l2 = publicLib.issueLoan("Naledi", "978-0-435-90554-6");
            Loan l3 = publicLib.issueLoan("Sipho",  "978-0-435-90554-6");
            assertEquals(1, l1.loanId());
            assertEquals(2, l2.loanId());
            assertEquals(3, l3.loanId());
        }

        @Test
        @DisplayName("issueLoan() decrements availableCopies on the book")
        void issueLoan_decrementsAvailable() {
            publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertEquals(2, thingsFallApart.availableCopies());
        }

        @Test
        @DisplayName("Throws IllegalArgumentException for unknown ISBN")
        void issueLoan_unknownIsbn_throws() {
            assertThrows(IllegalArgumentException.class,
                    () -> publicLib.issueLoan("Thabo", "000-0-000-00000-0"));
        }

        @Test
        @DisplayName("Throws IllegalStateException when all copies are already on loan")
        void issueLoan_noCopiesAvailable_throws() {
            publicLib.issueLoan("Thabo",  "978-0-435-90554-6");
            publicLib.issueLoan("Naledi", "978-0-435-90554-6");
            publicLib.issueLoan("Sipho",  "978-0-435-90554-6");
            assertThrows(IllegalStateException.class,
                    () -> publicLib.issueLoan("Fatima", "978-0-435-90554-6"));
        }

        @Test
        @DisplayName("Loan is added to the ledger after issuance")
        void issueLoan_addedToLedger() {
            publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertEquals(1, publicLib.getLoanLedger().size());
        }
    }

    // =========================================================================
    // getLoanLedger()
    // =========================================================================
    @Nested
    @DisplayName("getLoanLedger()")
    class LoanLedgerTests {

        @Test
        @DisplayName("Ledger is empty before any loans are issued")
        void getLoanLedger_initiallyEmpty() {
            assertTrue(publicLib.getLoanLedger().isEmpty());
        }

        @Test
        @DisplayName("Ledger is unmodifiable")
        void getLoanLedger_unmodifiable() {
            publicLib.addBook(thingsFallApart);
            Loan loan = publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertThrows(UnsupportedOperationException.class,
                    () -> publicLib.getLoanLedger().remove(loan));
        }
    }

    // =========================================================================
    // getActiveLoans()
    // =========================================================================
    @Nested
    @DisplayName("getActiveLoans()")
    class ActiveLoansTests {

        @BeforeEach
        void addBook() {
            publicLib.addBook(thingsFallApart);
        }

        @Test
        @DisplayName("Returns empty list when no loans exist")
        void getActiveLoans_empty() {
            assertTrue(publicLib.getActiveLoans().isEmpty());
        }

        @Test
        @DisplayName("Returns all loans when none have been returned")
        void getActiveLoans_allActive() {
            publicLib.issueLoan("Thabo",  "978-0-435-90554-6");
            publicLib.issueLoan("Naledi", "978-0-435-90554-6");
            assertEquals(2, publicLib.getActiveLoans().size());
        }

        @Test
        @DisplayName("Returned loans are excluded from the active list")
        void getActiveLoans_excludesReturned() {
            Loan l1 = publicLib.issueLoan("Thabo",  "978-0-435-90554-6");
            publicLib.issueLoan("Naledi", "978-0-435-90554-6");
            l1.returnBook();
            assertEquals(1, publicLib.getActiveLoans().size());
        }

        @Test
        @DisplayName("Returns empty list when all loans have been returned")
        void getActiveLoans_noneActiveAfterAllReturned() {
            Loan l1 = publicLib.issueLoan("Thabo",  "978-0-435-90554-6");
            Loan l2 = publicLib.issueLoan("Naledi", "978-0-435-90554-6");
            l1.returnBook();
            l2.returnBook();
            assertTrue(publicLib.getActiveLoans().isEmpty());
        }

        @Test
        @DisplayName("getActiveLoans() result is unmodifiable")
        void getActiveLoans_unmodifiable() {
            Loan l1 = publicLib.issueLoan("Thabo", "978-0-435-90554-6");
            assertThrows(UnsupportedOperationException.class,
                    () -> publicLib.getActiveLoans().remove(l1));
        }
    }

    // =========================================================================
    // PublicLibrary — calculateLateFee()
    // =========================================================================
    @Nested
    @DisplayName("PublicLibrary — calculateLateFee()")
    class PublicLateFeeTests {

        @Test
        @DisplayName("3 days late → R6.00 (3 × R2)")
        void publicFee_threeDays() {
            assertEquals(6.0, publicLib.calculateLateFee(3), 0.001);
        }

        @Test
        @DisplayName("7 days late → R14.00 (7 × R2)")
        void publicFee_sevenDays() {
            assertEquals(14.0, publicLib.calculateLateFee(7), 0.001);
        }

        @Test
        @DisplayName("10 days late → R29.00 (7 × R2 + 3 × R5)")
        void publicFee_tenDays() {
            assertEquals(29.0, publicLib.calculateLateFee(10), 0.001);
        }

        @Test
        @DisplayName("1 day late → R2.00")
        void publicFee_oneDay() {
            assertEquals(2.0, publicLib.calculateLateFee(1), 0.001);
        }

        @Test
        @DisplayName("14 days late → R49.00 (7 × R2 + 7 × R5)")
        void publicFee_fourteenDays() {
            assertEquals(49.0, publicLib.calculateLateFee(14), 0.001);
        }
    }

    // =========================================================================
    // AcademicLibrary — calculateLateFee()
    // =========================================================================
    @Nested
    @DisplayName("AcademicLibrary — calculateLateFee()")
    class AcademicLateFeeTests {

        @Test
        @DisplayName("3 days late → R30.00 (3 × R10)")
        void academicFee_threeDays() {
            assertEquals(30.0, academicLib.calculateLateFee(3), 0.001);
        }

        @Test
        @DisplayName("7 days late → R70.00 (7 × R10)")
        void academicFee_sevenDays() {
            assertEquals(70.0, academicLib.calculateLateFee(7), 0.001);
        }

        @Test
        @DisplayName("10 days late → R100.00 (10 × R10)")
        void academicFee_tenDays() {
            assertEquals(100.0, academicLib.calculateLateFee(10), 0.001);
        }

        @Test
        @DisplayName("1 day late → R10.00")
        void academicFee_oneDay() {
            assertEquals(10.0, academicLib.calculateLateFee(1), 0.001);
        }
    }
}
