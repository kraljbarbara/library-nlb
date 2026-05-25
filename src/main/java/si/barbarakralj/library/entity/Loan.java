package si.barbarakralj.library.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Represents a loan (borrowing event) of a book by a member.
 *
 * A null returnedDate indicates an active (unreturned) loan.
 *vrhbnk
 * Indexes support the most common queries:
 * - (member_id, returnedDate) for listing a member's active loans
 * - (book_id, returnedDate) for checking active loans before book deletion
 * - (member_id) for counting active loans per member
 */
@Entity
@Table(
        name = "loans",
        indexes = {
                @Index(name = "idx_loan_member_returned", columnList = "member_id, returnedDate"),
                @Index(name = "idx_loan_book_returned", columnList = "book_id, returnedDate")
        }
)
public class Loan extends PanacheEntity {

    @ManyToOne(optional = false)
    public Book book;

    @ManyToOne(optional = false)
    public Member member;

    @Column(nullable = false)
    public LocalDate loanDate;

    @Column(nullable = false)
    public LocalDate dueDate;

    /** Null if the book has not yet been returned. */
    public LocalDate returnedDate;
}
