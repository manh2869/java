package san_pham_online;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.DecimalFormat;

public class fornt extends JFrame {
    private static final Color CANVAS = new Color(244, 246, 243);
    private static final Color SURFACE = new Color(250, 250, 247);
    private static final Color TEXT = new Color(39, 52, 46);
    private static final Color MUTED_TEXT = new Color(99, 112, 107);
    private static final Color BORDER = new Color(216, 223, 217);
    private static final Color INPUT_BACKGROUND = new Color(232, 240, 234);
    private static final Color SELECTION = new Color(221, 233, 226);

    // Các ô nhập liệu khớp với 11 cột trong bảng san_pham
    private JTextField txtMaSP, txtTenSP, txtGia, txtChatLieu, txtMauSac, txtSize, txtXuatXu, txtThuongHieu,
            txtSoLuongTon, txtTimKiem;
    private JComboBox<String> cbLoai, cbLocLoai;
    private JTextArea txtMoTa;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi;
    private JTable table;
    private DefaultTableModel tableModel;
    private DecimalFormat df = new DecimalFormat("#,###");

    public fornt() {
        setTitle("Phần Mềm Quản Lý Cửa Hàng Quần Áo");
        setSize(1280, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CANVAS);

        // 1. SIDEBAR BÊN TRÁI
        add(createSidebar(), BorderLayout.WEST);

        // 2. NỘI DUNG CHÍNH BÊN PHẢI
        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setBackground(CANVAS);
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        mainContent.add(createFormPanel(), BorderLayout.NORTH);
        mainContent.add(createTablePanel(), BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);

        // Load dữ liệu từ bảng san_pham trong MySQL
        try {
            sql.ensureSchema();
            loadDataToTable("", "Tất cả");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Không thể kết nối hoặc khởi tạo cơ sở dữ liệu:\n" + e.getMessage(),
                    "Lỗi Cơ Sở Dữ Liệu",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBackground(new Color(231, 236, 232));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel lblBrand = new JLabel("FASHION STORE");
        lblBrand.setForeground(TEXT);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Hệ Thống Quản Lý Kho");
        lblSub.setForeground(MUTED_TEXT);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(lblSub);
        sidebar.add(Box.createRigidArea(new Dimension(0, 35)));

        JButton btnMenuSP = createMenuButton("Quản Lý Sản Phẩm", true);
        JButton btnMenuThongKe = createMenuButton("Thống Kê Tồn Kho", false);
        JButton btnThoat = createMenuButton("Thoát Chương Trình", false);
        btnThoat.setBackground(new Color(241, 224, 219));

        btnMenuThongKe.addActionListener(e -> thongKeNhanh());
        btnThoat.addActionListener(e -> System.exit(0));

        sidebar.add(btnMenuSP);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(btnMenuThongKe);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnThoat);

        return sidebar;
    }

