package manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.imageio.ImageIO;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.function.IntConsumer;
import java.time.format.DateTimeFormatter;

public class Fornt extends JFrame {
    private static final String PRODUCT_FORM_CARD = "product-form";
    private static final String PRODUCT_LIST_CARD = "product-list";
    private static final String SALES_CARD = "sales";
    private static final String INVENTORY_CARD = "inventory";
    private static final String[] LOAI_SAN_PHAM = {
            "Áo thun", "Áo sơ mi", "Áo polo", "Áo khoác", "Áo hoodie", "Áo len", "Áo blazer", "Áo tank top",
            "Quần jeans", "Quần kaki", "Quần short", "Quần tây", "Quần jogger", "Quần legging",
            "Váy", "Đầm", "Chân váy"
    };

    private final query_sql sanPhamDAO = new query_sql();
    private final DecimalFormat df = new DecimalFormat("#,###");
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(contentLayout);

    private JTextField txtMaSP, txtTenSP, txtGia, txtChatLieu, txtMauSac, txtSize, txtXuatXu, txtThuongHieu,
            txtSoLuongTon, txtTimKiem, txtGiaTu, txtGiaDen, txtMaSPCanSua;
    private JComboBox<String> cbLoai, cbLocLoai, cbLocThuongHieu, cbLocTonKho;
    private JTextArea txtMoTa;
    private JButton btnFormSubmit, btnLoadProduct;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblSoLuongKetQua;
    private JPanel productLookupPanel;
    private JPanel productSubmenu;
    private boolean editingProduct;
    private JTextArea productFormFeedback, productFilterFeedback, inventoryFeedback;
    private DefaultTableModel monthlyProductSalesModel, topProductsModel;
    private JLabel monthlyPeriodLabel, monthlyRevenueLabel;
    private DailyRevenueChart dailyRevenueChart;
    private SwingWorker<query_sql.MonthlySalesStats, Void> salesStatsWorker;
    private JPanel inventoryProductGrid, inventoryCartRows, inventoryDetailCard;
    private JLabel inventoryTotalLabel, inventoryBudgetLabel;
    private JTextField inventorySearchField, inventorySupplierField, inventoryDateField, inventoryReferenceField;
    private JButton inventorySearchButton;
    private JTextArea inventoryNoteField;
    private SwingWorker<List<InventoryProductCardData>, Void> inventoryLoadWorker;
    private SwingWorker<query_sql.StoreBudget, Void> storeBudgetWorker;
    private final Map<String, ImageIcon> productImageCache = new ConcurrentHashMap<>();
    private final Map<Integer, ReceiveLine> receiveLines = new LinkedHashMap<>();
    private JPanel salesSubmenu;

    public Fornt() {
        setTitle("Phần Mềm Quản Lý Cửa Hàng Quần Áo");
        setSize(1280, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.CANVAS);

        // 1. Sidebar bên trái và vùng nội dung chính
        JPanel sidebar = createSidebar();
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(UITheme.CANVAS);
        mainContent.setMinimumSize(new Dimension(600, 0));

        contentCards.setBackground(UITheme.CANVAS);
        contentCards.add(createProductFormScreen(), PRODUCT_FORM_CARD);
        contentCards.add(createTablePanel(), PRODUCT_LIST_CARD);
        contentCards.add(createSalesStatisticsPanel(), SALES_CARD);
        contentCards.add(createInventoryPanel(), INVENTORY_CARD);
        contentLayout.show(contentCards, PRODUCT_LIST_CARD);
        mainContent.add(contentCards, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, sidebar, mainContent);
        splitPane.setDividerLocation(270);
        splitPane.setDividerSize(6);
        splitPane.setContinuousLayout(true);
        splitPane.setResizeWeight(0.0);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);

