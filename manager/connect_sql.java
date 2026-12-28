package manager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class connect_sql {
    private static final String DEFAULT_URL = "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly?sslMode=REQUIRED";
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin";
    private static final String DEFAULT_USER = "user";
    private static volatile String configuredUrl;
    private static volatile char[] configuredPassword;

    // private static String envOrDefault(String name, String defaultValue) {
    // String value = System.getenv(name);
    // if (value == null) {
    // return defaultValue;
    // }
    // String trimmed = value.trim();
    // return trimmed.isEmpty() ? defaultValue : trimmed;
    // }

    public static String getDefaultUrl() {
        return DEFAULT_URL;
    }

    public static boolean login(String username, char[] adminPassword, String databaseUrl, char[] databasePassword) {
        if (!check(adminPassword)) {
            return false;
        }
        configuredPassword = databasePassword.clone();
        return true;
    }

    private static boolean check(char[] input) {
        if (input.length != ADMIN_PASSWORD.length()) {
            return false;
        }
        for (int i = 0; i < input.length; i++) {
            if (input[i] != ADMIN_PASSWORD.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    public static Connection getConnection() throws SQLException {

        String url = DEFAULT_URL;
        String user = DEFAULT_USER;

        return DriverManager.getConnection(url, user, new String(configuredPassword));
    }

}