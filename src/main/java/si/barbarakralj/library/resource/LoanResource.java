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
import si.barbarakralj.library.dto.LoanRequest;
import si.barbarakralj.library.dto.LoanResponse;
import si.barbarakralj.library.service.LoanService;

import java.util.List;

@Path("/api/loans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Loans", description = "Borrowing and returning books")
public class LoanResource {

    @Inject
    LoanService loanService;

    @POST
    @Operation(summary = "Borrow a book", description = "Creates a new loan for the given book and member. The member must not have more than 3 active loans and the book must have available copies. The due date is automatically set to 14 days from today.")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Book borrowed successfully"),
            @APIResponse(responseCode = "400", description = "Validation error (missing fields)"),
            @APIResponse(responseCode = "404", description = "Book or member not found"),
            @APIResponse(responseCode = "409", description = "No copies available or member has max active loans")
    })
    public Response borrow(@Valid LoanRequest request) {
        LoanResponse loan = loanService.borrow(request);
        return Response.status(Response.Status.CREATED).entity(loan).build();
    }

    @POST
    @Path("/{id}/return")
    @Consumes(MediaType.WILDCARD)
    @Operation(summary = "Return a book", description = "Marks a loan as returned and restores the available copy count for the book.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Book returned successfully"),
            @APIResponse(responseCode = "404", description = "Loan not found"),
            @APIResponse(responseCode = "409", description = "Book already returned")
    })
    public LoanResponse returnBook(
            @Parameter(description = "Loan ID") @PathParam("id") Long id) {
        return loanService.returnBook(id);
    }

    @GET
    @Operation(summary = "List active loans for a member", description = "Returns all loans for the given member that have not yet been returned.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "List of active loans"),
            @APIResponse(responseCode = "404", description = "Member not found")
    })
    public List<LoanResponse> listByMember(
            @Parameter(description = "Member ID", required = true) @QueryParam("memberId") Long memberId) {
        return loanService.listByMember(memberId);
    }
}
