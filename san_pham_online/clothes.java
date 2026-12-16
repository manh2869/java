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
        for (int i = 0; i < 10; i++) {
            model.addRow(new Object[] { "SP01", "Ao thun", 150000 });
            model.addRow(new Object[] { "SP02", "Quan jean", 300000 });
            model.addRow(new Object[] { "SP03", "Ao khoac", 450000 });
        }
        frame.add(new JScrollPane(table));

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();

            if (row != -1) {
                System.out.println("Ma SP: " + model.getValueAt(row, 0));
                System.out.println("Ten SP: " + model.getValueAt(row, 1));
                System.out.println("Gia: " + model.getValueAt(row, 2));
            }
        });

        frame.setVisible(true);
    }
}
