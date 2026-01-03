package com.lostfound.ui;

import com.lostfound.dao.UserDAO;
import com.lostfound.model.User;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Objects;

public class LoginFrame extends JFrame {
    private final JComboBox<String> roleCb = new JComboBox<>(new String[]{"User", "Admin"});
    private final JTextField emailTf = new JTextField(24);
    private final JPasswordField passPf = new JPasswordField(24);
    private final JButton loginBtn = new JButton("Login");
    private final JButton registerBtn = new JButton("Create Account");

    private final UserDAO userDAO = new UserDAO();

    // Fixed admin credentials
    private static final String ADMIN_EMAIL = "admin@lostfound.com";
    private static final String ADMIN_PASS = "admin123";

    public LoginFrame() {
        super("Lost & Found Portal — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 380);
        setLocationRelativeTo(null);
        setLayout(new MigLayout("wrap 2", "[grow,fill][grow,fill]", "push[]20[]10[]10[]20[]push"));

        // Title
        JLabel title = new JLabel("Welcome to Lost & Found Portal");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, "span, align center");

        // Role selector
        add(new JLabel("Login as:"));
        add(roleCb, "growx");

        add(new JLabel("Email:"));
        add(emailTf, "growx");

        add(new JLabel("Password:"));
        add(passPf, "growx");

        add(loginBtn, "growx");
        add(registerBtn, "growx");

        // Button styling
        loginBtn.setBackground(new Color(60, 130, 230));
        loginBtn.setForeground(Color.white);
        loginBtn.setFocusPainted(false);
        loginBtn.setFont(loginBtn.getFont().deriveFont(Font.BOLD));

        registerBtn.setBackground(new Color(100, 100, 100));
        registerBtn.setForeground(Color.white);
        registerBtn.setFocusPainted(false);

        // Disable register if admin selected
        roleCb.addActionListener(e -> {
            boolean admin = roleCb.getSelectedItem().equals("Admin");
            registerBtn.setEnabled(!admin);
        });

        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> {
            RegisterDialog d = new RegisterDialog(this);
            d.setVisible(true);
        });
    }

    private void login() {
        String role = (String) roleCb.getSelectedItem();
        String email = emailTf.getText().trim();
        String pass = new String(passPf.getPassword());

        if (email.isBlank() || pass.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password");
            return;
        }

        try {
            if (Objects.equals(role, "Admin")) {
                // Fixed admin login
                if (email.equalsIgnoreCase(ADMIN_EMAIL) && pass.equals(ADMIN_PASS)) {
                    JOptionPane.showMessageDialog(this, "Welcome, Admin!");
                    
                    // CRITICAL FIX: Open admin frame BEFORE disposing login
                    SwingUtilities.invokeLater(() -> {
                        AdminFrame adminFrame = new AdminFrame(this);
                        adminFrame.setVisible(true);
                        this.dispose(); // Dispose AFTER admin frame is created
                    });
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid admin credentials");
                }
            } else {
                // Normal user login
                User u = userDAO.findByEmail(email);
                if (u == null || !Objects.equals(u.passwordHash, Integer.toHexString(pass.hashCode()))) {
                    JOptionPane.showMessageDialog(this, "Invalid email or password");
                    return;
                }
                
                // CRITICAL FIX: Open dashboard BEFORE disposing login
                SwingUtilities.invokeLater(() -> {
                    DashboardFrame dashboard = new DashboardFrame(u);
                    dashboard.setVisible(true);
                    this.dispose(); // Dispose AFTER dashboard is created
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}