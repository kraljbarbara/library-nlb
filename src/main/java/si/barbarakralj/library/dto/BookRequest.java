package si.barbarakralj.library.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import si.barbarakralj.library.validation.ISBN;

/**
 * Request body for creating or updating a book.
 * Available copies are derived from totalCopies on creation
 * and recalculated on update based on currently borrowed count.
 */
public record BookRequest(
        @NotBlank String title,
        @NotBlank String author,
        @NotBlank @ISBN String isbn,
        @NotNull Integer publicationYear,
        @NotNull @Min(1) Integer totalCopies
) {}
