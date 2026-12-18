package manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class Login extends JDialog {
    private static final String DEFAULT_DATABASE_URL =
            "jdbc:mysql://mysql-27cb6c2-mank159bmt-37fd.f.aivencloud.com:21740/quanly_copy?sslMode=REQUIRED";

    private final AccountSettings accountSettings;
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JTextField databaseUrlField;
    private final JPasswordField databasePasswordField = new JPasswordField(18);
    private JButton cancelButton, loginButton;
    private boolean authenticated;
    private boolean authenticating;

    public Login(Window owner, AccountSettings accountSettings) {
        super(owner, "Đăng nhập", ModalityType.APPLICATION_MODAL);
        this.accountSettings = accountSettings;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        databaseUrlField = new JTextField(DEFAULT_DATABASE_URL, 30);

        JPanel content = new JPanel(new BorderLayout(12, 16));
        content.setBackground(UITheme.SURFACE);
        content.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("Đăng nhập quản trị");
        title.setFont(UITheme.FONT_BRAND);
        title.setForeground(UITheme.TEXT);
        content.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(4, 2, 10, 12));
        fields.setBackground(UITheme.SURFACE);
        fields.add(new JLabel("Tên đăng nhập:"));
        UITheme.styleTextField(usernameField);
        fields.add(usernameField);
        fields.add(new JLabel("Mật khẩu admin:"));
        UITheme.styleTextField(passwordField);
        fields.add(passwordField);
        fields.add(new JLabel("URL MySQL:"));
        UITheme.styleTextField(databaseUrlField);
        fields.add(databaseUrlField);
        fields.add(new JLabel("Mật khẩu MySQL:"));
        UITheme.styleTextField(databasePasswordField);
        fields.add(databasePasswordField);
        content.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBackground(UITheme.SURFACE);
        cancelButton = UITheme.createActionButton("Thoát", UITheme.BTN_REFRESH_BG);
        loginButton = UITheme.createActionButton("Đăng nhập", UITheme.BTN_ADD_BG);
        cancelButton.addActionListener(e -> dispose());
        loginButton.addActionListener(e -> authenticate());
        buttons.add(cancelButton);
        buttons.add(loginButton);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(loginButton);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    private void authenticate() {
        if (authenticating) {
            return;
        }

        char[] enteredPassword = passwordField.getPassword();
        boolean validCredentials;
        try {
            validCredentials = accountSettings.verifyAdminCredentials(
                    usernameField.getText().trim(), enteredPassword);
        } catch (GeneralSecurityException e) {
            JOptionPane.showMessageDialog(this,
                    "Không thể xác thực tài khoản: " + e.getMessage(),
                    "Lỗi đăng nhập",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            Arrays.fill(enteredPassword, '\0');
        }

        if (!validCredentials) {
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            JOptionPane.showMessageDialog(this,
                    "Tên đăng nhập hoặc mật khẩu admin không chính xác.",
                    "Đăng nhập thất bại",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String databaseUrl = databaseUrlField.getText().trim();
        try {
            connect_sql.setUrl(databaseUrl);
        } catch (IllegalArgumentException e) {
            databaseUrlField.requestFocusInWindow();
            JOptionPane.showMessageDialog(this,
                    "URL MySQL không hợp lệ. URL cần bắt đầu bằng jdbc:mysql://.",
                    "URL không hợp lệ",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        char[] databasePassword = databasePasswordField.getPassword();
        boolean hasDatabasePassword = databasePassword.length > 0;
        if (hasDatabasePassword) {
            connect_sql.setPassword(databasePassword);
        }
        Arrays.fill(databasePassword, '\0');
        if (!hasDatabasePassword) {
            databasePasswordField.requestFocusInWindow();
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập mật khẩu MySQL.",
                    "Thiếu mật khẩu",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        databasePasswordField.setText("");
        setAuthenticating(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws SQLException {
                try (Connection ignored = connect_sql.getConnection()) {
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                    accountSettings.updateDatabaseUrl(databaseUrl);
                    authenticated = true;
                    dispose();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showDatabaseConnectionError("Kiểm tra kết nối bị gián đoạn.");
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(Login.this,
                            "Không thể lưu URL MySQL: " + e.getMessage(),
                            "Lỗi cài đặt",
                            JOptionPane.ERROR_MESSAGE);
                    databaseUrlField.requestFocusInWindow();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    showDatabaseConnectionError(cause == null ? e.getMessage() : cause.getMessage());
                } finally {
                    setAuthenticating(false);
                }
            }
        }.execute();
    }

    private void setAuthenticating(boolean authenticating) {
        this.authenticating = authenticating;
        usernameField.setEnabled(!authenticating);
        passwordField.setEnabled(!authenticating);
        databaseUrlField.setEnabled(!authenticating);
        databasePasswordField.setEnabled(!authenticating);
        cancelButton.setEnabled(!authenticating);
        loginButton.setEnabled(!authenticating);
        loginButton.setText(authenticating ? "Đang kiểm tra..." : "Đăng nhập");
    }

    private void showDatabaseConnectionError(String message) {
        JOptionPane.showMessageDialog(this,
                "Không thể kết nối MySQL. Kiểm tra lại mật khẩu và cấu hình máy chủ.\n" + message,
                "Kết nối thất bại",
                JOptionPane.ERROR_MESSAGE);
        databaseUrlField.requestFocusInWindow();
    }
}
