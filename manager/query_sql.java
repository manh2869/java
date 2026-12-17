package manager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class query_sql {
    public enum StockFilter {
        ALL,
        IN_STOCK,
        OUT_OF_STOCK
    }

    public record ProductFilter(
            String keyword,
            String category,
            String brand,
            Long minPrice,
            Long maxPrice,
            StockFilter stockFilter) {
    }

    public record ProductFilterOptions(List<String> categories, List<String> brands) {
    }

    public record ProductSales(Integer maSp, String tenSp, long soLuongBan, BigDecimal doanhSo) {
    }

    public record MonthlySalesStats(
            BigDecimal totalRevenue,
            List<ProductSales> productSales,
            List<ProductSales> topProducts,
            Map<LocalDate, BigDecimal> dailySales) {
    }

    public List<clothes> findAll(ProductFilter filter) throws SQLException {
        List<clothes> danhSach = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM san_pham WHERE 1 = 1");
        List<Object> parameters = new ArrayList<>();

        if (filter.keyword() != null && !filter.keyword().isBlank()) {
            query.append(" AND (ten_sp LIKE ? OR thuong_hieu LIKE ? OR chat_lieu LIKE ?)");
            String keyword = "%" + filter.keyword().trim() + "%";
            parameters.add(keyword);
            parameters.add(keyword);
            parameters.add(keyword);
        }
        if (filter.category() != null && !filter.category().isBlank()) {
            query.append(" AND TRIM(loai) = ?");
            parameters.add(filter.category());
        }
        if (filter.brand() != null && !filter.brand().isBlank()) {
            query.append(" AND TRIM(thuong_hieu) = ?");
            parameters.add(filter.brand());
        }
        if (filter.minPrice() != null) {
            query.append(" AND gia >= ?");
            parameters.add(filter.minPrice());
        }
        if (filter.maxPrice() != null) {
            query.append(" AND gia <= ?");
            parameters.add(filter.maxPrice());
        }
        if (filter.stockFilter() == StockFilter.IN_STOCK) {
            query.append(" AND so_luong_ton > 0");
        } else if (filter.stockFilter() == StockFilter.OUT_OF_STOCK) {
            query.append(" AND so_luong_ton <= 0");
        }
        query.append(" ORDER BY ma_sp ASC");

        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(mapProduct(rs));
                }
            }
        }
        return danhSach;
    }

    public clothes findById(int maSp) throws SQLException {
        String query = "SELECT * FROM san_pham WHERE ma_sp = ?";
        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, maSp);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProduct(rs) : null;
            }
        }
    }

    public ProductFilterOptions findProductFilterOptions() throws SQLException {
        String query = """
                SELECT 'CATEGORY' AS option_type, TRIM(loai) AS option_value
                FROM san_pham
                WHERE loai IS NOT NULL AND TRIM(loai) <> ''
                UNION
                SELECT 'BRAND' AS option_type, TRIM(thuong_hieu) AS option_value
                FROM san_pham
                WHERE thuong_hieu IS NOT NULL AND TRIM(thuong_hieu) <> ''
                ORDER BY option_type, option_value
                """;
        List<String> categories = new ArrayList<>();
        List<String> brands = new ArrayList<>();
        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if ("CATEGORY".equals(rs.getString("option_type"))) {
                    categories.add(rs.getString("option_value"));
                } else {
                    brands.add(rs.getString("option_value"));
                }
            }
        }
        return new ProductFilterOptions(List.copyOf(categories), List.copyOf(brands));
    }

    private clothes mapProduct(ResultSet rs) throws SQLException {
        return new clothes(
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
                rs.getString("mo_ta"));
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

    public MonthlySalesStats getMonthlySalesStats(YearMonth month) throws SQLException {
        String query = """
                SELECT 'PRODUCT' AS row_type, ma_sp, ten_sp,
                       SUM(so_luong_ban) AS so_luong_ban,
                       SUM(thanh_tien) AS doanh_so,
                       NULL AS ngay_ban
                FROM doanh_thu
                WHERE ngay_ban >= ? AND ngay_ban < ?
                GROUP BY ma_sp, ten_sp
                UNION ALL
                SELECT 'DAY' AS row_type, NULL AS ma_sp, NULL AS ten_sp,
                       NULL AS so_luong_ban,
                       SUM(thanh_tien) AS doanh_so,
                       ngay_ban
                FROM doanh_thu
                WHERE ngay_ban >= ? AND ngay_ban < ?
                GROUP BY ngay_ban
                """;
        java.sql.Date startDate = java.sql.Date.valueOf(month.atDay(1));
        java.sql.Date endDate = java.sql.Date.valueOf(month.plusMonths(1).atDay(1));
        List<ProductSales> productSales = new ArrayList<>();
        Map<LocalDate, BigDecimal> dailySales = new HashMap<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;

        try (Connection conn = connect_sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setDate(1, startDate);
            ps.setDate(2, endDate);
            ps.setDate(3, startDate);
            ps.setDate(4, endDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal revenue = rs.getBigDecimal("doanh_so");
                    if ("PRODUCT".equals(rs.getString("row_type"))) {
                        ProductSales product = new ProductSales(
                                rs.getObject("ma_sp", Integer.class),
                                rs.getString("ten_sp"),
                                rs.getLong("so_luong_ban"),
                                revenue);
                        productSales.add(product);
                        totalRevenue = totalRevenue.add(revenue);
                    } else {
                        dailySales.put(rs.getDate("ngay_ban").toLocalDate(), revenue);
                    }
                }
            }
        }

        productSales.sort(Comparator.comparing(ProductSales::doanhSo).reversed()
                .thenComparing(Comparator.comparingLong(ProductSales::soLuongBan).reversed())
                .thenComparing(ProductSales::tenSp, String.CASE_INSENSITIVE_ORDER));
        List<ProductSales> topProducts = productSales.stream()
                .sorted(Comparator.comparingLong(ProductSales::soLuongBan).reversed()
                        .thenComparing(ProductSales::doanhSo, Comparator.reverseOrder())
                        .thenComparing(ProductSales::tenSp, String.CASE_INSENSITIVE_ORDER))
                .limit(3)
                .toList();

        return new MonthlySalesStats(
                totalRevenue,
                List.copyOf(productSales),
                topProducts,
                Map.copyOf(dailySales));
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