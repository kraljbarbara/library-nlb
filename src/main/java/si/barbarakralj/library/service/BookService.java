package si.barbarakralj.library.service;

import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import si.barbarakralj.library.dto.BookRequest;
import si.barbarakralj.library.dto.BookResponse;
import si.barbarakralj.library.dto.PageResponse;
import si.barbarakralj.library.entity.Book;
import si.barbarakralj.library.entity.Loan;
import si.barbarakralj.library.exception.ServiceException;

import java.util.List;
import java.util.Map;

import static jakarta.ws.rs.core.Response.Status.CONFLICT;
import static jakarta.ws.rs.core.Response.Status.NOT_FOUND;

/**
 * Service layer for book operations.
 * Handles CRUD, pagination, and search with business rule enforcement.
 */
@ApplicationScoped
public class BookService {

    private static final int MAX_PAGE_SIZE = 100;

    @Transactional
    public BookResponse create(BookRequest request) {
        Book book = new Book();
        book.title = request.title();
        book.author = request.author();
        book.isbn = request.isbn();
        book.publicationYear = request.publicationYear();
        book.totalCopies = request.totalCopies();
        book.availableCopies = request.totalCopies();
        book.persist();

        return toResponse(book);
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = Book.findById(id);
        if (book == null) {
            throw new ServiceException("Book not found", NOT_FOUND.getStatusCode());
        }

        // Prevent reducing totalCopies below the number of currently borrowed copies
        int borrowed = book.totalCopies - book.availableCopies;
        if (request.totalCopies() < borrowed) {
            throw new ServiceException("Cannot reduce total copies below currently borrowed count (" + borrowed + ")", CONFLICT.getStatusCode());
        }

        book.title = request.title();
        book.author = request.author();
        book.isbn = request.isbn();
        book.publicationYear = request.publicationYear();
        book.totalCopies = request.totalCopies();
        book.availableCopies = request.totalCopies() - borrowed;

        return toResponse(book);
    }

    /**
     * Deletes a book only if it has no active (unreturned) loans.
     * This is enforced at the service level to provide a clear error message
     * rather than relying on a potential FK constraint violation.
     */
    @Transactional
    public void delete(Long id) {
        Book book = Book.findById(id);
        if (book == null) {
            throw new ServiceException("Book not found", NOT_FOUND.getStatusCode());
        }

        boolean hasActiveLoans = Loan.find("book = ?1 and returnedDate is null", book).firstResult() != null;
        if (hasActiveLoans) {
            throw new ServiceException("Cannot delete book with active loans", CONFLICT.getStatusCode());
        }

        book.delete();
    }

    public BookResponse getById(Long id) {
        Book book = Book.findById(id);
        if (book == null) {
            throw new ServiceException("Book not found", NOT_FOUND.getStatusCode());
        }
        return toResponse(book);
    }

    public PageResponse<BookResponse> list(int page, int size) {
        if (size > MAX_PAGE_SIZE) {
            throw new ServiceException("Page size must not exceed " + MAX_PAGE_SIZE, 400);
        }
        List<Book> books = Book.findAll().page(Page.of(page, size)).list();
        long total = Book.count();
        int totalPages = (int) Math.ceil((double) total / size);

        List<BookResponse> content = books.stream().map(this::toResponse).toList();
        return new PageResponse<>(content, page, size, total, totalPages);
    }

    /**
     * Case-insensitive partial match search by author and/or title.
     * Builds a dynamic JPQL query based on which parameters are provided.
     * Returns all books if neither parameter is given.
     */
    public List<BookResponse> search(String author, String title) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new java.util.LinkedHashMap<>();

        if (author != null && !author.isBlank()) {
            query.append("lower(author) like lower(:author)");
            params.put("author", "%" + author + "%");
        }
        if (title != null && !title.isBlank()) {
            if (!query.isEmpty()) query.append(" and ");
            query.append("lower(title) like lower(:title)");
            params.put("title", "%" + title + "%");
        }

        List<Book> books = params.isEmpty() ? Book.listAll() : Book.list(query.toString(), params);
        return books.stream().map(this::toResponse).toList();
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.id, book.title, book.author, book.isbn,
                book.publicationYear, book.totalCopies, book.availableCopies
        );
    }
}
