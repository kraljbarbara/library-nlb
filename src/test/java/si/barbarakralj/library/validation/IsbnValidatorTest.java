package si.barbarakralj.library.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsbnValidatorTest {

    IsbnValidator validator;

    @BeforeEach
    void setUp() {
        validator = new IsbnValidator();
    }

    @Test
    void nullAndBlankAreValid() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("", null));
        assertTrue(validator.isValid("   ", null));
    }

    @Test
    void validIsbn13WithoutHyphens() {
        assertTrue(validator.isValid("9780306406157", null));
    }

    @Test
    void validIsbn13WithHyphens() {
        assertTrue(validator.isValid("978-0-306-40615-7", null));
    }

    @Test
    void validIsbn13WithSpaces() {
        assertTrue(validator.isValid("978 0 306 40615 7", null));
    }

    @Test
    void validIsbn13CheckDigitZero() {
        assertTrue(validator.isValid("9783161484100", null));
    }

    @Test
    void invalidIsbn13WrongCheckDigit() {
        assertFalse(validator.isValid("9780306406158", null));
    }

    @Test
    void validIsbn10WithoutHyphens() {
        assertTrue(validator.isValid("0306406152", null));
    }

    @Test
    void validIsbn10WithHyphens() {
        assertTrue(validator.isValid("0-306-40615-2", null));
    }

    @Test
    void validIsbn10WithXCheckDigit() {
        assertTrue(validator.isValid("080442957X", null));
    }

    @Test
    void validIsbn10WithLowercaseX() {
        assertTrue(validator.isValid("080442957x", null));
    }

    @Test
    void invalidIsbn10WrongCheckDigit() {
        assertFalse(validator.isValid("0306406153", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "12345678901234", "abc", "978-XXX-40615-7"})
    void invalidFormats(String value) {
        assertFalse(validator.isValid(value, null));
    }

    @Test
    void validSeedDataIsbns() {
        assertTrue(validator.isValid("978-961-241-958-5", null));
        assertTrue(validator.isValid("978-961-6597-23-4", null));
        assertTrue(validator.isValid("978-961-00-1234-4", null));
    }
}
