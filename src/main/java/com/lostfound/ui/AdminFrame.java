package com.lostfound.ui;

import com.lostfound.dao.StatsDAO;
import net.miginfocom.swing.MigLayout;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.XChartPanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

public class AdminFrame extends JFrame {  // CHANGED from JDialog to JFrame
    private final StatsDAO stats = new StatsDAO();

    public AdminFrame(Window parent) {
        super("Admin Dashboard");  // CHANGED: JFrame constructor
        
        // CRITICAL FIX: Set as independent frame
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new MigLayout("wrap 2", "[grow,fill][grow,fill]", "[]10[grow][grow]"));

        // Menu bar
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Menu");
        JMenuItem logout = new JMenuItem("Logout");
        menu.add(logout);
        bar.add(menu);
        setJMenuBar(bar);

        logout.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
            });
        });

        // Stats cards panel
        JPanel cards = new JPanel(new MigLayout("wrap 4", "[grow,fill][grow,fill][grow,fill][grow,fill]", "[]"));
        cards.add(makeCard("Users", safeInt(() -> stats.countUsers())));
        cards.add(makeCard("Lost", safeInt(() -> stats.countItems("LOST"))));
        cards.add(makeCard("Found", safeInt(() -> stats.countItems("FOUND"))));
        cards.add(makeCard("Matches", safeInt(() -> stats.countMatches())));
        cards.add(makeCard("Returns", safeInt(() -> stats.countReturns())));
        add(cards, "span, growx");

        // Chart 1: Items by Category
        Map<String, Integer> byCat = safeMap(stats::itemsByCategory);
        if (byCat != null && !byCat.isEmpty()) {
            CategoryChart chart1 = new CategoryChartBuilder().width(400).height(300)
                    .title("Items by Category").xAxisTitle("Category").yAxisTitle("Count").build();
            List<String> x1 = new ArrayList<>(byCat.keySet());
            List<Integer> y1 = new ArrayList<>(byCat.values());
            chart1.addSeries("Items", x1, y1);
            add(new XChartPanel<>(chart1), "grow");
        } else {
            add(new JLabel("No category data available"), "grow");
        }

        // Chart 2: Reports by Month
        Map<String, Integer> byMonth = safeMap(stats::reportsByMonth);
        if (byMonth != null && !byMonth.isEmpty()) {
            CategoryChart chart2 = new CategoryChartBuilder().width(400).height(300)
                    .title("Reports by Month").xAxisTitle("Month").yAxisTitle("Reports").build();
            List<String> x2 = new ArrayList<>(byMonth.keySet());
            List<Integer> y2 = new ArrayList<>(byMonth.values());
            chart2.addSeries("Reports", x2, y2);
            add(new XChartPanel<>(chart2), "grow");
        } else {
            add(new JLabel("No monthly data available"), "grow");
        }
    }

    private JPanel makeCard(String title, int value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel t = new JLabel(title);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 14f));
        JLabel v = new JLabel(String.valueOf(value));
        v.setFont(v.getFont().deriveFont(Font.BOLD, 28f));
        v.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(t, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);

        p.setBackground(new Color(35, 35, 35));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Click to view details
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                switch (title) {
                    case "Users" -> new TableViewer(AdminFrame.this, "All Users", 
                        "SELECT id, name, email, created_at FROM users").setVisible(true);
                    case "Lost" -> new TableViewer(AdminFrame.this, "Lost Items", 
                        "SELECT id, name, category, location, event_date, user_id FROM lost_items").setVisible(true);
                    case "Found" -> new TableViewer(AdminFrame.this, "Found Items", 
                        "SELECT id, name, category, location, event_date, user_id FROM found_items").setVisible(true);
                    case "Matches" -> new TableViewer(AdminFrame.this, "Matches", 
                        "SELECT m.id, l.name as lost_item, f.name as found_item, m.score " +
                        "FROM matches m " +
                        "JOIN lost_items l ON m.lost_item_id=l.id " +
                        "JOIN found_items f ON m.found_item_id=f.id").setVisible(true);
                    case "Returns" -> new TableViewer(AdminFrame.this, "Returns", 
                        "SELECT * FROM returns").setVisible(true);
                }
            }
        });

        return p;
    }

    private int safeInt(Callable<Integer> c) {
        try {
            return c.call();
        } catch (Exception ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    private <T> T safeMap(Callable<T> c) {
        try {
            return c.call();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}