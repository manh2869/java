package san_pham_online;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;

public class fornt extends JFrame {
    private static final String[] LOAI_SAN_PHAM = {
            "Áo thun", "Áo sơ mi", "Áo polo", "Áo khoác", "Áo hoodie", "Áo len", "Áo blazer", "Áo tank top",
            "Quần jeans", "Quần kaki", "Quần short", "Quần tây", "Quần jogger", "Quần legging",
            "Váy", "Đầm", "Chân váy"
    };

    private final query_sql sanPhamDAO = new query_sql();
    private final DecimalFormat df = new DecimalFormat("#,###");

    private JTextField txtMaSP, txtTenSP, txtGia, txtChatLieu, txtMauSac, txtSize, txtXuatXu, txtThuongHieu,
            txtSoLuongTon, txtTimKiem;
    private JComboBox<String> cbLoai, cbLocLoai;
    private JTextArea txtMoTa;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi;
    private JTable table;
    private DefaultTableModel tableModel;

    public fornt() {
        setTitle("Phần Mềm Quản Lý Cửa Hàng Quần Áo");
        setSize(1280, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.CANVAS);

        // 1. Sidebar bên trái
        add(createSidebar(), BorderLayout.WEST);

        // 2. Nội dung chính bên phải
        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setBackground(UITheme.CANVAS);
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        mainContent.add(createFormPanel(), BorderLayout.NORTH);
        mainContent.add(createTablePanel(), BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);

        // Khởi tạo bảng và tải dữ liệu từ MySQL
        try {
            connect_sql.ensureSchema();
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
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel lblBrand = new JLabel("FASHION STORE");
        lblBrand.setForeground(UITheme.TEXT);
        lblBrand.setFont(UITheme.FONT_BRAND);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Hệ Thống Quản Lý Kho");
        lblSub.setForeground(UITheme.MUTED_TEXT);
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(lblSub);
        sidebar.add(Box.createRigidArea(new Dimension(0, 35)));

        JButton btnMenuSP = UITheme.createMenuButton("Quản Lý Sản Phẩm", true);
        JButton btnMenuThongKe = UITheme.createMenuButton("Thống Kê Tồn Kho", false);
        JButton btnThoat = UITheme.createMenuButton("Thoát Chương Trình", false);
        btnThoat.setBackground(UITheme.BTN_EXIT_BG);

        btnMenuThongKe.addActionListener(e -> thongKeNhanh());
        btnThoat.addActionListener(e -> System.exit(0));

        sidebar.add(btnMenuSP);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(btnMenuThongKe);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnThoat);

        return sidebar;
    }

