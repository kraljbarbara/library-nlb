package si.barbarakralj.library.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import si.barbarakralj.library.dto.LoanRequest;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class LoanResourceTest extends QuarkusTestBase {

    @Test
    void borrowBook() {
        Long bookId = TestClient.createBook("Loan Test Book", 3);

        LoanRequest request = new LoanRequest(bookId, member1Id);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(request))
                .when().post("/api/loans")
                .then().statusCode(201)
                .body("bookId", equalTo(bookId.intValue()))
                .body("returnedDate", nullValue());
    }

    @Test
    void returnBook() {
        Long bookId = TestClient.createBook("Return Test Book", 2);
        Long loanId = TestClient.borrowBookAndGetId(bookId, member1Id);

        given()
                .contentType(ContentType.JSON)
                .when().post("/api/loans/" + loanId + "/return")
                .then().statusCode(200)
                .body("returnedDate", notNullValue());
    }

    @Test
    void borrowNoAvailableCopies() {
        Long bookId = TestClient.createBook("Single Copy Book", 1);
        TestClient.borrowBook(bookId, member1Id);

        LoanRequest request = new LoanRequest(bookId, member1Id);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(request))
                .when().post("/api/loans")
                .then().statusCode(409)
                .body("error", containsString("No available copies"));
    }

    @Test
    void maxActiveLoans() {
        Long b1 = TestClient.createBook("B1", 1);
        Long b2 = TestClient.createBook("B2", 1);
        Long b3 = TestClient.createBook("B3", 1);
        Long b4 = TestClient.createBook("B4", 1);

        TestClient.borrowBook(b1, member2Id);
        TestClient.borrowBook(b2, member2Id);
        TestClient.borrowBook(b3, member2Id);

        LoanRequest fourth = new LoanRequest(b4, member2Id);
        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(fourth))
                .when().post("/api/loans")
                .then().statusCode(409)
                .body("error", containsString("maximum"));
    }

    @Test
    void listLoansByMember() {
        Long bookId = TestClient.createBook("List Loans Book", 3);
        TestClient.borrowBook(bookId, member1Id);

        given()
                .queryParam("memberId", member1Id)
                .when().get("/api/loans")
                .then().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].memberId", equalTo(member1Id.intValue()));
    }

    @Test
    void deleteBookWithActiveLoans() {
        Long bookId = TestClient.createBook("No Delete", 1);
        TestClient.borrowBook(bookId, member3Id);

        given().when().delete("/api/books/" + bookId)
                .then().statusCode(409)
                .body("error", containsString("active loans"));
    }

    @Test
    void dueDateIsFourteenDaysAfterLoan() {
        Long bookId = TestClient.createBook("Due Date Book", 2);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(new LoanRequest(bookId, member1Id)))
                .when().post("/api/loans")
                .then().statusCode(201)
                .body("loanDate", equalTo(LocalDate.now().toString()))
                .body("dueDate", equalTo(LocalDate.now().plusDays(14).toString()));
    }

    @Test
    void returnAlreadyReturnedBook() {
        Long bookId = TestClient.createBook("Double Return Book", 1);
        Long loanId = TestClient.borrowBookAndGetId(bookId, member1Id);

        given()
                .contentType(ContentType.JSON)
                .when().post("/api/loans/" + loanId + "/return")
                .then().statusCode(200);

        given()
                .contentType(ContentType.JSON)
                .when().post("/api/loans/" + loanId + "/return")
                .then().statusCode(409)
                .body("error", containsString("already returned"));
    }

    @Test
    void borrowNonExistentBook() {
        LoanRequest request = new LoanRequest(9999L, member1Id);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(request))
                .when().post("/api/loans")
                .then().statusCode(404)
                .body("error", containsString("Book not found"));
    }

    @Test
    void borrowNonExistentMember() {
        Long bookId = TestClient.createBook("Ghost Member Book", 1);

        LoanRequest request = new LoanRequest(bookId, 9999L);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(request))
                .when().post("/api/loans")
                .then().statusCode(404)
                .body("error", containsString("Member not found"));
    }

    @Test
    void returningBookRestoresAvailableCopy() {
        Long bookId = TestClient.createBook("Restore Copy Book", 1);

        Long loanId = TestClient.borrowBookAndGetId(bookId, member1Id);

        given()
                .when().get("/api/books/" + bookId)
                .then().statusCode(200)
                .body("availableCopies", equalTo(0));

        given()
                .contentType(ContentType.JSON)
                .when().post("/api/loans/" + loanId + "/return")
                .then().statusCode(200);

        given()
                .when().get("/api/books/" + bookId)
                .then().statusCode(200)
                .body("availableCopies", equalTo(1));
    }

    @Test
    void validationEmptyBody() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when().post("/api/books")
                .then().statusCode(400);
    }
}
