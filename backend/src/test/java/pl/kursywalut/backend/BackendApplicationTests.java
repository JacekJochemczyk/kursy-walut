package pl.kursywalut.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(TestPostgresConfig.class)
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }
}