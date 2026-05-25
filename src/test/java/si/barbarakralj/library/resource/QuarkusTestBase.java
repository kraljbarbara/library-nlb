package si.barbarakralj.library.resource;

import io.quarkus.hibernate.orm.panache.Panache;
import io.quarkus.narayana.jta.QuarkusTransaction;
import org.junit.jupiter.api.BeforeEach;
import si.barbarakralj.library.entity.Book;
import si.barbarakralj.library.entity.Loan;
import si.barbarakralj.library.entity.Member;

public abstract class QuarkusTestBase {

    protected Long member1Id;
    protected Long member2Id;
    protected Long member3Id;

    @BeforeEach
    void cleanDatabase() {
        QuarkusTransaction.begin();
        try {
            Loan.deleteAll();
            Book.deleteAll();
            Member.deleteAll();

            member1Id = persistMember("Ana Novak", "ana.novak@email.si");
            member2Id = persistMember("Marko Kralj", "marko.kralj@email.si");
            member3Id = persistMember("Maja Zupan", "maja.zupan@email.si");
            QuarkusTransaction.commit();
        } catch (Exception e) {
            QuarkusTransaction.rollback();
            throw e;
        }
    }

    private Long persistMember(String name, String email) {
        Member m = new Member();
        m.name = name;
        m.email = email;
        m.persist();
        m.flush();
        return m.id;
    }
}
