package si.barbarakralj.library.resource;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import si.barbarakralj.library.dto.BookRequest;
import si.barbarakralj.library.dto.LoanRequest;

import static io.restassured.RestAssured.given;

public class TestClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static String json(Object obj) {
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static BookRequest bookRequest(String title, int totalCopies) {
        return new BookRequest(title, "Test Author", IsbnGenerator.generate(), 2024, totalCopies);
    }

    public static Long createBook(String title, int totalCopies) {
        return createBook(bookRequest(title, totalCopies));
    }

    public static Long createBook(BookRequest request) {
        Number id = given()
                .contentType(ContentType.JSON)
                .body(json(request))
                .when().post("/api/books")
                .then().statusCode(201)
                .extract().path("id");
        return id.longValue();
    }

    public static void borrowBook(Long bookId, Long memberId) {
        given()
                .contentType(ContentType.JSON)
                .body(json(new LoanRequest(bookId, memberId)))
                .when().post("/api/loans")
                .then().statusCode(201);
    }

    public static Long borrowBookAndGetId(Long bookId, Long memberId) {
        Number id = given()
                .contentType(ContentType.JSON)
                .body(json(new LoanRequest(bookId, memberId)))
                .when().post("/api/loans")
                .then().statusCode(201)
                .extract().path("id");
        return id.longValue();
    }
}
