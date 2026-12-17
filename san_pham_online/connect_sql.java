package san_pham_online;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class connect_sql {
    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }

    public static Connection getConnection() throws SQLException {
        String url = envOrDefault("DB_URL",
                "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly?sslMode=REQUIRED");
        String user = envOrDefault("DB_USER", "user");
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.trim().isEmpty()) {
            throw new SQLException("Thiếu biến môi trường DB_PASSWORD.");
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
