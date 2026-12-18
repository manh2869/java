package manager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    public enum CustomerSort {
        DEFAULT,
        TOTAL_SPENT,
        ORDER_COUNT,
        PRODUCT_COUNT,
        RECENT_PURCHASE
    }

    public record CustomerSummary(
            int maKh,
            String hoTen,
            String taiKhoan,
            String soDienThoai,
            String email,
            String diaChi,
            String hangThanhVien,
            Timestamp ngayDangKy,
            int soDonDaMua,
            long tongSanPhamDaMua,
            long tongChiTieu,
            String cacLoaiDaMua,
            Timestamp lanMuaGanNhat) {
    }

    public record PurchaseHistory(
            int maLs,
            String maDon,
            int maSp,
            String tenSp,
            String loai,
            String size,
            String mauSac,
            int soLuong,
            long donGia,
            long thanhTien,
            Timestamp ngayMua) {
    }

    public List<CustomerSummary> findCustomers(String keyword) throws SQLException {
        return findCustomers(keyword, CustomerSort.DEFAULT);
    }

    public List<CustomerSummary> findCustomers(String keyword, CustomerSort sort) throws SQLException {
        String sql = """
                SELECT ma_kh, ho_ten, tai_khoan, so_dien_thoai, email, dia_chi,
                       hang_thanh_vien, ngay_dang_ky, so_don_da_mua,
                       tong_san_pham_da_mua, tong_chi_tieu, cac_loai_da_mua,
                       lan_mua_gan_nhat
                FROM v_quan_ly_khach_hang
                WHERE ? = '' OR ho_ten LIKE ? OR tai_khoan LIKE ? OR so_dien_thoai LIKE ?
                   OR email LIKE ?
                %s
                """;
        String orderBy = switch (sort == null ? CustomerSort.DEFAULT : sort) {
            case TOTAL_SPENT -> "ORDER BY tong_chi_tieu DESC, ma_kh ASC";
            case ORDER_COUNT -> "ORDER BY so_don_da_mua DESC, tong_chi_tieu DESC, ma_kh ASC";
            case PRODUCT_COUNT -> "ORDER BY tong_san_pham_da_mua DESC, tong_chi_tieu DESC, ma_kh ASC";
            case RECENT_PURCHASE -> "ORDER BY lan_mua_gan_nhat DESC, ma_kh ASC";
            case DEFAULT -> "ORDER BY ma_kh ASC";
        };
        sql = sql.formatted(orderBy);
        List<CustomerSummary> customers = new ArrayList<>();
        String value = keyword == null ? "" : keyword.trim();
        String pattern = "%" + value + "%";
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            statement.setString(5, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    customers.add(new CustomerSummary(
                            result.getInt("ma_kh"),
                            result.getString("ho_ten"),
                            result.getString("tai_khoan"),
                            result.getString("so_dien_thoai"),
                            result.getString("email"),
                            result.getString("dia_chi"),
                            result.getString("hang_thanh_vien"),
                            result.getTimestamp("ngay_dang_ky"),
                            result.getInt("so_don_da_mua"),
                            result.getLong("tong_san_pham_da_mua"),
                            result.getLong("tong_chi_tieu"),
                            result.getString("cac_loai_da_mua"),
                            result.getTimestamp("lan_mua_gan_nhat")));
                }
            }
        }
        return customers;
    }

    public List<PurchaseHistory> findPurchaseHistory(int maKh) throws SQLException {
        String sql = """
                SELECT ma_ls, ma_don, ma_sp, ten_sp, loai, size, mau_sac,
                       so_luong, don_gia, thanh_tien, ngay_mua
                FROM lich_su_mua_hang
                WHERE ma_kh = ?
                ORDER BY ngay_mua DESC, ma_ls DESC
                """;
        List<PurchaseHistory> history = new ArrayList<>();
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, maKh);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    history.add(new PurchaseHistory(
                            result.getInt("ma_ls"),
                            result.getString("ma_don"),
                            result.getInt("ma_sp"),
                            result.getString("ten_sp"),
                            result.getString("loai"),
                            result.getString("size"),
                            result.getString("mau_sac"),
                            result.getInt("so_luong"),
                            result.getLong("don_gia"),
                            result.getLong("thanh_tien"),
                            result.getTimestamp("ngay_mua")));
                }
            }
        }
        return history;
    }

    public void insert(CustomerSummary customer) throws SQLException {
        String sql = """
                INSERT INTO khach_hang
                (ho_ten, tai_khoan, so_dien_thoai, email, dia_chi, hang_thanh_vien)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            setCustomerParameters(statement, customer);
            statement.executeUpdate();
        }
    }

    public void update(CustomerSummary customer) throws SQLException {
        String sql = """
                UPDATE khach_hang
                SET ho_ten=?, tai_khoan=?, so_dien_thoai=?, email=?, dia_chi=?, hang_thanh_vien=?
                WHERE ma_kh=?
                """;
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            setCustomerParameters(statement, customer);
            statement.setInt(7, customer.maKh());
            statement.executeUpdate();
        }
    }

    public void delete(int maKh) throws SQLException {
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement("DELETE FROM khach_hang WHERE ma_kh=?")) {
            statement.setInt(1, maKh);
            statement.executeUpdate();
        }
    }

    private void setCustomerParameters(PreparedStatement statement, CustomerSummary customer)
            throws SQLException {
        statement.setString(1, customer.hoTen());
        statement.setString(2, customer.taiKhoan());
        statement.setString(3, customer.soDienThoai());
        statement.setString(4, customer.email());
        statement.setString(5, customer.diaChi());
        statement.setString(6, customer.hangThanhVien());
    }
}
