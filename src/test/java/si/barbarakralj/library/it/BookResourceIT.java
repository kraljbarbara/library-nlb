package si.barbarakralj.library.it;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import si.barbarakralj.library.resource.BookResourceTest;
import si.barbarakralj.library.test.PostgresTestProfile;

@QuarkusTest
@TestProfile(PostgresTestProfile.class)
class BookResourceIT extends BookResourceTest {
}
