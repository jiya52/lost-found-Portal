package com.lostfound.ui;

import com.lostfound.dao.UserDAO;
import com.lostfound.model.User;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class RegisterDialog extends JDialog {
    private final JTextField nameTf = new JTextField(22);
    private final JTextField emailTf = new JTextField(22);
    private final JPasswordField passPf = new JPasswordField(22);
    private final UserDAO userDAO = new UserDAO();

    public RegisterDialog(Frame owner) {
        super(owner, "Create account", true);
        setSize(480, 320);
        setLocationRelativeTo(owner);
        setLayout(new MigLayout("wrap 2", "[grow,fill][grow,fill]", "[]10[]10[]20[]"));

        add(new JLabel("Full name")); add(nameTf);
        add(new JLabel("Email")); add(emailTf);
        add(new JLabel("Password")); add(passPf);
        JButton create = new JButton("Create");
        add(new JLabel()); add(create);

        create.addActionListener(e -> createUser());
    }

    private void createUser() {
        String name = nameTf.getText().trim();
        String email = emailTf.getText().trim();
        String pass = new String(passPf.getPassword());
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            JOptionPane.showMessageDialog(this, "Fill all fields"); return;
        }
        try {
            User existing = userDAO.findByEmail(email);
            if (existing != null) { JOptionPane.showMessageDialog(this, "Email already registered"); return; }
            User u = userDAO.create(name, email, Integer.toHexString(pass.hashCode()));
            JOptionPane.showMessageDialog(this, "Account created. You can login now.");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }
}
