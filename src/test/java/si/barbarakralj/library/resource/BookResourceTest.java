package si.barbarakralj.library.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import si.barbarakralj.library.dto.BookRequest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class BookResourceTest extends QuarkusTestBase {

    @Test
    void listBooks() {
        TestClient.createBook("Some Book", 3);

        given()
                .when().get("/api/books")
                .then().statusCode(200)
                .body("content.size()", greaterThan(0))
                .body("totalElements", greaterThan(0));
    }

    @Test
    void getBookById() {
        Long bookId = TestClient.createBook("Fetch Me", 1);

        given()
                .when().get("/api/books/" + bookId)
                .then().statusCode(200)
                .body("id", equalTo(bookId.intValue()))
                .body("title", equalTo("Fetch Me"));
    }

    @Test
    void getBookByIdNotFound() {
        given()
                .when().get("/api/books/9999")
                .then().statusCode(404);
    }

    @Test
    void createBook() {
        BookRequest request = new BookRequest("Test Book", "Test Author", IsbnGenerator.generate(), 2024, 5);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(request))
                .when().post("/api/books")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo("Test Book"))
                .body("availableCopies", equalTo(5));
    }

    @Test
    void createBookDuplicateIsbn() {
        String isbn = IsbnGenerator.generate();
        TestClient.createBook(new BookRequest("First", "Author", isbn, 2024, 1));

        BookRequest duplicate = new BookRequest("Duplicate", "Author", isbn, 2024, 1);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(duplicate))
                .when().post("/api/books")
                .then().statusCode(409)
                .body("error", containsString("Duplicate"));
    }

    @Test
    void updateBook() {
        String isbn = IsbnGenerator.generate();
        Long bookId = TestClient.createBook(new BookRequest("Original Title", "Some Author", isbn, 2020, 3));

        BookRequest update = new BookRequest("Updated Title", "Updated Author", isbn, 2020, 5);

        given()
                .contentType(ContentType.JSON)
                .body(TestClient.json(update))
                .when().put("/api/books/" + bookId)
                .then().statusCode(200)
                .body("title", equalTo("Updated Title"))
                .body("availableCopies", equalTo(5));
    }

    @Test
    void deleteBook() {
        Long bookId = TestClient.createBook("To Delete", 1);

        given()
                .when().delete("/api/books/" + bookId)
                .then().statusCode(204);

        given()
                .when().get("/api/books/" + bookId)
                .then().statusCode(404);
    }

    @Test
    void searchByAuthor() {
        TestClient.createBook(new BookRequest("Search Book A", "UniqueSearchAuthor", IsbnGenerator.generate(), 2024, 1));

        given()
                .queryParam("author", "UniqueSearchAuthor")
                .when().get("/api/books/search")
                .then().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].author", equalTo("UniqueSearchAuthor"));
    }

    @Test
    void searchByTitle() {
        TestClient.createBook(new BookRequest("UniqueSearchTitleXYZ", "Author", IsbnGenerator.generate(), 2024, 1));

        given()
                .queryParam("title", "UniqueSearchTitleXYZ")
                .when().get("/api/books/search")
                .then().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].title", containsString("UniqueSearchTitleXYZ"));
    }

    @Test
    void pagination() {
        for (int i = 0; i < 5; i++) {
            TestClient.createBook("Book " + i, 1);
        }

        given()
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when().get("/api/books")
                .then().statusCode(200)
                .body("content.size()", equalTo(2))
                .body("size", equalTo(2))
                .body("totalElements", equalTo(5))
                .body("totalPages", equalTo(3));
    }

    @Test
    void paginationExceedsMaxSize() {
        given()
                .queryParam("page", 0)
                .queryParam("size", 999)
                .when().get("/api/books")
                .then().statusCode(400)
                .body("error", containsString("Page size must not exceed"));
    }
}
