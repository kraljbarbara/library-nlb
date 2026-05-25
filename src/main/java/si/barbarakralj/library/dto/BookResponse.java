package si.barbarakralj.library.dto;

/** Response body for book operations. Includes both total and available copy counts. */
public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        Integer publicationYear,
        Integer totalCopies,
        Integer availableCopies
) {}
