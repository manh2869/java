package manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Login extends JDialog {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JTextField databaseUrlField = new JTextField(connect_sql.getDefaultUrl(), 30);
    private final JPasswordField databasePasswordField = new JPasswordField(18);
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

        JPanel fields = new JPanel(new GridLayout(4, 2, 10, 12));
        fields.setBackground(UITheme.SURFACE);
        addField(fields, "Tên đăng nhập:", usernameField);
        addField(fields, "Mật khẩu admin:", passwordField);
        addField(fields, "URL MySQL:", databaseUrlField);
        addField(fields, "Mật khẩu MySQL:", databasePasswordField);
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

    private void addField(JPanel panel, String label, JTextField field) {
        UITheme.styleTextField(field);
        panel.add(new JLabel(label));
        panel.add(field);
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    private void authenticate() {
        
        boolean success = connect_sql.login(usernameField.getText(), passwordField.getPassword(),
                databaseUrlField.getText(), databasePasswordField.getPassword());

        if (!success) {
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            JOptionPane.showMessageDialog(this,
                    "Tên đăng nhập hoặc mật khẩu admin không chính xác.",
                    "Đăng nhập thất bại",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        authenticated = true;
        dispose();
    }
}