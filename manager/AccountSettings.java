package manager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Properties;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AccountSettings {
    private static final int PASSWORD_ITERATIONS = 150_000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH_BITS = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Path SETTINGS_PATH = Path.of(
            System.getProperty("user.home"), ".fashion-store", "settings.properties");

    private String adminUsername;
    private byte[] passwordSalt;
    private byte[] passwordHash;
    private int passwordIterations;
    private String databaseUrl;

    private AccountSettings(String adminUsername, byte[] passwordSalt, byte[] passwordHash,
            int passwordIterations, String databaseUrl) {
        this.adminUsername = adminUsername;
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;
        this.passwordIterations = passwordIterations;
        this.databaseUrl = databaseUrl;
    }

    public static AccountSettings load() throws IOException, GeneralSecurityException {
        Properties properties = new Properties();
        if (Files.exists(SETTINGS_PATH)) {
            try (InputStream input = Files.newInputStream(SETTINGS_PATH)) {
                properties.load(input);
            }
        }

        String username = properties.getProperty("admin.username", "admin").trim();
        String url = properties.getProperty("database.url", connect_sql.getDefaultUrl()).trim();
        validateSettings(username, url);

        String saltValue = properties.getProperty("admin.password.salt");
        String hashValue = properties.getProperty("admin.password.hash");
        if (saltValue == null && hashValue == null) {
            char[] defaultPassword = "admin".toCharArray();
            try {
                PasswordHash password = hashPassword(defaultPassword);
                return new AccountSettings(
                        username, password.salt(), password.hash(), PASSWORD_ITERATIONS, url);
            } finally {
                Arrays.fill(defaultPassword, '\0');
            }
        }
        if (saltValue == null || hashValue == null) {
            throw new IOException("Tệp cấu hình tài khoản không đầy đủ.");
        }

        try {
            byte[] salt = Base64.getDecoder().decode(saltValue);
            byte[] hash = Base64.getDecoder().decode(hashValue);
            int iterations = Integer.parseInt(properties.getProperty(
                    "admin.password.iterations", Integer.toString(PASSWORD_ITERATIONS)));
            if (salt.length != SALT_LENGTH || hash.length != HASH_LENGTH_BITS / 8 || iterations < 1) {
                throw new IOException("Thông tin xác thực trong tệp cấu hình không hợp lệ.");
            }
            return new AccountSettings(username, salt, hash, iterations, url);
        } catch (IllegalArgumentException e) {
            throw new IOException("Tệp cấu hình tài khoản không hợp lệ.", e);
        }
    }

    public String getAdminUsername() {
        return adminUsername;
    }

    public String getDatabaseUrl() {
        return databaseUrl;
    }

    public boolean verifyAdminCredentials(String username, char[] password)
            throws GeneralSecurityException {
        if (!adminUsername.equals(username)) {
            return false;
        }
        byte[] candidateHash = derivePassword(password, passwordSalt, passwordIterations);
        try {
            return MessageDigest.isEqual(passwordHash, candidateHash);
        } finally {
            Arrays.fill(candidateHash, (byte) 0);
        }
    }

    public void updateAccount(String username, char[] newPassword)
            throws IOException, GeneralSecurityException {
        String normalizedUsername = username == null ? "" : username.trim();
        validateUsername(normalizedUsername);

        byte[] nextSalt = passwordSalt;
        byte[] nextHash = passwordHash;
        int nextIterations = passwordIterations;
        if (newPassword != null && newPassword.length > 0) {
            PasswordHash newCredentials = hashPassword(newPassword);
            nextSalt = newCredentials.salt();
            nextHash = newCredentials.hash();
            nextIterations = PASSWORD_ITERATIONS;
        }

        persist(normalizedUsername, nextSalt, nextHash, nextIterations, databaseUrl);
        adminUsername = normalizedUsername;
        passwordSalt = nextSalt;
        passwordHash = nextHash;
        passwordIterations = nextIterations;
    }

    public void updateDatabaseUrl(String url) throws IOException {
        String normalizedUrl = url == null ? "" : url.trim();
        validateDatabaseUrl(normalizedUrl);
        persist(adminUsername, passwordSalt, passwordHash, passwordIterations, normalizedUrl);
        databaseUrl = normalizedUrl;
    }

    private static void validateSettings(String username, String url) {
        validateUsername(username);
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

    private static PasswordHash hashPassword(char[] password) throws GeneralSecurityException {
        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);
        return new PasswordHash(salt, derivePassword(password, salt, PASSWORD_ITERATIONS));
    }

    private static byte[] derivePassword(char[] password, byte[] salt, int iterations)
            throws GeneralSecurityException {
        PBEKeySpec keySpec = new PBEKeySpec(password, salt, iterations, HASH_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(keySpec)
                    .getEncoded();
        } finally {
            keySpec.clearPassword();
        }
    }

    private static void persist(String username, byte[] salt, byte[] hash,
            int iterations, String url) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("admin.username", username);
        properties.setProperty("admin.password.salt", Base64.getEncoder().encodeToString(salt));
        properties.setProperty("admin.password.hash", Base64.getEncoder().encodeToString(hash));
        properties.setProperty("admin.password.iterations", Integer.toString(iterations));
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

    private record PasswordHash(byte[] salt, byte[] hash) {
    }
}
