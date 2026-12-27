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

    private final String adminUsername;
    private final String adminPassword;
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

        boolean hasStoredPassword = properties.containsKey("admin.password");
        String username = hasStoredPassword
                ? properties.getProperty("admin.username", "admin").trim()
                : "admin";
        String password = properties.getProperty("admin.password", "admin");
        String url = properties.getProperty("database.url", connect_sql.getDefaultUrl()).trim();
        return new AccountSettings(username, password, url);
    }

    public String getDatabaseUrl() {
        return databaseUrl;
    }

    public boolean verifyAdminCredentials(String username, char[] password) {
        return adminUsername.equals(username) && adminPassword.equals(new String(password));
    }

    public void updateDatabaseUrl(String url) throws IOException {
        String normalizedUrl = url == null ? "" : url.trim();
        persist(adminUsername, adminPassword, normalizedUrl);
        databaseUrl = normalizedUrl;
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
