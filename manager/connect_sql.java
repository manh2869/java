package manager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class connect_sql {
    private static volatile char[] configuredPassword;

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }

    public static void setPassword(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Mật khẩu MySQL không được để trống.");
        }
        configuredPassword = password.clone();
    }

    public static Connection getConnection() throws SQLException {
        String url = envOrDefault("DB_URL",
                "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly?sslMode=REQUIRED");
        String user = envOrDefault("DB_USER", "user");
        char[] configured = configuredPassword;
        String password = configured == null ? System.getenv("DB_PASSWORD") : new String(configured);
        if (password == null || password.trim().isEmpty()) {
            throw new SQLException("Thiếu mật khẩu MySQL. Nhập mật khẩu khi đăng nhập hoặc cấu hình DB_PASSWORD.");
        }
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

        try (Connection connection = getConnection();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(createTable);
        }
    }
}
