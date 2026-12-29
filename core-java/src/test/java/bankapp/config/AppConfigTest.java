package bankapp.config;

import org.junit.jupiter.api.Test;

import static com.github.stefanbirkner.systemlambda.SystemLambda.withEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppConfigTest {

    @Test
    void fromEnv_returnsConfigWhenAllVarsSet() throws Exception {
        withEnvironmentVariable("DB_URL", "jdbc:postgresql://localhost/bank")
                .and("DB_USER", "testuser")
                .and("DB_PASSWORD", "testpass")
                .execute(() -> {
                    AppConfig config = AppConfig.fromEnv();

                    assertEquals("jdbc:postgresql://localhost/bank", config.dbUrl());
                    assertEquals("testuser", config.dbUser());
                    assertEquals("testpass", config.dbPassword());
                });
    }

    @Test
    void fromEnv_throwsWhenDbUrlMissing() throws Exception {
        withEnvironmentVariable("DB_USER", "testuser")
                .and("DB_PASSWORD", "testpass")
                .execute(() -> {
                    IllegalStateException exception = assertThrows(
                            IllegalStateException.class,
                            AppConfig::fromEnv
                    );
                    assertTrue(exception.getMessage().contains("DB_URL"));
                });
    }
    @Test
    void fromEnv_throwsWhenDbPasswordIsBlank() throws Exception {
        withEnvironmentVariable("DB_URL", "jdbc:postgresql://localhost/bank")
                .and("DB_USER", "testuser")
                .and("DB_PASSWORD", "   ")
                .execute(() -> {
                    IllegalStateException exception = assertThrows(
                            IllegalStateException.class,
                            AppConfig::fromEnv
                    );
                    assertTrue(exception.getMessage().contains("DB_PASSWORD"));
                });
    }
}