    private JPanel createFormPanel() {
        JPanel container = new JPanel(new BorderLayout(15, 10));
        container.setBackground(UITheme.SURFACE);
        container.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                " Thông Tin Sản Phẩm Quần Áo ",
                TitledBorder.LEFT, TitledBorder.TOP,
                UITheme.FONT_SECTION, UITheme.TEXT));

        // Lưới nhập liệu 5 hàng x 4 cột
        JPanel fieldsPanel = new JPanel(new GridLayout(5, 4, 12, 8));
        fieldsPanel.setBackground(UITheme.SURFACE);
        fieldsPanel.setBorder(new EmptyBorder(10, 15, 10, 10));

        txtMaSP = new JTextField();
        UITheme.styleReadOnlyField(txtMaSP);
        txtMaSP.setToolTipText("Mã SP tự động tăng trong MySQL");

        txtTenSP = new JTextField();
        UITheme.styleTextField(txtTenSP);

        cbLoai = new JComboBox<>(LOAI_SAN_PHAM);
        cbLoai.setEditable(true);
        UITheme.styleComboBox(cbLoai);

        txtGia = new JTextField();
        UITheme.styleTextField(txtGia);
        txtChatLieu = new JTextField();
        UITheme.styleTextField(txtChatLieu);
        txtMauSac = new JTextField();
        UITheme.styleTextField(txtMauSac);
        txtSize = new JTextField();
        UITheme.styleTextField(txtSize);
        txtXuatXu = new JTextField();
        UITheme.styleTextField(txtXuatXu);
        txtThuongHieu = new JTextField();
        UITheme.styleTextField(txtThuongHieu);
        txtSoLuongTon = new JTextField();
        UITheme.styleTextField(txtSoLuongTon);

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
        descPanel.setBackground(UITheme.SURFACE);
        descPanel.setBorder(new EmptyBorder(10, 5, 10, 15));
        descPanel.setPreferredSize(new Dimension(280, 180));

        descPanel.add(new JLabel("Mô tả chi tiết sản phẩm:"), BorderLayout.NORTH);
        txtMoTa = new JTextArea(5, 20);
        UITheme.styleTextArea(txtMoTa);

        JScrollPane descScroll = new JScrollPane(txtMoTa);
        UITheme.styleScrollPane(descScroll);
        descPanel.add(descScroll, BorderLayout.CENTER);

        // Thanh nút chức năng
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        actionPanel.setBackground(UITheme.SUB_SURFACE);

        btnThem = UITheme.createActionButton("Thêm Mới", UITheme.BTN_ADD_BG);
        btnSua = UITheme.createActionButton("Cập Nhật", UITheme.BTN_EDIT_BG);
        btnXoa = UITheme.createActionButton("Xóa", UITheme.BTN_DELETE_BG);
        btnLamMoi = UITheme.createActionButton("Làm Mới Form", UITheme.BTN_REFRESH_BG);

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

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Thanh tìm kiếm & Lọc
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(UITheme.SURFACE);

        searchPanel.add(new JLabel("Tìm tên / thương hiệu / chất liệu:"));
        txtTimKiem = new JTextField(22);
        UITheme.styleTextField(txtTimKiem);
        searchPanel.add(txtTimKiem);

        searchPanel.add(new JLabel("Lọc theo Loại:"));
        String[] loaiLoc = new String[LOAI_SAN_PHAM.length + 1];
        loaiLoc[0] = "Tất cả";
        System.arraycopy(LOAI_SAN_PHAM, 0, loaiLoc, 1, LOAI_SAN_PHAM.length);
        cbLocLoai = new JComboBox<>(loaiLoc);
        UITheme.styleComboBox(cbLocLoai);
        searchPanel.add(cbLocLoai);

        JButton btnTim = UITheme.createSearchButton("Tìm Kiếm");
        btnTim.addActionListener(e -> {
            Object selectedFilter = cbLocLoai.getSelectedItem();
            String filter = selectedFilter == null ? "Tất cả" : selectedFilter.toString();
            loadDataToTable(txtTimKiem.getText().trim(), filter);
        });
        searchPanel.add(btnTim);

        // Bảng 11 cột khớp với bảng san_pham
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
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(10).setPreferredWidth(200);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    fillFormFromRow(row);
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        UITheme.styleScrollPane(tableScroll);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        return panel;
    }

    // --- HÀM HỖ TRỢ DỮ LIỆU GIỮA FORM VÀ BẢNG ---

    private void fillFormFromRow(int row) {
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

    private clothes buildSanPhamFromForm(boolean includeId) {
        if (txtTenSP.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên sản phẩm!");
            return null;
        }
        Object selectedLoai = cbLoai.getSelectedItem();
        String loai = selectedLoai == null ? "" : selectedLoai.toString().trim();
        int maSp = includeId ? Integer.parseInt(txtMaSP.getText().trim()) : 0;

        return new clothes(
                maSp,
                txtTenSP.getText().trim(),
                loai,
                Long.parseLong(txtGia.getText().trim()),
                txtChatLieu.getText().trim(),
                txtMauSac.getText().trim(),
                txtSize.getText().trim(),
                txtXuatXu.getText().trim(),
                txtThuongHieu.getText().trim(),
                Integer.parseInt(txtSoLuongTon.getText().trim()),
                txtMoTa.getText().trim());
    }

    private String getVal(int row, int col) {
        Object val = tableModel.getValueAt(row, col);
        return val == null ? "" : val.toString();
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

    // --- XỬ LÝ SỰ KIỆN GỌI QUA SanPhamDAO ---

    private void loadDataToTable(String keyword, String loaiFilter) {
        tableModel.setRowCount(0);
        try {
            List<clothes> danhSach = sanPhamDAO.findAll(keyword, loaiFilter);
            for (clothes sp : danhSach) {
                tableModel.addRow(new Object[] {
                        sp.getMaSp(),
                        sp.getTenSp(),
                        sp.getLoai(),
                        df.format(sp.getGia()),
                        sp.getChatLieu(),
                        sp.getMauSac(),
                        sp.getSize(),
                        sp.getXuatXu(),
                        sp.getThuongHieu(),
                        sp.getSoLuongTon(),
                        sp.getMoTa()
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void themSanPham() {
        try {
            clothes sp = buildSanPhamFromForm(false);
            if (sp == null) {
                return;
            }
            sanPhamDAO.insert(sp);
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
        try {
            clothes sp = buildSanPhamFromForm(true);
            if (sp == null) {
                return;
            }
            sanPhamDAO.update(sp);
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
            lamMoiForm();
            loadDataToTable("", "Tất cả");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Giá bán và Số lượng tồn phải nhập số nguyên hợp lệ!");
        } catch (SQLException e) {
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
            try {
                sanPhamDAO.delete(maSP);
                JOptionPane.showMessageDialog(this, "Đã xóa sản phẩm!");
                lamMoiForm();
                loadDataToTable("", "Tất cả");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa: " + e.getMessage());
            }
        }
    }

    private void thongKeNhanh() {
        try {
            int[] stats = sanPhamDAO.getThongKe();
            JOptionPane.showMessageDialog(this,
                    "THỐNG KÊ KHO HÀNG HIỆN TẠI:\n" +
                            "- Tổng số mẫu sản phẩm: " + stats[0] + " mẫu\n" +
                            "- Tổng số lượng quần áo trong kho: " + stats[1] + " chiếc",
                    "Báo Cáo Nhanh", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi thống kê: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        UITheme.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> new fornt().setVisible(true));
    }
}