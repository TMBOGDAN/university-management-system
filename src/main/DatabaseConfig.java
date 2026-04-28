package main;

public class DatabaseConfig {
    public static final String DB_URL = "jdbc:postgresql://localhost:5432/CatalogDB";
    public static final String USER = "postgres";
    public static final String PASS = "matei123";
    public static final String JDBC_DRIVER = "org.postgresql.Driver";

    private DatabaseConfig() {
    }
}
