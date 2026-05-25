package si.barbarakralj.library.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Represents a book in the library.
 * Uses Panache active record pattern with public field access.
 *
 * Indexes optimize the search endpoint queries:
 * - (author, title) composite for combined searches
 * - (author) and (title) individual for single-field searches
 * - isbn unique constraint also creates an implicit unique index
 */
@Entity
@Table(
        uniqueConstraints = @UniqueConstraint(columnNames = "isbn"),
        indexes = {
                @Index(name = "idx_book_author_title", columnList = "author, title"),
                @Index(name = "idx_book_title", columnList = "title")
        }
)
public class Book extends PanacheEntity {

    @Column(nullable = false)
    public String title;

    @Column(nullable = false)
    public String author;

    @Column(nullable = false, unique = true)
    public String isbn;

    @Column(nullable = false)
    public Integer publicationYear;

    @Column(nullable = false)
    public Integer totalCopies;

    @Column(nullable = false)
    public Integer availableCopies;
}
