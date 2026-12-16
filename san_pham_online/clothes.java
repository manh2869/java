package san_pham_online;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class clothes {
    public static void main(String[] args) {
        JFrame frame = new JFrame("nothing");
        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Ma SP", "Ten SP", "Gia" }, 0);

        JTable table = new JTable(model);

        model.addRow(new Object[] { "SP01", "Ao thun", 150000 });
        model.addRow(new Object[] { "SP02", "Quan jean", 300000 });
        model.addRow(new Object[] { "SP03", "Ao khoac", 450000 });

        frame.add(new JScrollPane(table));

        frame.setVisible(true);
    }
}
