package si.barbarakralj.library.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import si.barbarakralj.library.dto.LoanRequest;
import si.barbarakralj.library.dto.LoanResponse;
import si.barbarakralj.library.entity.Book;
import si.barbarakralj.library.entity.Loan;
import si.barbarakralj.library.entity.Member;
import si.barbarakralj.library.exception.ServiceException;

import java.time.LocalDate;
import java.util.List;

import static jakarta.ws.rs.core.Response.Status.CONFLICT;
import static jakarta.ws.rs.core.Response.Status.NOT_FOUND;

/**
 * Service layer for loan operations.
 * Enforces business rules: max active loans per member, copy availability,
 * and idempotent returns.
 */
@ApplicationScoped
public class LoanService {

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_PERIOD_DAYS = 14;

    /**
     * Borrows a book for a member. Validates:
     * 1. Book and member exist
     * 2. At least one copy is available
     * 3. Member has not reached the max active loan limit
     * Decrements availableCopies on the book entity.
     */
    @Transactional
    public LoanResponse borrow(LoanRequest request) {
        Book book = Book.findById(request.bookId());
        if (book == null) {
            throw new ServiceException("Book not found", NOT_FOUND.getStatusCode());
        }

        Member member = Member.findById(request.memberId());
        if (member == null) {
            throw new ServiceException("Member not found", NOT_FOUND.getStatusCode());
        }

        if (book.availableCopies <= 0) {
            throw new ServiceException("No available copies of '" + book.title + "'", CONFLICT.getStatusCode());
        }

        long activeLoans = Loan.count("member = ?1 and returnedDate is null", member);
        if (activeLoans >= MAX_ACTIVE_LOANS) {
            throw new ServiceException("Member has reached the maximum of " + MAX_ACTIVE_LOANS + " active loans", CONFLICT.getStatusCode());
        }

        Loan loan = new Loan();
        loan.book = book;
        loan.member = member;
        loan.loanDate = LocalDate.now();
        loan.dueDate = loan.loanDate.plusDays(LOAN_PERIOD_DAYS);
        loan.persist();

        book.availableCopies--;

        return toResponse(loan);
    }

    /**
     * Returns a borrowed book. Sets returnedDate to today and
     * increments the book's availableCopies.
     * Rejects if the loan was already returned.
     */
    @Transactional
    public LoanResponse returnBook(Long id) {
        Loan loan = Loan.findById(id);
        if (loan == null) {
            throw new ServiceException("Loan not found", NOT_FOUND.getStatusCode());
        }

        if (loan.returnedDate != null) {
            throw new ServiceException("Book already returned", CONFLICT.getStatusCode());
        }

        loan.returnedDate = LocalDate.now();
        loan.book.availableCopies++;

        return toResponse(loan);
    }

    /**
     * Lists all active (not yet returned) loans for the given member.
     */
    public List<LoanResponse> listByMember(Long memberId) {
        Member member = Member.findById(memberId);
        if (member == null) {
            throw new ServiceException("Member not found", NOT_FOUND.getStatusCode());
        }

        List<Loan> loans = Loan.list("member = ?1 and returnedDate is null", member);
        return loans.stream().map(this::toResponse).toList();
    }

    private LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.id, loan.book.id, loan.book.title,
                loan.member.id, loan.member.name,
                loan.loanDate, loan.dueDate, loan.returnedDate
        );
    }
}
