package san_pham_online;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class query_sql {

    public List<clothes> findAll(String keyword, String loaiFilter) throws SQLException {
        List<clothes> danhSach = new ArrayList<>();
        String safeKeyword = keyword == null ? "" : keyword;
        boolean locTheoLoai = loaiFilter != null && !"Tất cả".equals(loaiFilter);

        StringBuilder query = new StringBuilder(
                "SELECT * FROM san_pham WHERE (ten_sp LIKE ? OR thuong_hieu LIKE ? OR chat_lieu LIKE ?)");
        if (locTheoLoai) {
            query.append(" AND loai = ?");
        }
        query.append(" ORDER BY ma_sp ASC");

        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query.toString())) {
            String kw = "%" + safeKeyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            if (locTheoLoai) {
                ps.setString(4, loaiFilter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(new clothes(
                            rs.getInt("ma_sp"),
                            rs.getString("ten_sp"),
                            rs.getString("loai"),
                            rs.getLong("gia"),
                            rs.getString("chat_lieu"),
                            rs.getString("mau_sac"),
                            rs.getString("size"),
                            rs.getString("xuat_xu"),
                            rs.getString("thuong_hieu"),
                            rs.getInt("so_luong_ton"),
                            rs.getString("mo_ta")));
                }
            }
        }
        return danhSach;
    }

    public void insert(clothes sp) throws SQLException {
        String query = "INSERT INTO san_pham (ten_sp, loai, gia, chat_lieu, mau_sac, size, xuat_xu, thuong_hieu, so_luong_ton, mo_ta) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            setSanPhamParams(ps, sp);
            ps.executeUpdate();
        }
    }

    public void update(clothes sp) throws SQLException {
        String query = "UPDATE san_pham SET ten_sp=?, loai=?, gia=?, chat_lieu=?, mau_sac=?, size=?, xuat_xu=?, thuong_hieu=?, so_luong_ton=?, mo_ta=? "
                + "WHERE ma_sp=?";
        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            setSanPhamParams(ps, sp);
            ps.setInt(11, sp.getMaSp());
            ps.executeUpdate();
        }
    }

    public void delete(int maSp) throws SQLException {
        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM san_pham WHERE ma_sp=?")) {
            ps.setInt(1, maSp);
            ps.executeUpdate();
        }
    }

    public int[] getThongKe() throws SQLException {
        String query = "SELECT COUNT(*) AS tong_sp, SUM(so_luong_ton) AS tong_ton FROM san_pham";
        try (Connection conn = connect_sql.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(query)) {
            if (rs.next()) {
                return new int[] { rs.getInt("tong_sp"), rs.getInt("tong_ton") };
            }
        }
        return new int[] { 0, 0 };
    }

    private void setSanPhamParams(PreparedStatement ps, clothes sp) throws SQLException {
        ps.setString(1, sp.getTenSp());
        ps.setString(2, sp.getLoai());
        ps.setLong(3, sp.getGia());
        ps.setString(4, sp.getChatLieu());
        ps.setString(5, sp.getMauSac());
        ps.setString(6, sp.getSize());
        ps.setString(7, sp.getXuatXu());
        ps.setString(8, sp.getThuongHieu());
        ps.setInt(9, sp.getSoLuongTon());
        ps.setString(10, sp.getMoTa());
    }
}