package san_pham_online;

import java.sql.*;

public class sql {
    public static void main(String[] args) {

        String url = "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly?sslMode=REQUIRED";
        String user2 = "user";
        String password2 = "AVNS_4Lolxn3-KyyNMzfeotp";

        String sql = "SELECT * FROM san_pham";

        try (Connection conn = DriverManager.getConnection(url, user2, password2);
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int maSp = rs.getInt("ma_sp");
                String tenSp = rs.getString("ten_sp");
                String loai = rs.getString("loai");
                double gia = rs.getDouble("gia"); // hoặc rs.getBigDecimal("gia")
                String chatLieu = rs.getString("chat_lieu");
                String mauSac = rs.getString("mau_sac");
                String size = rs.getString("size");
                String xuatXu = rs.getString("xuat_xu");
                String thuongHieu = rs.getString("thuong_hieu");
                int soLuongTon = rs.getInt("so_luong_ton");
                String moTa = rs.getString("mo_ta");

                System.out.printf("%d | %s | %s | %.0f | %s | %s | %s | %s | %s | %d | %s%n",
                        maSp, tenSp, loai, gia, chatLieu, mauSac, size, xuatXu, thuongHieu, soLuongTon, moTa);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}