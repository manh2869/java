package manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

public class Login extends JDialog {
    private static final String ADMIN_USERNAME = "admin";
    private static final char[] ADMIN_PASSWORD = "admin".toCharArray();

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private boolean authenticated;

    public Login(Window owner) {
        super(owner, "Đăng nhập", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout(12, 16));
        content.setBackground(UITheme.SURFACE);
        content.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("Đăng nhập quản trị");
        title.setFont(UITheme.FONT_BRAND);
        title.setForeground(UITheme.TEXT);
        content.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 12));
        fields.setBackground(UITheme.SURFACE);
        fields.add(new JLabel("Tên đăng nhập:"));
        UITheme.styleTextField(usernameField);
        fields.add(usernameField);
        fields.add(new JLabel("Mật khẩu:"));
        UITheme.styleTextField(passwordField);
        fields.add(passwordField);
        content.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBackground(UITheme.SURFACE);
        JButton cancelButton = UITheme.createActionButton("Thoát", UITheme.BTN_REFRESH_BG);
        JButton loginButton = UITheme.createActionButton("Đăng nhập", UITheme.BTN_ADD_BG);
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
        boolean validCredentials = ADMIN_USERNAME.equals(usernameField.getText().trim())
                && Arrays.equals(ADMIN_PASSWORD, enteredPassword);
        Arrays.fill(enteredPassword, '\0');

        if (validCredentials) {
            authenticated = true;
            dispose();
            return;
        }

        passwordField.setText("");
        passwordField.requestFocusInWindow();
        JOptionPane.showMessageDialog(this,
                "Tên đăng nhập hoặc mật khẩu không chính xác.",
                "Đăng nhập thất bại",
                JOptionPane.ERROR_MESSAGE);
    }
}
