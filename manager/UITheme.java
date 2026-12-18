package manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

public class UITheme {
    public static final Color CANVAS = new Color(244, 246, 243);
    public static final Color SURFACE = new Color(250, 250, 247);
    public static final Color SUB_SURFACE = new Color(239, 242, 238);
    public static final Color SIDEBAR_BG = new Color(231, 236, 232);
    public static final Color TEXT = new Color(23, 33, 28);
    public static final Color MUTED_TEXT = new Color(75, 88, 82);
    public static final Color BORDER = new Color(180, 194, 184);
    public static final Color INPUT_BACKGROUND = Color.WHITE;
    public static final Color READONLY_BACKGROUND = new Color(236, 240, 237);
    public static final Color SELECTION = new Color(204, 224, 212);
    public static final Color TABLE_HEADER_BG = new Color(231, 237, 233);
    public static final Color TABLE_GRID = new Color(224, 230, 225);

    public static final Color MENU_ACTIVE_BG = new Color(194, 216, 203);
    public static final Color BTN_EXIT_BG = new Color(241, 218, 212);
    public static final Color BTN_ADD_BG = new Color(204, 228, 210);
    public static final Color BTN_EDIT_BG = new Color(242, 228, 196);
    public static final Color BTN_DELETE_BG = new Color(242, 212, 206);
    public static final Color BTN_REFRESH_BG = new Color(226, 232, 228);
    public static final Color BTN_SEARCH_BG = new Color(209, 225, 214);

    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 20);

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        ColorUIResource inputBg = new ColorUIResource(INPUT_BACKGROUND);
        ColorUIResource textFg = new ColorUIResource(TEXT);
        ColorUIResource mutedFg = new ColorUIResource(MUTED_TEXT);
        ColorUIResource selectionBg = new ColorUIResource(SELECTION);

        UIManager.put("Label.foreground", textFg);
        UIManager.put("Panel.background", new ColorUIResource(SURFACE));
        UIManager.put("OptionPane.background", new ColorUIResource(SURFACE));
        UIManager.put("OptionPane.messageForeground", textFg);

        UIManager.put("TextField.background", inputBg);
        UIManager.put("TextField.foreground", textFg);
        UIManager.put("TextField.caretForeground", textFg);
        UIManager.put("TextField.selectionBackground", selectionBg);
        UIManager.put("TextField.selectionForeground", textFg);

        UIManager.put("TextArea.background", inputBg);
        UIManager.put("TextArea.foreground", textFg);
        UIManager.put("TextArea.caretForeground", textFg);
        UIManager.put("TextArea.selectionBackground", selectionBg);
        UIManager.put("TextArea.selectionForeground", textFg);

        UIManager.put("ComboBox.background", inputBg);
        UIManager.put("ComboBox.foreground", textFg);
        UIManager.put("ComboBox.selectionBackground", selectionBg);
        UIManager.put("ComboBox.selectionForeground", textFg);
        UIManager.put("ComboBox.buttonBackground", new ColorUIResource(new Color(224, 232, 226)));
        UIManager.put("ComboBox.disabledForeground", mutedFg);

        UIManager.put("List.background", inputBg);
        UIManager.put("List.foreground", textFg);
        UIManager.put("List.selectionBackground", selectionBg);
        UIManager.put("List.selectionForeground", textFg);

        UIManager.put("Table.background", inputBg);
        UIManager.put("Table.foreground", textFg);
        UIManager.put("Table.selectionBackground", selectionBg);
        UIManager.put("Table.selectionForeground", textFg);
        UIManager.put("TableHeader.background", new ColorUIResource(TABLE_HEADER_BG));
        UIManager.put("TableHeader.foreground", textFg);
    }

    public static void styleTextField(JTextField field) {
        field.setOpaque(true);
        field.setBackground(INPUT_BACKGROUND);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(SELECTION);
        field.setSelectedTextColor(TEXT);
        field.setDisabledTextColor(MUTED_TEXT);
        field.setFont(FONT_REGULAR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(3, 6, 3, 6)));
    }

    public static void styleReadOnlyField(JTextField field) {
        field.setOpaque(true);
        field.setBackground(READONLY_BACKGROUND);
        field.setForeground(MUTED_TEXT);
        field.setDisabledTextColor(MUTED_TEXT);
        field.setCaretColor(MUTED_TEXT);
        field.setSelectionColor(SELECTION);
        field.setSelectedTextColor(TEXT);
        field.setFont(FONT_REGULAR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(3, 6, 3, 6)));
        field.setEditable(false);
    }

    public static void styleTextArea(JTextArea area) {
        area.setOpaque(true);
        area.setBackground(INPUT_BACKGROUND);
        area.setForeground(TEXT);
        area.setCaretColor(TEXT);
        area.setSelectionColor(SELECTION);
        area.setSelectedTextColor(TEXT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(FONT_REGULAR);
        area.setBorder(new EmptyBorder(4, 6, 4, 6));
    }

    public static void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setOpaque(true);
        comboBox.setBackground(INPUT_BACKGROUND);
        comboBox.setForeground(TEXT);
        comboBox.setFont(FONT_REGULAR);
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setOpaque(true);
                setBackground(isSelected ? SELECTION : INPUT_BACKGROUND);
                setForeground(TEXT);
                setFont(FONT_REGULAR);
                setBorder(new EmptyBorder(3, 6, 3, 6));
                if (list != null) {
                    if (!INPUT_BACKGROUND.equals(list.getBackground())) {
                        list.setBackground(INPUT_BACKGROUND);
                    }
                    if (!TEXT.equals(list.getForeground())) {
                        list.setForeground(TEXT);
                    }
                    if (!SELECTION.equals(list.getSelectionBackground())) {
                        list.setSelectionBackground(SELECTION);
                    }
                    if (!TEXT.equals(list.getSelectionForeground())) {
                        list.setSelectionForeground(TEXT);
                    }
                }
                return this;
            }
        });
        if (comboBox.isEditable()) {
            Component editor = comboBox.getEditor().getEditorComponent();
            if (editor instanceof JTextField editorField) {
                styleTextField(editorField);
                editorField.setBorder(new EmptyBorder(3, 6, 3, 6));
            }
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(FONT_REGULAR);
        table.getTableHeader().setFont(FONT_BOLD);
        table.setOpaque(true);
        table.setBackground(INPUT_BACKGROUND);
        table.setForeground(TEXT);
        table.setGridColor(TABLE_GRID);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setBackground(TABLE_HEADER_BG);
        table.getTableHeader().setForeground(TEXT);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(INPUT_BACKGROUND);
    }

    public static JButton createMenuButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(240, 42));
        btn.setMinimumSize(new Dimension(200, 42));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT);
        btn.setBackground(active ? MENU_ACTIVE_BG : SIDEBAR_BG);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setMargin(new Insets(0, 12, 0, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSubMenuButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(240, 36));
        btn.setMinimumSize(new Dimension(200, 36));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(FONT_REGULAR);
        btn.setForeground(TEXT);
        btn.setBackground(active ? MENU_ACTIVE_BG : SIDEBAR_BG);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(0, 28, 0, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(TEXT);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(BORDER));
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(130, 34));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSearchButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(BTN_SEARCH_BG);
        btn.setForeground(TEXT);
        btn.setOpaque(true);
        btn.setFont(FONT_BOLD);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 14, 4, 14)));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}