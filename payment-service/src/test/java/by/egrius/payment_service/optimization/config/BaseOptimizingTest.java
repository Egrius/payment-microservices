package by.egrius.payment_service.optimization.config;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;


@ActiveProfiles("generate")
@Testcontainers
public abstract class BaseOptimizingTest {

    protected static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")
            .withReuse(true);;

    static {

        if (!POSTGRES.isRunning()) {
            POSTGRES.start();
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            System.out.println("💡 Container " + POSTGRES.getContainerId() + " is still running!");
            System.out.println("💡 To stop it manually: docker stop " + POSTGRES.getContainerId());
        }));
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");

        System.out.println("🐘 PostgreSQL container: " + POSTGRES.getJdbcUrl());
        System.out.println("🔑 Container ID: " + POSTGRES.getContainerId());
        System.out.println("💡 Container will NOT be stopped after tests!");
    }
}