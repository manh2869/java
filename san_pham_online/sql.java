package san_pham_online;

import java.sql.*;

public class sql {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/quanly";
        String user = "javauser";
        String password = "123456";

        String insertSql = "INSERT INTO students (name, age, email) VALUES (?, ?, ?)";
        String selectSql = "SELECT * FROM students";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // 1. INSERT
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, "Pham Van D");
                ps.setInt(2, 22);
                ps.setString(3, "d@gmail.com");
                int rows = ps.executeUpdate();
                System.out.println("Da them " + rows + " dong");
            }

            // 2. SELECT sau khi insert
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(selectSql)) {
                while (rs.next()) {
                    System.out.println(rs.getInt("id") + " | " + rs.getString("name")
                            + " | " + rs.getInt("age") + " | " + rs.getString("email"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}