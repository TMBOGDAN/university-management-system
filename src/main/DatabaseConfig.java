package main;

public class DatabaseConfig {
    public static final String DB_URL = getEnvOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/CatalogDb");
    public static final String USER = getEnvOrDefault("DB_USER", "postgres");
    public static final String PASS = getEnvOrDefault("DB_PASS", "");
    public static final String JDBC_DRIVER = "org.postgresql.Driver";

    private DatabaseConfig() {
    }

    private static String getEnvOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value;
    }
}
