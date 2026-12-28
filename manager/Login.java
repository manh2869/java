package manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Login extends JDialog {
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin";

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JTextField databaseUrlField;
    private final JPasswordField databasePasswordField = new JPasswordField(18);
    private JButton cancelButton, loginButton;
    private boolean authenticated;

    public Login(Window owner) {
        super(owner, "Đăng nhập", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        databaseUrlField = new JTextField(connect_sql.getDefaultUrl(), 30);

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
        char[] enteredPassword = passwordField.getPassword();
        if (!ADMIN_USERNAME.equals(usernameField.getText().trim())
                || !ADMIN_PASSWORD.equals(new String(enteredPassword))) {
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            JOptionPane.showMessageDialog(this,
                    "Tên đăng nhập hoặc mật khẩu admin không chính xác.",
                    "Đăng nhập thất bại",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String databaseUrl = databaseUrlField.getText().trim();
        connect_sql.setUrl(databaseUrl);

        char[] databasePassword = databasePasswordField.getPassword();
        connect_sql.setPassword(databasePassword);
        databasePasswordField.setText("");
        authenticated = true;
        dispose();
    }
}
