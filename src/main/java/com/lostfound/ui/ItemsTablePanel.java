package com.lostfound.ui;

import com.lostfound.dao.LostItemDAO;
import com.lostfound.dao.FoundItemDAO;
import com.lostfound.model.Item;
import com.lostfound.model.User;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.util.List;

public class ItemsTablePanel extends JPanel {
    private final String type; // "LOST" or "FOUND"
    private final User user;
    private final JTextField qTf = new JTextField(18);
    private final JComboBox<String> catCb = new JComboBox<>(new String[]{"", "Electronics", "Documents", "Keys", "Bags", "Clothing", "Accessories", "Other"});
    private final JTextField locTf = new JTextField(12);
    private final JTextField fromTf = new JTextField(8);
    private final JTextField toTf = new JTextField(8);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Category", "Location", "Date", "Returned"}, 0
    ) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    public ItemsTablePanel(String type, User user) {
        this.type = type;
        this.user = user;
        setLayout(new MigLayout("wrap, fill", "[grow]", "[][grow][]"));

        // 🔍 Filter panel (search, category, location, date range)
        JPanel filters = new JPanel(new MigLayout("insets 0", "[][grow][][grow][][grow][][grow][]"));
        filters.add(new JLabel("Search:"));
        filters.add(qTf, "growx");
        filters.add(new JLabel("Category:"));
        filters.add(catCb, "w 140!");
        filters.add(new JLabel("Location:"));
        filters.add(locTf, "w 120!");
        filters.add(new JLabel("From (YYYY-MM-DD):"));
        filters.add(fromTf, "w 120!");
        filters.add(new JLabel("To:"));
        filters.add(toTf, "w 120!");
        JButton apply = new JButton("Apply Filters");
        filters.add(apply);
        add(filters, "growx");

        // 🧾 Table area
        JTable table = new JTable(model);
        table.setRowHeight(24);
        add(new JScrollPane(table), "grow");

        // ❌ Removed "Mark as Returned" button as per your request

        apply.addActionListener(e -> refresh());
        refresh();
    }

    private void refresh() {
        try {
            model.setRowCount(0);
            String q = qTf.getText().trim();
            String cat = (String) catCb.getSelectedItem();
            if (cat != null && cat.isBlank()) cat = null;
            String loc = locTf.getText().trim();
            if (loc.isBlank()) loc = null;
            String f = fromTf.getText().trim();
            String t = toTf.getText().trim();
            LocalDate from = f.isBlank() ? null : LocalDate.parse(f);
            LocalDate to = t.isBlank() ? null : LocalDate.parse(t);

            List<Item> items;
            if (type.equalsIgnoreCase("LOST")) {
                items = new LostItemDAO().search(q, cat, loc, from, to);
            } else {
                items = new FoundItemDAO().search(q, cat, loc, from, to);
            }

            for (Item i : items) {
                model.addRow(new Object[]{i.id, i.name, i.category, i.location, i.eventDate, i.isReturned});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
