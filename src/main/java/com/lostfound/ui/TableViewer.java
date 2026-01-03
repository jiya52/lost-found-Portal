package com.lostfound.ui;

import com.lostfound.dao.DB;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TableViewer extends JDialog {
    public TableViewer(Window owner, String title, String query) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(800, 500);
        setLocationRelativeTo(owner);
        setLayout(new MigLayout("fill", "[grow]", "[grow]"));

        JTable table = new JTable();
        DefaultTableModel model = new DefaultTableModel();
        table.setModel(model);

        try (Connection conn = DB.get(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(query)) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            for (int i = 1; i <= cols; i++) model.addColumn(md.getColumnLabel(i));
            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 1; i <= cols; i++) row[i - 1] = rs.getObject(i);
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }

        add(new JScrollPane(table), "grow");
    }
}
