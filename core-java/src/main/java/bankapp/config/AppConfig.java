package bankapp.config;

public class AppConfig {
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;


    private AppConfig(String dbUrl, String dbUser, String dbPassword) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;

    }

    public static AppConfig fromEnv() {
        return new AppConfig(
                requireEnv("DB_URL"),
                requireEnv("DB_USER"),
                requireEnv("DB_PASSWORD"));
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + name);
        }
        return value;
    }

    public String dbUrl() {
        return dbUrl;
    }

    public String dbUser() {
        return dbUser;
    }

    public String dbPassword() {
        return dbPassword;
    }


}