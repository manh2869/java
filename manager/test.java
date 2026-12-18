package manager;

import java.sql.*;

public class test {
    public static void main(String[] args) {
        String url = "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly?sslMode=REQUIRED";
        String user = "read_only";
        String pass = "user123"; 


        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT ma_kh, ho_ten, email FROM khach_hang")) {

            while (rs.next()) {
                System.out.println(rs.getInt("ma_kh") + " - " + rs.getString("ho_ten") + " - " + rs.getString("email"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}