package san_pham_online;

import javax.swing.*;

public class clothes {
    public static void main(String[] args) {
        JFrame frame = new JFrame("nothing");
        frame.setSize(800, 800);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        JLabel label = new JLabel("nothing on me");
        JTextField text = new JTextField(15);
        JButton button = new JButton("add");

        panel.add(button);
        panel.add(text);
        panel.add(label);
        frame.add(panel);

        String value = text.getText();
        System.out.println(value);
        frame.setVisible(true);
    }
}
