package si.barbarakralj.library.resource;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import si.barbarakralj.library.dto.BookRequest;
import si.barbarakralj.library.dto.BookResponse;
import si.barbarakralj.library.dto.PageResponse;
import si.barbarakralj.library.service.BookService;

import java.util.List;

@Path("/api/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Books", description = "Book CRUD and search operations")
public class BookResource {

    @Inject
    BookService bookService;

    @POST
    @Operation(summary = "Create a new book", description = "Adds a book to the library. ISBN must be unique and valid (ISBN-10 or ISBN-13). Available copies are initialized to totalCopies.")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Book created"),
            @APIResponse(responseCode = "400", description = "Validation error (missing/invalid fields)"),
            @APIResponse(responseCode = "409", description = "Duplicate ISBN")
    })
    public Response create(@Valid BookRequest request) {
        BookResponse book = bookService.create(request);
        return Response.status(Response.Status.CREATED).entity(book).build();
    }

    @GET
    @Operation(summary = "List books", description = "Returns a paginated list of all books in the library.")
    @APIResponse(responseCode = "200", description = "Paginated book list")
    public PageResponse<BookResponse> list(
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") int size) {
        return bookService.list(page, size);
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get book by ID")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Book found"),
            @APIResponse(responseCode = "404", description = "Book not found")
    })
    public BookResponse getById(
            @Parameter(description = "Book ID") @PathParam("id") Long id) {
        return bookService.getById(id);
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update a book", description = "Updates book details. Cannot reduce totalCopies below the number of currently borrowed copies.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Book updated"),
            @APIResponse(responseCode = "400", description = "Validation error"),
            @APIResponse(responseCode = "404", description = "Book not found"),
            @APIResponse(responseCode = "409", description = "Duplicate ISBN or invalid totalCopies")
    })
    public BookResponse update(
            @Parameter(description = "Book ID") @PathParam("id") Long id,
            @Valid BookRequest request) {
        return bookService.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a book", description = "Deletes a book only if it has no active loans.")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Book deleted"),
            @APIResponse(responseCode = "404", description = "Book not found"),
            @APIResponse(responseCode = "409", description = "Book has active loans")
    })
    public Response delete(
            @Parameter(description = "Book ID") @PathParam("id") Long id) {
        bookService.delete(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/search")
    @Operation(summary = "Search books", description = "Search books by author and/or title. Both parameters are optional and use case-insensitive partial matching. Returns all books if no parameters are provided.")
    @APIResponse(responseCode = "200", description = "List of matching books")
    public List<BookResponse> search(
            @Parameter(description = "Author name (partial, case-insensitive)") @QueryParam("author") String author,
            @Parameter(description = "Book title (partial, case-insensitive)") @QueryParam("title") String title) {
        return bookService.search(author, title);
    }
}
