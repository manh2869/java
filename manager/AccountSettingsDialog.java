package manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;

public class AccountSettingsDialog extends JDialog {
    private final AccountSettings accountSettings;
    private final JTextField usernameField;
    private final JPasswordField newPasswordField = new JPasswordField(24);
    private final JPasswordField confirmPasswordField = new JPasswordField(24);
    private final JTextField databaseUrlField;

    public AccountSettingsDialog(Window owner, AccountSettings accountSettings) {
        super(owner, "Tài khoản", ModalityType.APPLICATION_MODAL);
        this.accountSettings = accountSettings;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout(12, 16));
        content.setBackground(UITheme.SURFACE);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Cài đặt tài khoản và MySQL");
        title.setFont(UITheme.FONT_BRAND);
        title.setForeground(UITheme.TEXT);
        content.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(4, 2, 10, 12));
        fields.setBackground(UITheme.SURFACE);

        fields.add(new JLabel("Tên tài khoản admin:"));
        usernameField = new JTextField(accountSettings.getAdminUsername(), 24);
        UITheme.styleTextField(usernameField);
        fields.add(usernameField);

        fields.add(new JLabel("Mật khẩu mới (để trống nếu giữ nguyên):"));
        UITheme.styleTextField(newPasswordField);
        fields.add(newPasswordField);

        fields.add(new JLabel("Xác nhận mật khẩu mới:"));
        UITheme.styleTextField(confirmPasswordField);
        fields.add(confirmPasswordField);

        fields.add(new JLabel("URL MySQL:"));
        databaseUrlField = new JTextField(accountSettings.getDatabaseUrl(), 32);
        UITheme.styleTextField(databaseUrlField);
        fields.add(databaseUrlField);
        content.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBackground(UITheme.SURFACE);
        JButton cancelButton = UITheme.createActionButton("Hủy", UITheme.BTN_REFRESH_BG);
        JButton saveButton = UITheme.createActionButton("Lưu thay đổi", UITheme.BTN_ADD_BG);
        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> saveSettings());
        buttons.add(cancelButton);
        buttons.add(saveButton);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(saveButton);
        pack();
        setLocationRelativeTo(owner);
    }

    private void saveSettings() {
        char[] newPassword = newPasswordField.getPassword();
        char[] confirmation = confirmPasswordField.getPassword();
        try {
            if (!Arrays.equals(newPassword, confirmation)) {
                JOptionPane.showMessageDialog(this,
                        "Mật khẩu mới và phần xác nhận không khớp.",
                        "Không thể lưu",
                        JOptionPane.WARNING_MESSAGE);
                confirmPasswordField.requestFocusInWindow();
                return;
            }

            accountSettings.update(
                    usernameField.getText(),
                    newPassword,
                    databaseUrlField.getText());
            connect_sql.setUrl(accountSettings.getDatabaseUrl());
            JOptionPane.showMessageDialog(this,
                    "Đã lưu cài đặt tài khoản và URL MySQL.",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IOException | GeneralSecurityException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Không thể lưu cài đặt: " + e.getMessage(),
                    "Lỗi cài đặt",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(newPassword, '\0');
            Arrays.fill(confirmation, '\0');
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        }
    }
}
