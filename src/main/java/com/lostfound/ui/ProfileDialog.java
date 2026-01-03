package com.lostfound.ui;

import com.lostfound.model.User;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class ProfileDialog extends JDialog {
    public ProfileDialog(Window owner, User user) {
        super(owner, "My Profile", ModalityType.APPLICATION_MODAL);
        setSize(400, 300);
        setLocationRelativeTo(owner);
        setLayout(new MigLayout("wrap 2", "[right][grow,fill]", "[]10[]10[]10[]20[]"));

        JLabel title = new JLabel("Profile Information");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, "span, align center");

        add(new JLabel("User ID:")); add(new JLabel(String.valueOf(user.id)));
        add(new JLabel("Name:")); add(new JLabel(user.name));
        add(new JLabel("Email:")); add(new JLabel(user.email));
        add(new JLabel("Account Created:")); add(new JLabel("Visible in DB"));

        JButton close = new JButton("Close");
        add(new JLabel()); add(close);
        close.addActionListener(e -> dispose());
    }
}
