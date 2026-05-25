package si.barbarakralj.library.test;

import io.quarkus.test.junit.QuarkusTestProfile;

import java.util.List;

public class PostgresTestProfile implements QuarkusTestProfile {

    @Override
    public String getConfigProfile() {
        return "postgres";
    }

    @Override
    public List<TestResourceEntry> testResources() {
        return List.of(new TestResourceEntry(PostgresTestResource.class));
    }
}
