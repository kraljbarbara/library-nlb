package si.barbarakralj.library.it;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import si.barbarakralj.library.resource.LoanResourceTest;
import si.barbarakralj.library.test.PostgresTestProfile;

@QuarkusTest
@TestProfile(PostgresTestProfile.class)
class LoanResourceIT extends LoanResourceTest {
}