    private JButton createMenuButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(180, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(TEXT);
        btn.setBackground(active ? new Color(207, 223, 214) : new Color(231, 236, 232));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createFormPanel() {
        JPanel container = new JPanel(new BorderLayout(15, 10));
        container.setBackground(SURFACE);
        container.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER),
                " Thông Tin Sản Phẩm Quần Áo ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), TEXT));

        // Lưới nhập liệu 5 hàng x 4 cột
        JPanel fieldsPanel = new JPanel(new GridLayout(5, 4, 12, 8));
        fieldsPanel.setBackground(SURFACE);
        fieldsPanel.setBorder(new EmptyBorder(10, 15, 10, 10));

        txtMaSP = new JTextField();
        txtMaSP.setEditable(false);
        txtMaSP.setBackground(new Color(239, 242, 238));
        txtMaSP.setForeground(MUTED_TEXT);
        txtMaSP.setToolTipText("Mã SP tự động tăng trong MySQL");

        txtTenSP = new JTextField();
        styleTextField(txtTenSP);
        cbLoai = new JComboBox<>(new String[] {
                "Áo thun", "Áo sơ mi", "Áo polo", "Áo khoác", "Áo hoodie", "Áo len", "Áo blazer", "Áo tank top",
                "Quần jeans", "Quần kaki", "Quần short", "Quần tây", "Quần jogger", "Quần legging",
                "Váy", "Đầm", "Chân váy"
        });
        cbLoai.setEditable(true);
        cbLoai.setBackground(INPUT_BACKGROUND);
        cbLoai.setForeground(TEXT);
        if (cbLoai.getEditor().getEditorComponent() instanceof JTextField editorField) {
            styleTextField(editorField);
        }

        txtGia = new JTextField();
        styleTextField(txtGia);
        txtChatLieu = new JTextField();
        styleTextField(txtChatLieu);
        txtMauSac = new JTextField();
        styleTextField(txtMauSac);
        txtSize = new JTextField();
        styleTextField(txtSize);
        txtXuatXu = new JTextField();
        styleTextField(txtXuatXu);
        txtThuongHieu = new JTextField();
        styleTextField(txtThuongHieu);
        txtSoLuongTon = new JTextField();
        styleTextField(txtSoLuongTon);

        fieldsPanel.add(new JLabel("Mã SP (Tự động):"));
        fieldsPanel.add(txtMaSP);
        fieldsPanel.add(new JLabel("Tên sản phẩm (*):"));
        fieldsPanel.add(txtTenSP);
        fieldsPanel.add(new JLabel("Loại quần áo:"));
        fieldsPanel.add(cbLoai);
        fieldsPanel.add(new JLabel("Giá bán (VNĐ) (*):"));
        fieldsPanel.add(txtGia);
        fieldsPanel.add(new JLabel("Chất liệu:"));
        fieldsPanel.add(txtChatLieu);
        fieldsPanel.add(new JLabel("Màu sắc:"));
        fieldsPanel.add(txtMauSac);
        fieldsPanel.add(new JLabel("Kích cỡ (Size):"));
        fieldsPanel.add(txtSize);
        fieldsPanel.add(new JLabel("Số lượng tồn (*):"));
        fieldsPanel.add(txtSoLuongTon);
        fieldsPanel.add(new JLabel("Thương hiệu:"));
        fieldsPanel.add(txtThuongHieu);
        fieldsPanel.add(new JLabel("Xuất xứ:"));
        fieldsPanel.add(txtXuatXu);

        // Khu vực Mô tả bên phải
        JPanel descPanel = new JPanel(new BorderLayout(5, 5));
        descPanel.setBackground(SURFACE);
        descPanel.setBorder(new EmptyBorder(10, 5, 10, 15));
        descPanel.setPreferredSize(new Dimension(280, 180));

        descPanel.add(new JLabel("Mô tả chi tiết sản phẩm:"), BorderLayout.NORTH);
        txtMoTa = new JTextArea(5, 20);
        txtMoTa.setBackground(INPUT_BACKGROUND);
        txtMoTa.setForeground(TEXT);
        txtMoTa.setCaretColor(TEXT);
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        txtMoTa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descPanel.add(new JScrollPane(txtMoTa), BorderLayout.CENTER);

        // Thanh nút chức năng
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        actionPanel.setBackground(new Color(239, 242, 238));

        btnThem = createActionButton("Thêm Mới", new Color(216, 232, 220));
        btnSua = createActionButton("Cập Nhật", new Color(241, 232, 210));
        btnXoa = createActionButton("Xóa", new Color(241, 222, 217));
        btnLamMoi = createActionButton("Làm Mới Form", new Color(228, 232, 228));

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);

        btnThem.addActionListener(e -> themSanPham());
        btnSua.addActionListener(e -> suaSanPham());
        btnXoa.addActionListener(e -> xoaSanPham());
        btnLamMoi.addActionListener(e -> lamMoiForm());

        container.add(fieldsPanel, BorderLayout.CENTER);
        container.add(descPanel, BorderLayout.EAST);
        container.add(actionPanel, BorderLayout.SOUTH);

