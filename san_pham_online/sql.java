package san_pham_online;

import java.sql.*;

public class sql {
    public static void main(String[] args) {
        // String user = "avnadmin";
        // String password = "AVNS_148nFVTnoIkgrVL0xFF";

        String url = "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly?sslMode=REQUIRED";
        String user2 = "user";
        String password2 = "AVNS_4Lolxn3-KyyNMzfeotp";

        String selectSql = "SELECT * FROM sinh_vien";

        try (Connection conn = DriverManager.getConnection(url, user2, password2)) {
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(selectSql)) {
                while (rs.next()) {
                    System.out.println(rs.getInt("ma_sv") + " | " + rs.getString("ho_ten")
                            + " | " + rs.getString("gioi_tinh") + " | " + rs.getDate("ngay_sinh")
                            + " | " + rs.getString("khoa") + " | " + rs.getString("que_quan")
                            + " | " + rs.getBigDecimal("diem_tb"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}