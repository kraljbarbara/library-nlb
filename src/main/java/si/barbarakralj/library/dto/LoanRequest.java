package si.barbarakralj.library.dto;

import jakarta.validation.constraints.NotNull;

/** Request body for borrowing a book. References book and member by ID. */
public record LoanRequest(
        @NotNull Long bookId,
        @NotNull Long memberId
) {}
