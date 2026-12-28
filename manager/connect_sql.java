package manager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class connect_sql {
    private static final String DEFAULT_URL = "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly?sslMode=REQUIRED";
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin";
    private static volatile String configuredUrl;
    private static volatile char[] configuredPassword;

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null) {
            return defaultValue;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? defaultValue : trimmed;
    }

    public static String getDefaultUrl() {
        return envOrDefault("DB_URL", DEFAULT_URL);
    }

    public static boolean login(
            String username, char[] adminPassword, String databaseUrl, char[] databasePassword) {
        if (adminPassword == null
                || !ADMIN_USERNAME.equals(username == null ? null : username.trim())
                || !isMatchingAdminPassword(adminPassword)) {
            return false;
        }

        String trimmedUrl = databaseUrl == null ? "" : databaseUrl.trim();
        configuredUrl = trimmedUrl.isEmpty() ? null : trimmedUrl;
        configuredPassword = (databasePassword == null || databasePassword.length == 0)
                ? null
                : databasePassword.clone();
        return true;
    }

    private static boolean isMatchingAdminPassword(char[] input) {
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
        String url = configuredUrl == null ? getDefaultUrl() : configuredUrl;
        String user = envOrDefault("DB_USER", "user");
        char[] configured = configuredPassword;
        String envPassword = System.getenv("DB_PASSWORD");
        String password = configured != null
                ? new String(configured)
                : (envPassword == null ? "" : envPassword);
        return DriverManager.getConnection(url, user, password);
    }

    public static void ensureSchema() throws SQLException {
        String createTable = """
                CREATE TABLE IF NOT EXISTS san_pham (
                    ma_sp INT NOT NULL AUTO_INCREMENT,
                    ten_sp VARCHAR(255) NOT NULL,
                    loai VARCHAR(100),
                    gia BIGINT NOT NULL,
                    chat_lieu VARCHAR(100),
                    mau_sac VARCHAR(100),
                    size VARCHAR(50),
                    xuat_xu VARCHAR(100),
                    thuong_hieu VARCHAR(100),
                    so_luong_ton INT NOT NULL DEFAULT 0,
                    mo_ta TEXT,
                    PRIMARY KEY (ma_sp)
                )
                """;
        String createBudgetTable = """
                CREATE TABLE IF NOT EXISTS ngan_sach_cua_hang (
                    id INT NOT NULL PRIMARY KEY,
                    so_du BIGINT NOT NULL DEFAULT 500000000
                )
                """;
        String initBudget = """
                INSERT IGNORE INTO ngan_sach_cua_hang (id, so_du)
                VALUES (1, 500000000)
                """;
        String createImportTable = """
                CREATE TABLE IF NOT EXISTS phieu_nhap_hang (
                    ma_phieu INT NOT NULL AUTO_INCREMENT,
                    ma_phieu_tham_chieu VARCHAR(50),
                    ngay_nhap DATE NOT NULL,
                    nha_cung_cap VARCHAR(255),
                    ghi_chu TEXT,
                    tong_so_luong INT NOT NULL DEFAULT 0,
                    tong_tien DECIMAL(15,0) NOT NULL DEFAULT 0,
                    ngay_tao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (ma_phieu)
                )
                """;
        String createImportDetailTable = """
                CREATE TABLE IF NOT EXISTS chi_tiet_nhap_hang (
                    ma_chi_tiet INT NOT NULL AUTO_INCREMENT,
                    ma_phieu INT NOT NULL,
                    ma_sp INT NOT NULL,
                    ten_sp VARCHAR(255) NOT NULL,
                    so_luong INT NOT NULL,
                    gia_nhap DECIMAL(12,0) NOT NULL,
                    thanh_tien DECIMAL(15,0) NOT NULL,
                    PRIMARY KEY (ma_chi_tiet),
                    CONSTRAINT fk_ctnh_phieu FOREIGN KEY (ma_phieu)
                        REFERENCES phieu_nhap_hang(ma_phieu) ON DELETE CASCADE,
                    CONSTRAINT fk_ctnh_san_pham FOREIGN KEY (ma_sp)
                        REFERENCES san_pham(ma_sp) ON DELETE CASCADE
                )
                """;

        try (Connection connection = getConnection();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(createTable);
            statement.executeUpdate(createBudgetTable);
            statement.executeUpdate(initBudget);
            statement.executeUpdate(createImportTable);
            statement.executeUpdate(createImportDetailTable);
        }
    }
}