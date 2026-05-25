package si.barbarakralj.library.dto;

import java.time.LocalDate;

/**
 * Response body for loan operations. Denormalizes book title and member name
 * to avoid extra client requests. A null returnedDate means the loan is active.
 */
public record LoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberName,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnedDate
) {}
