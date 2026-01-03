package com.lostfound.ui;

import com.lostfound.dao.DB;
import com.lostfound.model.User;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ReturnVerificationDialog extends JDialog {

    private final JTextField photoPathTf = new JTextField(25);
    private final JButton browseBtn = new JButton("Browse...");
    private final JButton confirmBtn = new JButton("Confirm Return");
    private final JButton cancelBtn = new JButton("Cancel");

    private File selectedFile;
    private final int itemId;
    private final String itemType; // "LOST" or "FOUND"
    private final User finder;
    private final User owner;

    public ReturnVerificationDialog(Window owner, int itemId, String itemType, User finder, User owner) {
        super(owner, "Return Verification", ModalityType.APPLICATION_MODAL);
        this.itemId = itemId;
        this.itemType = itemType;
        this.finder = finder;
        this.owner = owner;

        setSize(450, 250);
        setLocationRelativeTo(owner);
        setLayout(new MigLayout("wrap 2", "[right][grow,fill]", "[]10[]20[]20[]"));

        add(new JLabel("Upload Proof Photo:"));
        add(photoPathTf);
        add(new JLabel(""));
        add(browseBtn, "split 2");

        add(new JLabel());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(confirmBtn);
        buttons.add(cancelBtn);
        add(buttons, "span, align right");

        browseBtn.addActionListener(e -> chooseFile());
        confirmBtn.addActionListener(e -> saveReturnProof());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void chooseFile() {
        JFileChooser fc = new JFileChooser();
        int res = fc.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            photoPathTf.setText(selectedFile.getAbsolutePath());
        }
    }

    private void saveReturnProof() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Please select a proof image first.");
            return;
        }

        try {
            // Save uploaded file to local directory
            File uploadsDir = new File("uploads/return_proofs");
            if (!uploadsDir.exists()) uploadsDir.mkdirs();

            File dest = new File(uploadsDir, selectedFile.getName());
            Files.copy(selectedFile.toPath(), dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            String photoPath = dest.getPath();

            try (Connection conn = DB.get()) {
                conn.setAutoCommit(false);

                // 1️⃣ Insert into returns table
                String sql = "INSERT INTO returns (item_type, item_id, finder_id, owner_id, photo_path) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, itemType);
                    ps.setInt(2, itemId);
                    ps.setInt(3, finder.id);
                    ps.setInt(4, owner.id);
                    ps.setString(5, photoPath);
                    ps.executeUpdate();
                }

                // 2️⃣ Update item as returned in correct table
                String updateSql = itemType.equalsIgnoreCase("LOST") ?
                        "UPDATE lost_items SET is_returned = TRUE WHERE id = ?" :
                        "UPDATE found_items SET is_returned = TRUE WHERE id = ?";
                try (PreparedStatement ps2 = conn.prepareStatement(updateSql)) {
                    ps2.setInt(1, itemId);
                    ps2.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Return verified and recorded successfully!");
                dispose();
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage());
            ex.printStackTrace();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void showDialog(Window parent, int itemId, String itemType, User finder, User owner) {
        ReturnVerificationDialog d = new ReturnVerificationDialog(parent, itemId, itemType, finder, owner);
        d.setVisible(true);
    }
}