        // Khởi tạo bảng và tải dữ liệu từ MySQL
        try {
            connect_sql.ensureSchema();
            refreshProductFilterOptions();
            applyProductFilters();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Không thể kết nối hoặc khởi tạo cơ sở dữ liệu:\n" + e.getMessage(),
                    "Lỗi Cơ Sở Dữ Liệu",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(270, 0));
        sidebar.setMinimumSize(new Dimension(240, 0));
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 12, 20, 12));

        JLabel lblBrand = new JLabel("FASHION STORE");
        lblBrand.setForeground(UITheme.TEXT);
        lblBrand.setFont(UITheme.FONT_BRAND);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBrand.setHorizontalAlignment(SwingConstants.CENTER);
        lblBrand.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                lblBrand.getPreferredSize().height + 4));

        JLabel lblSub = new JLabel("Hệ Thống Quản Lý Kho");
        lblSub.setForeground(UITheme.MUTED_TEXT);
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setHorizontalAlignment(SwingConstants.CENTER);
        lblSub.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                lblSub.getPreferredSize().height + 4));

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(lblSub);
        sidebar.add(Box.createRigidArea(new Dimension(0, 35)));

        JButton btnMenuSP = UITheme.createMenuButton("Quản Lý Sản Phẩm", true);
        JButton btnMenuDoanhSo = UITheme.createMenuButton("Thống Kê Doanh Số", false);
        JButton btnMenuNhapHang = UITheme.createMenuButton("Nhập Hàng", false);
        JButton btnThoat = UITheme.createMenuButton("Thoát Chương Trình", false);
        btnThoat.setBackground(UITheme.BTN_EXIT_BG);

        salesSubmenu = new JPanel();
        salesSubmenu.setLayout(new BoxLayout(salesSubmenu, BoxLayout.Y_AXIS));
        salesSubmenu.setBackground(UITheme.SIDEBAR_BG);
        salesSubmenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        salesSubmenu.setBorder(new EmptyBorder(4, 0, 4, 0));
        salesSubmenu.setVisible(false);
        JButton btnDoanhSo = UITheme.createSubMenuButton("Doanh số", false);
        salesSubmenu.add(btnDoanhSo);
        salesSubmenu.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, salesSubmenu.getPreferredSize().height));

        productSubmenu = new JPanel();
        productSubmenu.setLayout(new BoxLayout(productSubmenu, BoxLayout.Y_AXIS));
        productSubmenu.setBackground(UITheme.SIDEBAR_BG);
        productSubmenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        productSubmenu.setBorder(new EmptyBorder(4, 0, 4, 0));
        productSubmenu.setVisible(false);
        JButton btnDanhSachSP = createSubmenuButton("Danh sách sản phẩm");
        btnDanhSachSP.setBackground(UITheme.MENU_ACTIVE_BG);
        productSubmenu.add(btnDanhSachSP);
        productSubmenu.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, productSubmenu.getPreferredSize().height));

        btnMenuSP.addActionListener(e -> {
            productSubmenu.setVisible(!productSubmenu.isVisible());
            if (productSubmenu.isVisible()) {
                hienThiDanhSachSanPham();
                setActiveNavigation(btnMenuSP, btnDanhSachSP, btnMenuSP, btnMenuDoanhSo, btnMenuNhapHang,
                        btnDanhSachSP, btnDoanhSo);
            } else {
                setActiveNavigation(btnMenuSP, null, btnMenuSP, btnMenuDoanhSo, btnMenuNhapHang,
                        btnDanhSachSP, btnDoanhSo);
            }
            sidebar.revalidate();
            sidebar.repaint();
        });
        btnMenuDoanhSo.addActionListener(e -> {
            salesSubmenu.setVisible(!salesSubmenu.isVisible());
            if (salesSubmenu.isVisible()) {
                hienThiThongKeDoanhSo();
            }
            setActiveNavigation(btnMenuDoanhSo, salesSubmenu.isVisible() ? btnDoanhSo : null,
                    btnMenuSP, btnMenuDoanhSo, btnMenuNhapHang, btnDanhSachSP, btnDoanhSo);
            sidebar.revalidate();
            sidebar.repaint();
        });
        btnDoanhSo.addActionListener(e -> {
            hienThiThongKeDoanhSo();
            setActiveNavigation(btnMenuDoanhSo, btnDoanhSo, btnMenuSP, btnMenuDoanhSo, btnMenuNhapHang,
                    btnDanhSachSP, btnDoanhSo);
        });
        btnMenuNhapHang.addActionListener(e -> {
            hienThiNhapHang();
            setActiveNavigation(btnMenuNhapHang, null, btnMenuSP, btnMenuDoanhSo, btnMenuNhapHang,
                    btnDanhSachSP, btnDoanhSo);
        });
        btnThoat.addActionListener(e -> System.exit(0));
        btnDanhSachSP.addActionListener(e -> {
            hienThiDanhSachSanPham();
            setActiveNavigation(btnMenuSP, btnDanhSachSP, btnMenuSP, btnMenuDoanhSo, btnMenuNhapHang,
                    btnDanhSachSP, btnDoanhSo);
        });

        sidebar.add(btnMenuSP);
        sidebar.add(productSubmenu);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(btnMenuDoanhSo);
        sidebar.add(salesSubmenu);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(btnMenuNhapHang);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnThoat);

        return sidebar;
    }

    private JButton createSubmenuButton(String text) {
        return UITheme.createSubMenuButton(text, false);
    }

    private void setActiveNavigation(JButton activeSection, JButton activeSubmenu, JButton... buttons) {
        for (JButton button : buttons) {
            button.setBackground(UITheme.SIDEBAR_BG);
        }
        activeSection.setBackground(UITheme.MENU_ACTIVE_BG);
        if (activeSubmenu != null) {
            activeSubmenu.setBackground(UITheme.MENU_ACTIVE_BG);
        }
    }

    private JTextArea createFeedbackArea() {
        JTextArea feedback = new JTextArea(2, 20);
        feedback.setEditable(false);
        feedback.setFocusable(false);
        feedback.setOpaque(false);
        feedback.setLineWrap(true);
        feedback.setWrapStyleWord(true);
        feedback.setForeground(new Color(160, 35, 35));
        feedback.setFont(UITheme.FONT_REGULAR);
        feedback.setBorder(new EmptyBorder(2, 6, 2, 6));
        return feedback;
    }

    private void setFeedback(JTextArea feedback, String message) {
        feedback.setText(message == null ? "" : message);
    }

    private JPanel createProductFormScreen() {
        JPanel screen = new JPanel(new BorderLayout(10, 10));
        screen.setBackground(UITheme.CANVAS);
        screen.setBorder(new EmptyBorder(15, 15, 15, 15));
        screen.add(createFormPanel(), BorderLayout.NORTH);
        return screen;
    }

    private void showProductForm(boolean editMode) {
        editingProduct = editMode;
        lamMoiForm();
        setFeedback(productFormFeedback, "");
        txtMaSPCanSua.setText("");
        txtMaSPCanSua.setEnabled(editMode);
        btnLoadProduct.setVisible(editMode);
        productLookupPanel.setVisible(editMode);
        btnFormSubmit.setText(editMode ? "Lưu thay đổi" : "Thêm sản phẩm");
        btnFormSubmit.setBackground(editMode ? UITheme.BTN_EDIT_BG : UITheme.BTN_ADD_BG);
        contentLayout.show(contentCards, PRODUCT_FORM_CARD);
    }

    private JPanel createFormPanel() {
        JPanel container = new JPanel(new BorderLayout(15, 10));
        container.setBackground(UITheme.SURFACE);
        container.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                " Thông Tin Sản Phẩm Quần Áo ",
                TitledBorder.LEFT, TitledBorder.TOP,
                UITheme.FONT_SECTION, UITheme.TEXT));

        productLookupPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        productLookupPanel.setBackground(UITheme.SUB_SURFACE);
        productLookupPanel.add(new JLabel("Mã sản phẩm cần sửa:"));
        txtMaSPCanSua = new JTextField(12);
        UITheme.styleTextField(txtMaSPCanSua);
        productLookupPanel.add(txtMaSPCanSua);
        btnLoadProduct = UITheme.createSearchButton("Tải sản phẩm");
        btnLoadProduct.addActionListener(e -> loadProductForEditing());
        productLookupPanel.add(btnLoadProduct);
        container.add(productLookupPanel, BorderLayout.NORTH);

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

        btnFormSubmit = UITheme.createActionButton("Thêm sản phẩm", UITheme.BTN_ADD_BG);
        JButton btnLamMoi = UITheme.createActionButton("Làm mới form", UITheme.BTN_REFRESH_BG);
        productFormFeedback = createFeedbackArea();

        actionPanel.add(btnFormSubmit);
        actionPanel.add(btnLamMoi);

        btnFormSubmit.addActionListener(e -> submitProductForm());
        btnLamMoi.addActionListener(e -> lamMoiForm());
        txtMaSPCanSua.addActionListener(e -> loadProductForEditing());

        container.add(fieldsPanel, BorderLayout.CENTER);
        container.add(descPanel, BorderLayout.EAST);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.SURFACE);
        footer.add(actionPanel, BorderLayout.NORTH);
        footer.add(productFormFeedback, BorderLayout.CENTER);
        container.add(footer, BorderLayout.SOUTH);

        return container;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setBackground(UITheme.SURFACE);

        JPanel keywordRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        keywordRow.setBackground(UITheme.SURFACE);
        keywordRow.add(new JLabel("Tìm kiếm:"));
        txtTimKiem = new JTextField(20);
        UITheme.styleTextField(txtTimKiem);
        txtTimKiem.setToolTipText("Tìm theo tên sản phẩm, thương hiệu hoặc chất liệu");
        keywordRow.add(txtTimKiem);
        keywordRow.add(new JLabel("Danh mục:"));
        cbLocLoai = new JComboBox<>(new String[] { "Tất cả" });
        UITheme.styleComboBox(cbLocLoai);
        cbLocLoai.setPreferredSize(new Dimension(150, 30));
        keywordRow.add(cbLocLoai);
        searchPanel.add(keywordRow);

        JPanel advancedRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        advancedRow.setBackground(UITheme.SURFACE);
        advancedRow.add(new JLabel("Thương hiệu:"));
        cbLocThuongHieu = new JComboBox<>(new String[] { "Tất cả" });
        UITheme.styleComboBox(cbLocThuongHieu);
        cbLocThuongHieu.setPreferredSize(new Dimension(150, 30));
        advancedRow.add(cbLocThuongHieu);

        advancedRow.add(new JLabel("Giá từ (VNĐ):"));
        txtGiaTu = new JTextField(8);
        UITheme.styleTextField(txtGiaTu);
        advancedRow.add(txtGiaTu);
        advancedRow.add(new JLabel("đến"));
        txtGiaDen = new JTextField(8);
        UITheme.styleTextField(txtGiaDen);
        advancedRow.add(txtGiaDen);

        advancedRow.add(new JLabel("Tồn kho:"));
        cbLocTonKho = new JComboBox<>(new String[] { "Tất cả", "Còn hàng", "Hết hàng" });
        UITheme.styleComboBox(cbLocTonKho);
        cbLocTonKho.setPreferredSize(new Dimension(115, 30));
        advancedRow.add(cbLocTonKho);

        JButton btnTim = UITheme.createSearchButton("Áp dụng lọc");
        btnTim.addActionListener(e -> applyProductFilters());
        advancedRow.add(btnTim);
        JButton btnDatLai = UITheme.createActionButton("Xóa lọc", UITheme.BTN_REFRESH_BG);
        btnDatLai.addActionListener(e -> resetProductFilters());
        advancedRow.add(btnDatLai);
        searchPanel.add(advancedRow);

        productFilterFeedback = createFeedbackArea();
        searchPanel.add(productFilterFeedback);
        lblSoLuongKetQua = new JLabel(" ");
        lblSoLuongKetQua.setForeground(UITheme.MUTED_TEXT);
        lblSoLuongKetQua.setFont(UITheme.FONT_REGULAR);
        JPanel resultCountRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        resultCountRow.setBackground(UITheme.SURFACE);
        resultCountRow.add(lblSoLuongKetQua);
        JButton addProductButton = UITheme.createActionButton("Thêm sản phẩm", UITheme.BTN_ADD_BG);
        addProductButton.addActionListener(e -> showProductForm(false));
        resultCountRow.add(addProductButton);
        searchPanel.add(resultCountRow);

        txtTimKiem.addActionListener(e -> applyProductFilters());
        txtGiaTu.addActionListener(e -> applyProductFilters());
        txtGiaDen.addActionListener(e -> applyProductFilters());

        // Giữ 11 cột dữ liệu sản phẩm và thêm hai cột thao tác.
        String[] columns = {
                "Mã SP", "Tên Sản Phẩm", "Loại", "Giá (VNĐ)", "Chất Liệu",
                "Màu Sắc", "Size", "Xuất Xứ", "Thương Hiệu", "Tồn Kho", "Mô Tả", "Sửa", "Xóa"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 11;
            }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(10).setPreferredWidth(200);
        table.getColumnModel().getColumn(11).setPreferredWidth(80);
        table.getColumnModel().getColumn(12).setPreferredWidth(80);
        installTableActionColumn(11, "Sửa", UITheme.BTN_EDIT_BG, this::editProductFromList);
        installTableActionColumn(12, "Xóa", UITheme.BTN_DELETE_BG, this::deleteProductFromList);

        JScrollPane tableScroll = new JScrollPane(table);
        UITheme.styleScrollPane(tableScroll);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.CANVAS);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel header = new JPanel(new BorderLayout(10, 8));
        header.setBackground(UITheme.SURFACE);
        header.setBorder(new EmptyBorder(8, 10, 8, 10));
        JLabel title = new JLabel("Phiếu nhập hàng");
        title.setFont(UITheme.FONT_BRAND);
        title.setForeground(UITheme.TEXT);
        inventoryBudgetLabel = new JLabel("Ngân sách còn lại: Đang tải...");
        inventoryBudgetLabel.setFont(UITheme.FONT_BOLD);
        inventoryBudgetLabel.setForeground(UITheme.TEXT);
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setBackground(UITheme.SURFACE);
        titleRow.add(title);
        titleRow.add(inventoryBudgetLabel);
        header.add(titleRow, BorderLayout.WEST);

        inventorySearchField = new JTextField(22);
        UITheme.styleTextField(inventorySearchField);
        inventorySearchField.setToolTipText("Tìm sản phẩm theo tên hoặc mã");
        inventorySearchButton = UITheme.createSearchButton("Tìm sản phẩm");
        inventorySearchButton.addActionListener(e -> loadInventoryProducts());
        inventorySearchField.addActionListener(e -> loadInventoryProducts());
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchRow.setBackground(UITheme.SURFACE);
        searchRow.add(new JLabel("Tìm:"));
        searchRow.add(inventorySearchField);
        searchRow.add(inventorySearchButton);
        header.add(searchRow, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel productContainer = new JPanel(new BorderLayout(8, 8));
        productContainer.setBackground(UITheme.CANVAS);
        inventoryProductGrid = new JPanel(new GridLayout(0, 4, 10, 10));
        inventoryProductGrid.setBackground(UITheme.CANVAS);
        JScrollPane productScroll = new JScrollPane(inventoryProductGrid);
        UITheme.styleScrollPane(productScroll);
        productContainer.add(productScroll, BorderLayout.CENTER);

        inventoryDetailCard = createInventoryDetailCard();
        JPanel rightColumn = new JPanel(new BorderLayout(8, 8));
        rightColumn.setPreferredSize(new Dimension(390, 0));
        rightColumn.setBackground(UITheme.CANVAS);

        JPanel cartCard = new JPanel(new BorderLayout(6, 6));
        cartCard.setBackground(UITheme.SURFACE);
        cartCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                " Sản phẩm nhập ",
                TitledBorder.LEFT, TitledBorder.TOP, UITheme.FONT_SECTION, UITheme.TEXT));
        inventoryCartRows = new JPanel();
        inventoryCartRows.setLayout(new BoxLayout(inventoryCartRows, BoxLayout.Y_AXIS));
        inventoryCartRows.setBackground(UITheme.SURFACE);
        JScrollPane cartScroll = new JScrollPane(inventoryCartRows);
        UITheme.styleScrollPane(cartScroll);
        cartCard.add(cartScroll, BorderLayout.CENTER);

        inventoryTotalLabel = new JLabel("Tổng tiền hàng: 0 VNĐ");
        inventoryTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        inventoryTotalLabel.setForeground(UITheme.TEXT);
        inventoryTotalLabel.setBorder(new EmptyBorder(8, 8, 8, 8));
        cartCard.add(inventoryTotalLabel, BorderLayout.SOUTH);

        rightColumn.add(inventoryDetailCard, BorderLayout.NORTH);
        rightColumn.add(cartCard, BorderLayout.CENTER);
        JButton confirmButton = UITheme.createActionButton("Xác nhận nhập", UITheme.BTN_ADD_BG);
        confirmButton.setPreferredSize(new Dimension(150, 38));
        confirmButton.addActionListener(e -> confirmInventoryPreview());
        JPanel confirmRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        confirmRow.setBackground(UITheme.CANVAS);
        confirmRow.add(confirmButton);
        inventoryFeedback = createFeedbackArea();
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.CANVAS);
        footer.add(inventoryFeedback, BorderLayout.CENTER);
        footer.add(confirmRow, BorderLayout.SOUTH);
        rightColumn.add(footer, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, productContainer, rightColumn);
        splitPane.setDividerLocation(690);
        splitPane.setResizeWeight(0.65);
        splitPane.setBorder(null);
        splitPane.setBackground(UITheme.CANVAS);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createInventoryDetailCard() {
        JPanel card = new JPanel(new GridLayout(4, 2, 8, 8));
        card.setBackground(UITheme.SURFACE);
        card.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                " Chi tiết phiếu ",
                TitledBorder.LEFT, TitledBorder.TOP, UITheme.FONT_SECTION, UITheme.TEXT));
        card.setBorder(BorderFactory.createCompoundBorder(
                card.getBorder(), new EmptyBorder(8, 8, 8, 8)));

        inventoryDateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        inventorySupplierField = new JTextField();
        inventoryReferenceField = new JTextField();
        inventoryNoteField = new JTextArea(2, 18);
        UITheme.styleTextField(inventoryDateField);
        UITheme.styleTextField(inventorySupplierField);
        UITheme.styleTextField(inventoryReferenceField);
        UITheme.styleTextArea(inventoryNoteField);

        card.add(new JLabel("Ngày nhập:"));
        card.add(inventoryDateField);
        card.add(new JLabel("Nhà cung cấp:"));
        card.add(inventorySupplierField);
        card.add(new JLabel("Mã phiếu:"));
        card.add(inventoryReferenceField);
        card.add(new JLabel("Ghi chú:"));
        card.add(new JScrollPane(inventoryNoteField));
        return card;
    }

    private void hienThiNhapHang() {
        contentLayout.show(contentCards, INVENTORY_CARD);
        refreshStoreBudget();
        loadInventoryProducts();
    }

    private void refreshStoreBudget() {
        if (storeBudgetWorker != null && !storeBudgetWorker.isDone()) {
            return;
        }
        setStoreBudgetLabels("Đang tải ngân sách...");
        storeBudgetWorker = new SwingWorker<>() {
            @Override
            protected query_sql.StoreBudget doInBackground() throws SQLException {
                return sanPhamDAO.getStoreBudget();
            }

            @Override
            protected void done() {
                try {
                    setStoreBudgetLabels(formatStoreBudget(get().balance()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showStoreBudgetError("Tải ngân sách bị gián đoạn.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    showStoreBudgetError(cause == null ? e.getMessage() : cause.getMessage());
                } finally {
                    if (storeBudgetWorker == this) {
                        storeBudgetWorker = null;
                    }
                }
            }
        };
        storeBudgetWorker.execute();
    }

    private String formatStoreBudget(long balance) {
        return "Ngân sách ban đầu 500 triệu | Còn lại: " + df.format(balance) + " VNĐ";
    }

    private void setStoreBudgetLabels(String text) {
        if (inventoryBudgetLabel != null) {
            inventoryBudgetLabel.setText(text);
        }
    }

    private void showStoreBudgetError(String message) {
        setStoreBudgetLabels("Ngân sách: không tải được");
        JOptionPane.showMessageDialog(this,
                "Lỗi tải ngân sách cửa hàng: " + message,
                "Lỗi Cơ Sở Dữ Liệu",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showInventoryProductLoadError(String message) {
        JLabel error = new JLabel("Không tải được danh sách sản phẩm");
        error.setForeground(UITheme.MUTED_TEXT);
        inventoryProductGrid.add(error);
        JOptionPane.showMessageDialog(this,
                "Lỗi tải danh sách sản phẩm nhập hàng: " + message,
                "Lỗi Cơ Sở Dữ Liệu",
                JOptionPane.ERROR_MESSAGE);
    }

    private void loadInventoryProducts() {
        if (inventoryLoadWorker != null && !inventoryLoadWorker.isDone()) {
            return;
        }
        String keyword = inventorySearchField.getText().trim();
        inventoryProductGrid.removeAll();
        JLabel loading = new JLabel("Đang tải sản phẩm...");
        loading.setForeground(UITheme.MUTED_TEXT);
        inventoryProductGrid.add(loading);
        inventoryProductGrid.revalidate();
        inventoryProductGrid.repaint();
        inventorySearchField.setEnabled(false);
        inventorySearchButton.setEnabled(false);

        inventoryLoadWorker = new SwingWorker<>() {
            @Override
            protected List<InventoryProductCardData> doInBackground() throws SQLException {
                query_sql.ProductFilter filter = new query_sql.ProductFilter(
                        keyword, null, null, null, null, query_sql.StockFilter.ALL);
                List<InventoryProductCardData> products = new ArrayList<>();
                for (create_clothes product : sanPhamDAO.findAll(filter)) {
                    products.add(loadInventoryProductCardData(product));
                }
                return products;
            }

            @Override
            protected void done() {
                inventoryProductGrid.removeAll();
                try {
                    List<InventoryProductCardData> products = get();
                    if (products.isEmpty()) {
                        JLabel empty = new JLabel("Không tìm thấy sản phẩm");
                        empty.setForeground(UITheme.MUTED_TEXT);
                        inventoryProductGrid.add(empty);
                    } else {
                        for (InventoryProductCardData product : products) {
                            inventoryProductGrid.add(createInventoryProductCard(product));
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showInventoryProductLoadError("Tải danh sách sản phẩm bị gián đoạn.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    showInventoryProductLoadError(cause == null ? e.getMessage() : cause.getMessage());
                } finally {
                    inventorySearchField.setEnabled(true);
                    inventorySearchButton.setEnabled(true);
                    if (inventoryLoadWorker == this) {
                        inventoryLoadWorker = null;
                    }
                    inventoryProductGrid.revalidate();
                    inventoryProductGrid.repaint();
                }
            }
        };
        inventoryLoadWorker.execute();
    }

    private InventoryProductCardData loadInventoryProductCardData(create_clothes product) {
        try {
            return new InventoryProductCardData(product,
                    loadProductImageIcon(product.getMaSp(), product.getTenSp()), false);
        } catch (IOException e) {
            System.err.println("Không thể đọc ảnh sản phẩm "
                    + product.getMaSp() + ": " + e.getMessage());
            return new InventoryProductCardData(product, null, true);
        }
    }

    private JPanel createInventoryProductCard(InventoryProductCardData productData) {
        create_clothes product = productData.product();
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(UITheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 8, 8, 8)));

        JPanel imagePlaceholder = new JPanel(new BorderLayout());
        imagePlaceholder.setPreferredSize(new Dimension(130, 95));
        imagePlaceholder.setBackground(UITheme.TABLE_HEADER_BG);
        imagePlaceholder.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        JLabel imageLabel = createProductImageLabel(product, productData.image(),
                productData.imageLoadFailed());
        imagePlaceholder.add(imageLabel);
        card.add(imagePlaceholder, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(UITheme.SURFACE);
        JLabel name = new JLabel(product.getTenSp());
        name.setFont(UITheme.FONT_BOLD);
        name.setForeground(UITheme.TEXT);
        JLabel price = new JLabel(df.format(product.getGia()) + " VNĐ");
        price.setForeground(UITheme.MUTED_TEXT);
        JLabel stock = new JLabel("Tồn hiện tại: " + product.getSoLuongTon());
        stock.setForeground(UITheme.MUTED_TEXT);
        info.add(name);
        info.add(Box.createRigidArea(new Dimension(0, 3)));
        info.add(price);
        info.add(stock);

        JButton addButton = UITheme.createSearchButton("+ Thêm vào phiếu");
        addButton.addActionListener(e -> addReceiveLine(product));
        card.add(info, BorderLayout.CENTER);
        card.add(addButton, BorderLayout.SOUTH);
        return card;
    }

    private JLabel createProductImageLabel(
            create_clothes product, ImageIcon imageIcon, boolean imageLoadFailed) {
        JLabel imageLabel = new JLabel("", SwingConstants.CENTER);
        imageLabel.setForeground(UITheme.MUTED_TEXT);
        imageLabel.setPreferredSize(new Dimension(130, 95));
        if (imageIcon != null) {
            imageLabel.setIcon(imageIcon);
        } else if (imageLoadFailed) {
            imageLabel.setText("Lỗi ảnh " + product.getMaSp() + ".jpg");
        } else {
            imageLabel.setText("<html><center>Chưa có ảnh<br>"
                    + product.getMaSp() + ".jpg</center></html>");
        }
        return imageLabel;
    }

    private ImageIcon loadProductImageIcon(int productId, String productName) throws IOException {
        String imageName = isOfficeDress(productName)
                ? "dam_suong_cong_so.jpg"
                : productId + ".jpg";
        ImageIcon cached = productImageCache.get(imageName);
        if (cached != null) {
            return cached;
        }

        BufferedImage image = readProductImage(productId, productName);
        if (image == null) {
            return null;
        }
        double scale = Math.min(126.0 / image.getWidth(), 91.0 / image.getHeight());
        int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(image.getHeight() * scale));
        BufferedImage scaledImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaledImage.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(image, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        ImageIcon icon = new ImageIcon(scaledImage);
        ImageIcon previous = productImageCache.putIfAbsent(imageName, icon);
        return previous == null ? icon : previous;
    }

    private BufferedImage readProductImage(int productId, String productName) throws IOException {
        String imageName = isOfficeDress(productName)
                ? "dam_suong_cong_so.jpg"
                : productId + ".jpg";
        URL resource = Fornt.class.getResource("/manager/images/" + imageName);
        if (resource != null) {
            return readImageOrNull(ImageIO.read(resource), imageName);
        }

        Path projectImage = Path.of("manager", "images", imageName);
        if (Files.isRegularFile(projectImage)) {
            return readImageOrNull(ImageIO.read(projectImage.toFile()), imageName);
        }
        Path imageDirectory = Path.of("images", imageName);
        if (Files.isRegularFile(imageDirectory)) {
            return readImageOrNull(ImageIO.read(imageDirectory.toFile()), imageName);
        }
        return null;
    }

    private boolean isOfficeDress(String productName) {
        String normalized = Normalizer.normalize(productName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(java.util.Locale.ROOT)
                .replace('đ', 'd');
        return normalized.contains("dam")
                && normalized.contains("cong so")
                && (normalized.contains("suong") || normalized.contains("xuong"));
    }

    private BufferedImage readImageOrNull(BufferedImage image, String imageName) throws IOException {
        if (image == null) {
            throw new IOException("Định dạng ảnh không được hỗ trợ: " + imageName);
        }
        return image;
    }

    private void addReceiveLine(create_clothes product) {
        ReceiveLine line = receiveLines.get(product.getMaSp());
        if (line == null) {
            long importPrice = java.math.BigDecimal.valueOf(product.getGia())
                    .multiply(java.math.BigDecimal.valueOf(80))
                    .divide(java.math.BigDecimal.valueOf(100))
                    .setScale(0, java.math.RoundingMode.HALF_UP)
                    .longValue();
            line = new ReceiveLine(product.getMaSp(), product.getTenSp(),
                    importPrice, product.getSoLuongTon(), 1);
            receiveLines.put(product.getMaSp(), line);
        } else {
            line.quantity++;
        }
        refreshReceiveCart();
    }

    private void refreshReceiveCart() {
        inventoryCartRows.removeAll();
        long total = 0;
        for (ReceiveLine line : receiveLines.values()) {
            inventoryCartRows.add(createReceiveLineRow(line));
            inventoryCartRows.add(Box.createRigidArea(new Dimension(0, 6)));
            total += line.productPrice * line.quantity;
        }
        inventoryTotalLabel.setText("Tổng tiền hàng: " + df.format(total) + " VNĐ");
        inventoryCartRows.revalidate();
        inventoryCartRows.repaint();
    }

    private JPanel createReceiveLineRow(ReceiveLine line) {
        JPanel row = new JPanel(new BorderLayout(6, 4));
        row.setBackground(UITheme.SUB_SURFACE);
        row.setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(UITheme.SUB_SURFACE);
        JLabel name = new JLabel(line.productName);
        name.setFont(UITheme.FONT_BOLD);
        details.add(name);
        details.add(new JLabel("Tồn: " + line.currentStock + " | Giá nhập: "
                + df.format(line.productPrice) + " VNĐ"));

        JSpinner quantitySpinner = new JSpinner(
                new SpinnerNumberModel(line.quantity, 1, null, 1));
        line.quantitySpinner = quantitySpinner;
        quantitySpinner.setPreferredSize(new Dimension(70, 28));
        quantitySpinner.addChangeListener(e -> {
            line.quantity = (Integer) quantitySpinner.getValue();
            refreshReceiveCart();
        });

        JButton removeButton = UITheme.createActionButton("Bỏ", UITheme.BTN_DELETE_BG);
        removeButton.setPreferredSize(new Dimension(70, 30));
        removeButton.addActionListener(e -> {
            receiveLines.remove(line.productId);
            refreshReceiveCart();
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actions.setBackground(UITheme.SUB_SURFACE);
        actions.add(new JLabel("SL nhập:"));
        actions.add(quantitySpinner);
        actions.add(removeButton);

        row.add(details, BorderLayout.CENTER);
        row.add(actions, BorderLayout.SOUTH);
        return row;
    }

    private void confirmInventoryPreview() {
        setFeedback(inventoryFeedback, "");
        if (receiveLines.isEmpty()) {
            setFeedback(inventoryFeedback, "Chưa có sản phẩm nào trong phiếu nhập.");
            return;
        }
        for (ReceiveLine line : receiveLines.values()) {
            try {
                line.quantitySpinner.commitEdit();
            } catch (java.text.ParseException | IllegalArgumentException e) {
                setFeedback(inventoryFeedback, "Số lượng nhập cần là số nguyên dương.");
                return;
            }
        }
        LocalDate importDate;
        try {
            importDate = LocalDate.parse(
                    inventoryDateField.getText().trim(),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (java.time.format.DateTimeParseException e) {
            setFeedback(inventoryFeedback, "Ngày nhập không thể chuyển thành ngày hợp lệ (dd/MM/yyyy).");
            return;
        }

        List<query_sql.ImportLine> lines = new ArrayList<>();
        for (ReceiveLine line : receiveLines.values()) {
            lines.add(new query_sql.ImportLine(
                    line.productId, line.productName, line.quantity, line.productPrice));
        }
        try {
            query_sql.ImportResult result = sanPhamDAO.receiveImport(
                    importDate,
                    inventorySupplierField.getText().trim(),
                    inventoryReferenceField.getText().trim(),
                    inventoryNoteField.getText().trim(),
                    lines);
            JOptionPane.showMessageDialog(this,
                    "Đã lưu phiếu nhập hàng.\n"
                            + "Số loại: " + receiveLines.size()
                            + "\nTổng số lượng: " + result.totalQuantity()
                            + "\nTổng tiền nhập: " + df.format(result.totalAmount()) + " VNĐ"
                            + "\nNgân sách còn lại: " + df.format(result.remainingBudget()) + " VNĐ");
            receiveLines.clear();
            refreshReceiveCart();
            refreshStoreBudget();
            loadInventoryProducts();
        } catch (SQLException e) {
            setFeedback(inventoryFeedback, "Lỗi lưu phiếu nhập hàng: " + e.getMessage());
        }
    }

    private static class ReceiveLine {
        private final int productId;
        private final String productName;
        private final long productPrice;
        private final int currentStock;
        private JSpinner quantitySpinner;
        private int quantity;

        private ReceiveLine(int productId, String productName, long productPrice,
                int currentStock, int quantity) {
            this.productId = productId;
            this.productName = productName;
            this.productPrice = productPrice;
            this.currentStock = currentStock;
            this.quantity = quantity;
        }

    }

    private record InventoryProductCardData(
            create_clothes product, ImageIcon image, boolean imageLoadFailed) {
    }

    private void installTableActionColumn(int column, String text, Color background, IntConsumer action) {
        table.getColumnModel().getColumn(column).setCellRenderer(new TableActionRenderer(text, background));
        table.getColumnModel().getColumn(column).setCellEditor(new TableActionEditor(text, background, action));
    }

    private class TableActionRenderer extends JButton implements TableCellRenderer {
        private TableActionRenderer(String text, Color background) {
            setText(text);
            setBackground(background);
            setForeground(UITheme.TEXT);
            setFont(UITheme.FONT_BOLD);
            setFocusPainted(false);
            setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable source, Object value, boolean selected, boolean focus, int row, int column) {
            return this;
        }
    }

    private class TableActionEditor extends AbstractCellEditor implements TableCellEditor {
        private final JButton button;
        private final IntConsumer action;
        private int modelRow;

        private TableActionEditor(String text, Color background, IntConsumer action) {
            this.action = action;
            button = new JButton(text);
            button.setBackground(background);
            button.setForeground(UITheme.TEXT);
            button.setFont(UITheme.FONT_BOLD);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
            button.addActionListener(e -> {
                int selectedRow = modelRow;
                fireEditingStopped();
                action.accept(selectedRow);
            });
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable source, Object value, boolean selected, int row, int column) {
            modelRow = source.convertRowIndexToModel(row);
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return button.getText();
        }
    }

    private JPanel createSalesStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.CANVAS);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setBackground(UITheme.CANVAS);

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(UITheme.CANVAS);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Thống kê doanh số");
        title.setFont(UITheme.FONT_BRAND);
        title.setForeground(UITheme.TEXT);
        monthlyPeriodLabel = new JLabel();
        monthlyPeriodLabel.setFont(UITheme.FONT_REGULAR);
        monthlyPeriodLabel.setForeground(UITheme.MUTED_TEXT);
        titlePanel.add(title);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(monthlyPeriodLabel);
        header.add(titlePanel, BorderLayout.WEST);

        JPanel totalCard = new JPanel();
        totalCard.setBackground(UITheme.SUB_SURFACE);
        totalCard.setBorder(new EmptyBorder(10, 18, 10, 18));
        totalCard.setLayout(new BoxLayout(totalCard, BoxLayout.Y_AXIS));
        JLabel totalCaption = new JLabel("TỔNG DOANH SỐ TRONG THÁNG");
        totalCaption.setFont(UITheme.FONT_BOLD);
        totalCaption.setForeground(UITheme.MUTED_TEXT);
        monthlyRevenueLabel = new JLabel("0 VNĐ");
        monthlyRevenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        monthlyRevenueLabel.setForeground(UITheme.TEXT);
        totalCard.add(totalCaption);
        totalCard.add(Box.createRigidArea(new Dimension(0, 5)));
        totalCard.add(monthlyRevenueLabel);
        header.add(totalCard, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        monthlyProductSalesModel = createReadOnlyTableModel(
                "Mã SP", "Tên sản phẩm", "Số lượng bán", "Doanh số");
        JTable monthlyProductTable = new JTable(monthlyProductSalesModel);
        UITheme.styleTable(monthlyProductTable);
        monthlyProductTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        monthlyProductTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        monthlyProductTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        monthlyProductTable.getColumnModel().getColumn(3).setPreferredWidth(130);

        topProductsModel = createReadOnlyTableModel(
                "Hạng", "Tên sản phẩm", "Số lượng bán", "Doanh số");
        JTable topProductsTable = new JTable(topProductsModel);
        UITheme.styleTable(topProductsTable);
        topProductsTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        topProductsTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        topProductsTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        topProductsTable.getColumnModel().getColumn(3).setPreferredWidth(130);

        JPanel productTables = new JPanel(new GridLayout(1, 2, 12, 12));
        productTables.setBackground(UITheme.CANVAS);
        productTables.setPreferredSize(new Dimension(900, 240));
        productTables.add(createStatisticsTablePanel("Doanh số theo sản phẩm", monthlyProductTable));
        productTables.add(createStatisticsTablePanel("3 sản phẩm bán chạy nhất", topProductsTable));

        dailyRevenueChart = new DailyRevenueChart();
        JPanel chartPanel = new JPanel(new BorderLayout(0, 6));
        chartPanel.setBackground(UITheme.SURFACE);
        chartPanel.setBorder(new EmptyBorder(10, 12, 8, 12));
        JLabel chartTitle = new JLabel("Doanh số theo từng ngày (VNĐ)");
        chartTitle.setFont(UITheme.FONT_SECTION);
        chartTitle.setForeground(UITheme.TEXT);
        chartPanel.add(chartTitle, BorderLayout.NORTH);
        chartPanel.add(dailyRevenueChart, BorderLayout.CENTER);

        JPanel details = new JPanel(new BorderLayout(12, 12));
        details.setBackground(UITheme.CANVAS);
        details.add(productTables, BorderLayout.NORTH);
        details.add(chartPanel, BorderLayout.CENTER);
        panel.add(details, BorderLayout.CENTER);
        return panel;
    }

    private DefaultTableModel createReadOnlyTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createStatisticsTablePanel(String title, JTable statsTable) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        JLabel heading = new JLabel(title);
        heading.setFont(UITheme.FONT_SECTION);
        heading.setForeground(UITheme.TEXT);

        JScrollPane scrollPane = new JScrollPane(statsTable);
        UITheme.styleScrollPane(scrollPane);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // --- HÀM HỖ TRỢ DỮ LIỆU GIỮA FORM VÀ BẢNG ---

    private void submitProductForm() {
        if (editingProduct) {
            suaSanPham();
        } else {
            themSanPham();
        }
    }

    private void loadProductForEditing() {
        if (!editingProduct) {
            return;
        }
        setFeedback(productFormFeedback, "");
        String productId = txtMaSPCanSua.getText().trim();
        try {
            create_clothes product = sanPhamDAO.findById(Integer.parseInt(productId));
            if (product == null) {
                setFeedback(productFormFeedback, "Không tìm thấy sản phẩm có mã " + productId + ".");
                return;
            }
            txtMaSP.setText(String.valueOf(product.getMaSp()));
            txtTenSP.setText(product.getTenSp());
            cbLoai.setSelectedItem(product.getLoai());
            txtGia.setText(String.valueOf(product.getGia()));
            txtChatLieu.setText(product.getChatLieu());
            txtMauSac.setText(product.getMauSac());
            txtSize.setText(product.getSize());
            txtXuatXu.setText(product.getXuatXu());
            txtThuongHieu.setText(product.getThuongHieu());
            txtSoLuongTon.setText(String.valueOf(product.getSoLuongTon()));
            txtMoTa.setText(product.getMoTa());
        } catch (NumberFormatException e) {
            setFeedback(productFormFeedback, "Mã sản phẩm không thể chuyển thành số nguyên.");
        } catch (SQLException e) {
            setFeedback(productFormFeedback, "Lỗi tải sản phẩm: " + e.getMessage());
        }
    }

    private create_clothes buildSanPhamFromForm(boolean includeId) {
        Object selectedLoai = cbLoai.getSelectedItem();
        String loai = selectedLoai == null ? "" : selectedLoai.toString().trim();
        int maSp = includeId ? Integer.parseInt(txtMaSP.getText().trim()) : 0;

        return new create_clothes(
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

    private void lamMoiForm() {
        setFeedback(productFormFeedback, "");
        txtMaSP.setText("");
        txtMaSPCanSua.setText("");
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

    private void refreshProductFilterOptions() {
        String selectedCategory = getSelectedFilterValue(cbLocLoai);
        String selectedBrand = getSelectedFilterValue(cbLocThuongHieu);
        try {
            query_sql.ProductFilterOptions options = sanPhamDAO.findProductFilterOptions();
            setFilterOptions(cbLocLoai, options.categories(), selectedCategory);
            setFilterOptions(cbLocThuongHieu, options.brands(), selectedBrand);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải danh mục và thương hiệu: " + e.getMessage(),
                    "Lỗi Cơ Sở Dữ Liệu",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setFilterOptions(JComboBox<String> combo, List<String> options, String selected) {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Tất cả");
        for (String option : options) {
            model.addElement(option);
        }
        combo.setModel(model);
        if (selected != null && options.contains(selected)) {
            combo.setSelectedItem(selected);
        }
    }

    private String getSelectedFilterValue(JComboBox<String> combo) {
        Object selected = combo.getSelectedItem();
        if (selected == null || "Tất cả".equals(selected.toString())) {
            return null;
        }
        return selected.toString();
    }

    private Long parsePriceFilter(JTextField field) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            return null;
        }
        return Long.parseLong(value);
    }

    private void applyProductFilters() {
        setFeedback(productFilterFeedback, "");
        try {
            Long minPrice = parsePriceFilter(txtGiaTu);
            Long maxPrice = parsePriceFilter(txtGiaDen);

            String stockSelection = String.valueOf(cbLocTonKho.getSelectedItem());
            query_sql.StockFilter stockFilter = query_sql.StockFilter.ALL;
            if ("Còn hàng".equals(stockSelection)) {
                stockFilter = query_sql.StockFilter.IN_STOCK;
            } else if ("Hết hàng".equals(stockSelection)) {
                stockFilter = query_sql.StockFilter.OUT_OF_STOCK;
            }
            loadDataToTable(new query_sql.ProductFilter(
                    txtTimKiem.getText().trim(),
                    getSelectedFilterValue(cbLocLoai),
                    getSelectedFilterValue(cbLocThuongHieu),
                    minPrice,
                    maxPrice,
                    stockFilter));
        } catch (NumberFormatException e) {
            setFeedback(productFilterFeedback, "Giá lọc không thể chuyển thành số nguyên.");
        }
    }

    private void resetProductFilters() {
        txtTimKiem.setText("");
        txtGiaTu.setText("");
        txtGiaDen.setText("");
        cbLocLoai.setSelectedIndex(0);
        cbLocThuongHieu.setSelectedIndex(0);
        cbLocTonKho.setSelectedIndex(0);
        applyProductFilters();
    }

    private void refreshProductList() {
        refreshProductFilterOptions();
        applyProductFilters();
    }

    private void loadDataToTable(query_sql.ProductFilter filter) {
        tableModel.setRowCount(0);
        try {
            List<create_clothes> danhSach = sanPhamDAO.findAll(filter);
            for (create_clothes sp : danhSach) {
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
                        sp.getMoTa(),
                        "Sửa",
                        "Xóa"
                });
            }
            lblSoLuongKetQua.setText("Tìm thấy " + danhSach.size() + " sản phẩm");
        } catch (SQLException e) {
            e.printStackTrace();
            lblSoLuongKetQua.setText("Không tải được dữ liệu");
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void hienThiDanhSachSanPham() {
        contentLayout.show(contentCards, PRODUCT_LIST_CARD);
    }

    private void hienThiThongKeDoanhSo() {
        contentLayout.show(contentCards, SALES_CARD);
        if (salesStatsWorker != null && !salesStatsWorker.isDone()) {
            return;
        }

        YearMonth month = YearMonth.now();
        monthlyPeriodLabel.setText("Tháng " + month.getMonthValue() + " / " + month.getYear());
        monthlyRevenueLabel.setText("Đang tải...");
        monthlyProductSalesModel.setRowCount(0);
        topProductsModel.setRowCount(0);
        dailyRevenueChart.setLoading();

        SwingWorker<query_sql.MonthlySalesStats, Void> worker = new SwingWorker<>() {
            @Override
            protected query_sql.MonthlySalesStats doInBackground() throws SQLException {
                return sanPhamDAO.getMonthlySalesStats(month);
            }

            @Override
            protected void done() {
                try {
                    hienThiKetQuaThongKeDoanhSo(month, get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    thongBaoLoiThongKe("Tải thống kê doanh số đã bị gián đoạn.");
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause();
                    thongBaoLoiThongKe(cause == null ? e.getMessage() : cause.getMessage());
                } finally {
                    if (salesStatsWorker == this) {
                        salesStatsWorker = null;
                    }
                }
            }
        };
        salesStatsWorker = worker;
        worker.execute();
    }

    private void hienThiKetQuaThongKeDoanhSo(
            YearMonth month, query_sql.MonthlySalesStats stats) {
        monthlyPeriodLabel.setText("Tháng " + month.getMonthValue() + " / " + month.getYear());
        monthlyRevenueLabel.setText(formatCurrency(stats.totalRevenue()));

        for (query_sql.ProductSales product : stats.productSales()) {
            monthlyProductSalesModel.addRow(new Object[] {
                    product.maSp() == null ? "—" : product.maSp(),
                    product.tenSp(),
                    product.soLuongBan(),
                    formatCurrency(product.doanhSo())
            });
        }

        for (int i = 0; i < stats.topProducts().size(); i++) {
            query_sql.ProductSales product = stats.topProducts().get(i);
            topProductsModel.addRow(new Object[] {
                    i + 1,
                    product.tenSp(),
                    product.soLuongBan(),
                    formatCurrency(product.doanhSo())
            });
        }
        dailyRevenueChart.setData(month, stats.dailySales());
    }

    private void thongBaoLoiThongKe(String message) {
        monthlyRevenueLabel.setText("Không tải được dữ liệu");
        dailyRevenueChart.setError();
        JOptionPane.showMessageDialog(this,
                "Lỗi tải thống kê doanh số: " + message,
                "Lỗi Cơ Sở Dữ Liệu",
                JOptionPane.ERROR_MESSAGE);
    }

    private String formatCurrency(BigDecimal amount) {
        return df.format(amount) + " VNĐ";
    }

    private void themSanPham() {
        setFeedback(productFormFeedback, "");
        try {
            create_clothes sp = buildSanPhamFromForm(false);
            sanPhamDAO.insert(sp);
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm mới thành công!");
            lamMoiForm();
            refreshProductList();
        } catch (NumberFormatException nfe) {
            setFeedback(productFormFeedback, "Một trường số không thể chuyển thành số hợp lệ.");
        } catch (SQLException e) {
            setFeedback(productFormFeedback, "Lỗi thêm sản phẩm: " + e.getMessage());
        }
    }

    private void suaSanPham() {
        setFeedback(productFormFeedback, "");
        try {
            create_clothes sp = buildSanPhamFromForm(true);
            sanPhamDAO.update(sp);
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
            lamMoiForm();
            txtMaSPCanSua.setText("");
            refreshProductList();
        } catch (NumberFormatException nfe) {
            setFeedback(productFormFeedback, "Một trường số không thể chuyển thành số hợp lệ.");
        } catch (SQLException e) {
            setFeedback(productFormFeedback, "Lỗi cập nhật: " + e.getMessage());
        }
    }

    private void editProductFromList(int modelRow) {
        Object value = tableModel.getValueAt(modelRow, 0);
        showProductForm(true);
        txtMaSPCanSua.setText(String.valueOf(value));
        loadProductForEditing();
    }

    private void deleteProductFromList(int modelRow) {
        int maSP = ((Number) tableModel.getValueAt(modelRow, 0)).intValue();
        String tenSP = String.valueOf(tableModel.getValueAt(modelRow, 1));
        deleteProductById(maSP, tenSP);
    }

    private void deleteProductById(int maSP, String tenSP) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa sản phẩm [" + tenSP + "] (Mã: " + maSP + ")?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            sanPhamDAO.delete(maSP);
            JOptionPane.showMessageDialog(this, "Đã xóa sản phẩm!");
            refreshProductList();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa: " + e.getMessage());
        }
    }

    private static class DailyRevenueChart extends JPanel {
        private YearMonth month = YearMonth.now();
        private Map<LocalDate, BigDecimal> dailyRevenue = Map.of();
        private boolean loading;
        private boolean loadFailed;

        private DailyRevenueChart() {
            setBackground(UITheme.SURFACE);
            setPreferredSize(new Dimension(900, 300));
        }

        private void setData(YearMonth month, Map<LocalDate, BigDecimal> dailyRevenue) {
            this.month = month;
            this.dailyRevenue = new HashMap<>(dailyRevenue);
            loading = false;
            loadFailed = false;
            repaint();
        }

        private void setLoading() {
            loading = true;
            loadFailed = false;
            repaint();
        }

        private void setError() {
            loading = false;
            loadFailed = true;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int left = 88;
                int right = getWidth() - 18;
                int top = 18;
                int bottom = getHeight() - 36;
                int plotWidth = right - left;
                int plotHeight = bottom - top;
                if (plotWidth <= 0 || plotHeight <= 0) {
                    return;
                }

                g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics metrics = g.getFontMetrics();
                if (loading || loadFailed) {
                    String message = loading ? "Đang tải dữ liệu..." : "Không tải được dữ liệu";
                    g.setColor(UITheme.MUTED_TEXT);
                    g.drawString(message,
                            left + (plotWidth - metrics.stringWidth(message)) / 2,
                            top + plotHeight / 2);
                    return;
                }

                BigDecimal maxRevenue = dailyRevenue.values().stream()
                        .max(BigDecimal::compareTo)
                        .orElse(BigDecimal.ZERO);
                if (maxRevenue.signum() == 0) {
                    g.setColor(UITheme.MUTED_TEXT);
                    String message = "Chưa có doanh số trong tháng này";
                    g.drawString(message,
                            left + (plotWidth - metrics.stringWidth(message)) / 2,
                            top + plotHeight / 2);
                    return;
                }
                double maxValue = maxRevenue.doubleValue();

                for (int step = 0; step <= 4; step++) {
                    double ratio = step / 4.0;
                    int y = bottom - (int) Math.round(plotHeight * ratio);
                    g.setColor(UITheme.TABLE_GRID);
                    g.drawLine(left, y, right, y);

                    String label = formatAxisValue(maxValue * ratio);
                    g.setColor(UITheme.MUTED_TEXT);
                    g.drawString(label, left - metrics.stringWidth(label) - 8, y + metrics.getAscent() / 2);
                }

                int daysInMonth = month.lengthOfMonth();
                double dayWidth = (double) plotWidth / daysInMonth;
                int barWidth = Math.max(3, (int) (dayWidth * 0.62));
                for (int day = 1; day <= daysInMonth; day++) {
                    LocalDate date = month.atDay(day);
                    BigDecimal revenue = dailyRevenue.getOrDefault(date, BigDecimal.ZERO);
                    int barHeight = (int) Math.round(
                            Math.max(0, revenue.doubleValue()) / maxValue * plotHeight);
                    int x = left + (int) Math.round((day - 1) * dayWidth + (dayWidth - barWidth) / 2);
                    if (barHeight > 0) {
                        g.setColor(UITheme.MENU_ACTIVE_BG);
                        g.fillRoundRect(x, bottom - barHeight, barWidth, barHeight, 5, 5);
                    }

                    String dayLabel = Integer.toString(day);
                    g.setColor(UITheme.MUTED_TEXT);
                    g.drawString(dayLabel,
                            left + (int) Math.round((day - 0.5) * dayWidth) - metrics.stringWidth(dayLabel) / 2,
                            bottom + metrics.getAscent() + 6);
                }
            } finally {
                g.dispose();
            }
        }

        private String formatAxisValue(double value) {
            DecimalFormat compactFormat = new DecimalFormat("0.#");
            if (value >= 1_000_000_000) {
                return compactFormat.format(value / 1_000_000_000) + " tỷ";
            }
            if (value >= 1_000_000) {
                return compactFormat.format(value / 1_000_000) + " tr";
            }
            if (value >= 1_000) {
                return compactFormat.format(value / 1_000) + "k";
            }
            return new DecimalFormat("#,##0").format(value);
        }
    }

    public static void main(String[] args) {
        UITheme.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            try {
                AccountSettings settings = AccountSettings.load();
                connect_sql.setUrl(settings.getDatabaseUrl());

                Login loginDialog = new Login(null, settings);
                loginDialog.setVisible(true);
                if (loginDialog.isAuthenticated()) {
                    new Fornt().setVisible(true);
                }
            } catch (IOException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null,
                        "Không thể tải cài đặt ứng dụng: " + e.getMessage(),
                        "Lỗi cài đặt",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}