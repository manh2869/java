package manager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public class AccountSettings {
    private static final Path SETTINGS_PATH = Path.of(
            System.getProperty("user.home"), ".fashion-store", "settings.properties");

    private String adminUsername;
    private String adminPassword;
    private String databaseUrl;

    private AccountSettings(String adminUsername, String adminPassword, String databaseUrl) {
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.databaseUrl = databaseUrl;
    }

    public static AccountSettings load() throws IOException {
        Properties properties = new Properties();
        if (Files.exists(SETTINGS_PATH)) {
            try (InputStream input = Files.newInputStream(SETTINGS_PATH)) {
                properties.load(input);
            }
        }

        boolean hasLegacyPassword = !properties.containsKey("admin.password")
                && (properties.containsKey("admin.password.salt")
                        || properties.containsKey("admin.password.hash"));
        String username = hasLegacyPassword
                ? "admin"
                : properties.getProperty("admin.username", "admin").trim();
        String password = properties.getProperty("admin.password", "admin");
        String url = properties.getProperty("database.url", connect_sql.getDefaultUrl()).trim();
        validateSettings(username, password, url);
        return new AccountSettings(username, password, url);
    }

    public String getAdminUsername() {
        return adminUsername;
    }

    public String getDatabaseUrl() {
        return databaseUrl;
    }

    public boolean verifyAdminCredentials(String username, char[] password) {
        return adminUsername.equals(username) && adminPassword.equals(new String(password));
    }

    public void updateAccount(String username, char[] newPassword) throws IOException {
        String normalizedUsername = username == null ? "" : username.trim();
        String nextPassword = newPassword == null || newPassword.length == 0
                ? adminPassword
                : new String(newPassword);
        validateSettings(normalizedUsername, nextPassword, databaseUrl);

        persist(normalizedUsername, nextPassword, databaseUrl);
        adminUsername = normalizedUsername;
        adminPassword = nextPassword;
    }

    public void updateDatabaseUrl(String url) throws IOException {
        String normalizedUrl = url == null ? "" : url.trim();
        validateDatabaseUrl(normalizedUrl);
        persist(adminUsername, adminPassword, normalizedUrl);
        databaseUrl = normalizedUrl;
    }

    private static void validateSettings(String username, String password, String url) {
        validateUsername(username);
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu admin không được để trống.");
        }
        validateDatabaseUrl(url);
    }

    private static void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Tên tài khoản không được để trống.");
        }
    }

    private static void validateDatabaseUrl(String url) {
        if (url == null || !url.startsWith("jdbc:mysql://")
                || url.length() <= "jdbc:mysql://".length()) {
            throw new IllegalArgumentException("URL phải bắt đầu bằng jdbc:mysql://.");
        }
    }

    private static void persist(String username, String password, String url) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("admin.username", username);
        properties.setProperty("admin.password", password);
        properties.setProperty("database.url", url);

        Path directory = SETTINGS_PATH.getParent();
        Files.createDirectories(directory);
        Path temporaryFile = Files.createTempFile(directory, "settings-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporaryFile)) {
                properties.store(output, "Fashion store account settings");
            }
            try {
                Files.move(temporaryFile, SETTINGS_PATH,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaryFile, SETTINGS_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

}
