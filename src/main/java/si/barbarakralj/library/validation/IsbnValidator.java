package si.barbarakralj.library.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates ISBN-10 and ISBN-13 numbers.
 *
 * @see <a href="https://www.isbn-international.org/content/isbn-users-manual">ISBN User's Manual (ISO 2108)</a>
 * @see <a href="https://en.wikipedia.org/wiki/International_Standard_Book_Number">Wikipedia: ISBN</a>
 */
public class IsbnValidator implements ConstraintValidator<ISBN, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }

        String digits = value.replace("-", "").replace(" ", "");
        if (digits.length() == 13) {
            return isValidIsbn13(digits);
        }
        if (digits.length() == 10) {
            return isValidIsbn10(digits);
        }
        return false;
    }

    /**
     * ISBN-13 check digit calculation:
     * Sum digits at odd positions × 1 + digits at even positions × 3 (1-indexed).
     * Check digit = (10 - (sum % 10)) % 10.
     *
     * @see <a href="https://www.isbn-international.org/content/isbn-users-manual">Section 5: Check digit calculation</a>
     */
    boolean isValidIsbn13(String digits) {
        if (!digits.chars().allMatch(Character::isDigit)) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int d = digits.charAt(i) - '0';
            sum += (i % 2 == 0) ? d : d * 3;
        }
        int check = (10 - (sum % 10)) % 10;
        return check == digits.charAt(12) - '0';
    }

    /**
     * ISBN-10 check digit calculation:
     * Sum each digit × (10 - position) for positions 1-9.
     * Check digit can be 0-9 or X (representing 10).
     * Valid if total sum is divisible by 11.
     *
     * @see <a href="https://en.wikipedia.org/wiki/International_Standard_Book_Number#ISBN-10_check_digit_calculation">ISBN-10 check digit</a>
     */
    boolean isValidIsbn10(String digits) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            if (!Character.isDigit(digits.charAt(i))) {
                return false;
            }
            sum += (digits.charAt(i) - '0') * (10 - i);
        }
        char last = digits.charAt(9);
        int check = (last == 'X' || last == 'x') ? 10 : last - '0';
        sum += check;
        return sum % 11 == 0;
    }
}