        return container;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(TEXT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(130, 34));
        return btn;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(SURFACE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Thanh tìm kiếm & Lọc
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(SURFACE);

        searchPanel.add(new JLabel("Tìm tên / thương hiệu / chất liệu:"));
        txtTimKiem = new JTextField(22);
        styleTextField(txtTimKiem);
        searchPanel.add(txtTimKiem);

        searchPanel.add(new JLabel("Lọc theo Loại:"));
        cbLocLoai = new JComboBox<>(new String[] {
                "Tất cả", "Áo thun", "Áo sơ mi", "Áo polo", "Áo khoác", "Áo hoodie", "Áo len", "Áo blazer",
                "Áo tank top",
                "Quần jeans", "Quần kaki", "Quần short", "Quần tây", "Quần jogger", "Quần legging",
                "Váy", "Đầm", "Chân váy"
        });
        searchPanel.add(cbLocLoai);

        JButton btnTim = new JButton("Tìm Kiếm");
        btnTim.setBackground(new Color(221, 231, 224));
        btnTim.setForeground(TEXT);
        btnTim.setFocusPainted(false);
        btnTim.addActionListener(
                e -> loadDataToTable(txtTimKiem.getText().trim(), cbLocLoai.getSelectedItem().toString()));
        searchPanel.add(btnTim);

        // Bảng 11 cột khớp 100% với MySQL
        String[] columns = {
                "Mã SP", "Tên Sản Phẩm", "Loại", "Giá (VNĐ)", "Chất Liệu",
                "Màu Sắc", "Size", "Xuất Xứ", "Thương Hiệu", "Tồn Kho", "Mô Tả"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setBackground(INPUT_BACKGROUND);
        table.setForeground(TEXT);
        table.setGridColor(new Color(232, 236, 231));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setBackground(new Color(239, 242, 238));
        table.getTableHeader().setForeground(TEXT);

        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(10).setPreferredWidth(200);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtMaSP.setText(getVal(row, 0));
                    txtTenSP.setText(getVal(row, 1));
                    cbLoai.setSelectedItem(getVal(row, 2));
                    txtGia.setText(getVal(row, 3).replace(",", ""));
                    txtChatLieu.setText(getVal(row, 4));
                    txtMauSac.setText(getVal(row, 5));
                    txtSize.setText(getVal(row, 6));
                    txtXuatXu.setText(getVal(row, 7));
                    txtThuongHieu.setText(getVal(row, 8));
                    txtSoLuongTon.setText(getVal(row, 9));
                    txtMoTa.setText(getVal(row, 10));
                }
            }
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(INPUT_BACKGROUND);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
    }

    private String getVal(int row, int col) {
        Object val = tableModel.getValueAt(row, col);
        return val == null ? "" : val.toString();
    }

    // --- XỬ LÝ CRUD TRÊN BẢNG san_pham ---

    private void loadDataToTable(String keyword, String loaiFilter) {
        tableModel.setRowCount(0);
        StringBuilder query = new StringBuilder(
                "SELECT * FROM san_pham WHERE (ten_sp LIKE ? OR thuong_hieu LIKE ? OR chat_lieu LIKE ?)");
        if (!"Tất cả".equals(loaiFilter)) {
            query.append(" AND loai = ?");
        }
        query.append(" ORDER BY ma_sp ASC");

        try (Connection conn = sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query.toString())) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            if (!"Tất cả".equals(loaiFilter)) {
                ps.setString(4, loaiFilter);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("ma_sp"),
                        rs.getString("ten_sp"),
                        rs.getString("loai"),
                        df.format(rs.getLong("gia")),
                        rs.getString("chat_lieu"),
                        rs.getString("mau_sac"),
                        rs.getString("size"),
                        rs.getString("xuat_xu"),
                        rs.getString("thuong_hieu"),
                        rs.getInt("so_luong_ton"),
                        rs.getString("mo_ta")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void themSanPham() {
        if (txtTenSP.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên sản phẩm!");
            return;
        }
        String query = "INSERT INTO san_pham (ten_sp, loai, gia, chat_lieu, mau_sac, size, xuat_xu, thuong_hieu, so_luong_ton, mo_ta) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, txtTenSP.getText().trim());
            ps.setString(2, cbLoai.getSelectedItem().toString().trim());
            ps.setLong(3, Long.parseLong(txtGia.getText().trim()));
            ps.setString(4, txtChatLieu.getText().trim());
            ps.setString(5, txtMauSac.getText().trim());
            ps.setString(6, txtSize.getText().trim());
            ps.setString(7, txtXuatXu.getText().trim());
            ps.setString(8, txtThuongHieu.getText().trim());
            ps.setInt(9, Integer.parseInt(txtSoLuongTon.getText().trim()));
            ps.setString(10, txtMoTa.getText().trim());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm mới thành công!");
            lamMoiForm();
            loadDataToTable("", "Tất cả");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Giá bán và Số lượng tồn phải nhập số nguyên hợp lệ!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm sản phẩm: " + e.getMessage());
        }
    }

    private void suaSanPham() {
        if (txtMaSP.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng trong bảng bên dưới để cập nhật!");
            return;
        }
        String query = "UPDATE san_pham SET ten_sp=?, loai=?, gia=?, chat_lieu=?, mau_sac=?, size=?, xuat_xu=?, thuong_hieu=?, so_luong_ton=?, mo_ta=? WHERE ma_sp=?";
        try (Connection conn = sql.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, txtTenSP.getText().trim());
            ps.setString(2, cbLoai.getSelectedItem().toString().trim());
            ps.setLong(3, Long.parseLong(txtGia.getText().trim()));
            ps.setString(4, txtChatLieu.getText().trim());
            ps.setString(5, txtMauSac.getText().trim());
            ps.setString(6, txtSize.getText().trim());
            ps.setString(7, txtXuatXu.getText().trim());
            ps.setString(8, txtThuongHieu.getText().trim());
            ps.setInt(9, Integer.parseInt(txtSoLuongTon.getText().trim()));
            ps.setString(10, txtMoTa.getText().trim());
            ps.setInt(11, Integer.parseInt(txtMaSP.getText().trim()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
            lamMoiForm();
            loadDataToTable("", "Tất cả");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + e.getMessage());
        }
    }

    private void xoaSanPham() {
        if (txtMaSP.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa trên bảng!");
            return;
        }
        int maSP = Integer.parseInt(txtMaSP.getText().trim());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa sản phẩm [" + txtTenSP.getText() + "] (Mã: " + maSP + ")?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = sql.getConnection();
                    PreparedStatement ps = conn.prepareStatement("DELETE FROM san_pham WHERE ma_sp=?")) {
                ps.setInt(1, maSP);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Đã xóa sản phẩm!");
                lamMoiForm();
                loadDataToTable("", "Tất cả");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa: " + e.getMessage());
            }
        }
    }

    private void thongKeNhanh() {
        try (Connection conn = sql.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st
                        .executeQuery("SELECT COUNT(*) AS tong_sp, SUM(so_luong_ton) AS tong_ton FROM san_pham")) {
            if (rs.next()) {
                JOptionPane.showMessageDialog(this,
                        "THỐNG KÊ KHO HÀNG HIỆN TẠI:\n" +
                                "- Tổng số mẫu sản phẩm: " + rs.getInt("tong_sp") + " mẫu\n" +
                                "- Tổng số lượng quần áo trong kho: " + rs.getInt("tong_ton") + " chiếc",
                        "Báo Cáo Nhanh", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void lamMoiForm() {
        txtMaSP.setText("");
        txtTenSP.setText("");
        cbLoai.setSelectedIndex(0);
        txtGia.setText("");
        txtChatLieu.setText("");
        txtMauSac.setText("");
        txtSize.setText("");
        txtXuatXu.setText("");
        txtThuongHieu.setText("");
        txtSoLuongTon.setText("");
        txtMoTa.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Label.foreground", TEXT);
        SwingUtilities.invokeLater(() -> new fornt().setVisible(true));
    }
}