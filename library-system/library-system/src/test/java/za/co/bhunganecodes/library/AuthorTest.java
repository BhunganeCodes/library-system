package za.co.bhunganecodes.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import za.co.bhunganecodes.library.model.Author;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TDD tests for {@link Author}.
 *
 * Run with: mvn clean test -Dtest=AuthorTest
 */
@DisplayName("Author")
class AuthorTest {

    private Author author;

    @BeforeEach
    void setUp() {
        author = new Author("Chinua Achebe", 1930);
    }

    @Nested
    @DisplayName("Constructor and accessors")
    class ConstructorTests {

        @Test
        @DisplayName("fullName() returns the name passed to the constructor")
        void fullName_returnsConstructorValue() {
            assertEquals("Chinua Achebe", author.fullName());
        }

        @Test
        @DisplayName("birthYear() returns the year passed to the constructor")
        void birthYear_returnsConstructorValue() {
            assertEquals(1930, author.birthYear());
        }

        @Test
        @DisplayName("Constructor stores name and year independently (two authors do not share state)")
        void constructor_twoInstances_independentState() {
            Author other = new Author("Chimamanda Ngozi Adichie", 1977);
            assertNotEquals(author.fullName(), other.fullName());
            assertNotEquals(author.birthYear(), other.birthYear());
        }
    }

    @Nested
    @DisplayName("updateName()")
    class UpdateNameTests {

        @Test
        @DisplayName("updateName() changes the full name")
        void updateName_changesName() {
            author.updateName("C. Achebe");
            assertEquals("C. Achebe", author.fullName());
        }

        @Test
        @DisplayName("updateName() throws IllegalArgumentException for null")
        void updateName_null_throws() {
            assertThrows(IllegalArgumentException.class, () -> author.updateName(null));
        }

        @Test
        @DisplayName("updateName() throws IllegalArgumentException for blank string")
        void updateName_blank_throws() {
            assertThrows(IllegalArgumentException.class, () -> author.updateName("   "));
        }

        @Test
        @DisplayName("updateName() throws IllegalArgumentException for empty string")
        void updateName_empty_throws() {
            assertThrows(IllegalArgumentException.class, () -> author.updateName(""));
        }

        @Test
        @DisplayName("updateName() does not change birthYear")
        void updateName_doesNotChangeBirthYear() {
            author.updateName("C. Achebe");
            assertEquals(1930, author.birthYear());
        }
    }

    @Nested
    @DisplayName("toString()")
    class ToStringTests {

        @Test
        @DisplayName("toString() matches expected format")
        void toString_format() {
            assertEquals("Chinua Achebe (b. 1930)", author.toString());
        }

        @Test
        @DisplayName("toString() reflects updated name")
        void toString_afterUpdateName() {
            author.updateName("C. Achebe");
            assertEquals("C. Achebe (b. 1930)", author.toString());
        }
    }
}
