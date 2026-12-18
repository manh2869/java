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

    public record SalesHistoryEntry(
            int maLs,
            String maDon,
            Integer maKh,
            String tenKh,
            int maSp,
            String tenSp,
            String loai,
            String size,
            String mauSac,
            int soLuong,
            long donGia,
            long thanhTien,
            java.sql.Timestamp ngayMua) {
    }

    public record ImportLine(int maSp, String tenSp, int quantity, long unitImportPrice) {
    }

    public record ImportResult(long totalAmount, long remainingBudget, int totalQuantity) {
    }

    public record StoreBudget(long balance) {
    }

    public record ImportHistoryEntry(
            int maPhieu,
            String maPhieuThamChieu,
            LocalDate ngayNhap,
            String nhaCungCap,
            String ghiChu,
            int tongSoLuong,
            BigDecimal tongTien,
            Timestamp ngayTao,
            int maSp,
            String tenSp,
            int soLuong,
            BigDecimal giaNhap,
            BigDecimal thanhTien) {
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

    public ImportResult receiveImport(java.time.LocalDate importDate, String supplier,
            String reference, String note, List<ImportLine> lines) throws SQLException {
        long totalAmount = 0;
        int totalQuantity = 0;
        for (ImportLine line : lines) {
            totalAmount += line.unitImportPrice() * (long) line.quantity();
            totalQuantity += line.quantity();
        }

        try (Connection conn = connect_sql.getConnection()) {
            boolean oldAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long budget;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT so_du FROM ngan_sach_cua_hang WHERE id=1 FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy ngân sách cửa hàng.");
                    }
                    budget = rs.getLong("so_du");
                }
                if (totalAmount > budget) {
                    throw new SQLException("Ngân sách cửa hàng không đủ để nhập hàng.");
                }

                int maPhieu;
                String insertHeader = """
                        INSERT INTO phieu_nhap_hang
                        (ma_phieu_tham_chieu, ngay_nhap, nha_cung_cap, ghi_chu, tong_so_luong, tong_tien)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(
                        insertHeader, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, reference);
                    ps.setDate(2, java.sql.Date.valueOf(importDate));
                    ps.setString(3, supplier);
                    ps.setString(4, note);
                    ps.setInt(5, totalQuantity);
                    ps.setBigDecimal(6, BigDecimal.valueOf(totalAmount));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Không thể tạo mã phiếu nhập.");
                        }
                        maPhieu = rs.getInt(1);
                    }
                }

                String insertDetail = """
                        INSERT INTO chi_tiet_nhap_hang
                        (ma_phieu, ma_sp, ten_sp, so_luong, gia_nhap, thanh_tien)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;
                String updateStock = "UPDATE san_pham SET so_luong_ton = so_luong_ton + ? WHERE ma_sp = ?";
                try (PreparedStatement detailPs = conn.prepareStatement(insertDetail);
                        PreparedStatement stockPs = conn.prepareStatement(updateStock)) {
                    for (ImportLine line : lines) {
                        long lineAmount = line.unitImportPrice() * (long) line.quantity();
                        detailPs.setInt(1, maPhieu);
                        detailPs.setInt(2, line.maSp());
                        detailPs.setString(3, line.tenSp());
                        detailPs.setInt(4, line.quantity());
                        detailPs.setBigDecimal(5, BigDecimal.valueOf(line.unitImportPrice()));
                        detailPs.setBigDecimal(6, BigDecimal.valueOf(lineAmount));
                        detailPs.addBatch();

                        stockPs.setInt(1, line.quantity());
                        stockPs.setInt(2, line.maSp());
                        stockPs.addBatch();
                    }
                    detailPs.executeBatch();
                    stockPs.executeBatch();
                }

                long remainingBudget = budget - totalAmount;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ngan_sach_cua_hang SET so_du=? WHERE id=1")) {
                    ps.setLong(1, remainingBudget);
                    ps.executeUpdate();
                }
                conn.commit();
                return new ImportResult(totalAmount, remainingBudget, totalQuantity);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(oldAutoCommit);
            }
        }
    }

    public StoreBudget getStoreBudget() throws SQLException {
        String query = "SELECT so_du FROM ngan_sach_cua_hang WHERE id=1";
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("Không tìm thấy ngân sách cửa hàng.");
            }
            return new StoreBudget(result.getLong("so_du"));
        }
    }

    public List<ImportHistoryEntry> findImportHistory() throws SQLException {
        String query = """
                SELECT ph.ma_phieu, ph.ma_phieu_tham_chieu, ph.ngay_nhap,
                       ph.nha_cung_cap, ph.ghi_chu, ph.tong_so_luong,
                       ph.tong_tien, ph.ngay_tao, ct.ma_sp, ct.ten_sp,
                       ct.so_luong, ct.gia_nhap, ct.thanh_tien
                FROM phieu_nhap_hang ph
                JOIN chi_tiet_nhap_hang ct ON ct.ma_phieu = ph.ma_phieu
                ORDER BY ph.ngay_nhap DESC, ph.ma_phieu DESC, ct.ma_chi_tiet ASC
                """;
        List<ImportHistoryEntry> history = new ArrayList<>();
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                history.add(new ImportHistoryEntry(
                        result.getInt("ma_phieu"),
                        result.getString("ma_phieu_tham_chieu"),
                        result.getDate("ngay_nhap").toLocalDate(),
                        result.getString("nha_cung_cap"),
                        result.getString("ghi_chu"),
                        result.getInt("tong_so_luong"),
                        result.getBigDecimal("tong_tien"),
                        result.getTimestamp("ngay_tao"),
                        result.getInt("ma_sp"),
                        result.getString("ten_sp"),
                        result.getInt("so_luong"),
                        result.getBigDecimal("gia_nhap"),
                        result.getBigDecimal("thanh_tien")));
            }
        }
        return history;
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

    public List<SalesHistoryEntry> findSalesHistory(
            LocalDate fromDate, LocalDate toDate, String keyword) throws SQLException {
        StringBuilder query = new StringBuilder("""
                SELECT ls.ma_ls, ls.ma_don, ls.ma_kh, kh.ho_ten AS ten_kh,
                       ls.ma_sp, ls.ten_sp, ls.loai, ls.size, ls.mau_sac,
                       ls.so_luong, ls.don_gia, ls.thanh_tien, ls.ngay_mua
                FROM lich_su_mua_hang ls
                LEFT JOIN khach_hang kh ON kh.ma_kh = ls.ma_kh
                WHERE 1 = 1
                """);
        List<Object> parameters = new ArrayList<>();
        if (fromDate != null) {
            query.append(" AND ls.ngay_mua >= ?");
            parameters.add(Timestamp.valueOf(fromDate.atStartOfDay()));
        }
        if (toDate != null) {
            query.append(" AND ls.ngay_mua < ?");
            parameters.add(Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
        }
        if (keyword != null && !keyword.isBlank()) {
            query.append("""
                     AND (ls.ten_sp LIKE ? OR COALESCE(kh.ho_ten, '') LIKE ?
                          OR ls.ma_don LIKE ? OR CAST(ls.ma_sp AS CHAR) LIKE ?)
                    """);
            String pattern = "%" + keyword.trim() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        query.append(" ORDER BY ls.ngay_mua DESC, ls.ma_ls DESC");

        List<SalesHistoryEntry> history = new ArrayList<>();
        try (Connection connection = connect_sql.getConnection();
                PreparedStatement statement = connection.prepareStatement(query.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    history.add(new SalesHistoryEntry(
                            result.getInt("ma_ls"),
                            result.getString("ma_don"),
                            result.getObject("ma_kh", Integer.class),
                            result.getString("ten_kh"),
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