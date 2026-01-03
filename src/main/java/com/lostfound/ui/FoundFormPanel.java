package com.lostfound.ui;

import com.lostfound.dao.FoundItemDAO;
import com.lostfound.model.Item;
import com.lostfound.model.User;
import com.lostfound.util.FilesUtil;
import com.lostfound.util.Validators;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.File;
import java.time.LocalDate;

public class FoundFormPanel extends JPanel {
    private final User user;
    private final JTextField nameTf = new JTextField(28);
    private final JComboBox<String> catCb = new JComboBox<>(new String[]{"Electronics","Documents","Keys","Bags","Clothing","Other"});
    private final JTextArea descTa = new JTextArea(4,28);
    private final JTextField locTf = new JTextField(28);
    private final JFormattedTextField dateTf = new JFormattedTextField("yyyy-mm-dd");
    private final JLabel imgLbl = new JLabel("No image selected");
    private File imgFile;

    private final FoundItemDAO itemDAO = new FoundItemDAO();

    public FoundFormPanel(User user) {
        this.user = user;
        setLayout(new MigLayout("wrap 2", "[right][grow,fill]", "[]10[]10[]10[]10[]10[]20[]"));
        add(new JLabel("Item name:")); add(nameTf);
        add(new JLabel("Category:")); add(catCb);
        add(new JLabel("Description:")); add(new JScrollPane(descTa));
        add(new JLabel("Location:")); add(locTf);
        add(new JLabel("Date (YYYY-MM-DD):")); add(dateTf);
        JButton choose = new JButton("Choose Image"); add(new JLabel("Image:")); add(choose);
        add(new JLabel()); add(imgLbl);
        JButton submit = new JButton("Submit Found Report"); add(new JLabel()); add(submit);

        choose.addActionListener(e -> {
            JFileChooser ch = new JFileChooser();
            if (ch.showOpenDialog(this)==JFileChooser.APPROVE_OPTION) {
                imgFile = ch.getSelectedFile();
                imgLbl.setText(imgFile.getName());
            }
        });
        submit.addActionListener(e -> onSubmit());
    }

    private void onSubmit() {
        System.out.println("\n=== SUBMITTING FOUND ITEM ===");
        
        try {
            Validators.nonEmpty(nameTf.getText(), "Item name");
            Validators.nonEmpty(locTf.getText(), "Location");
            
            Item it = new Item();
            it.type = "FOUND";
            it.name = nameTf.getText().trim();
            it.category = (String) catCb.getSelectedItem();
            it.description = descTa.getText().trim();
            it.location = locTf.getText().trim();
            
            String d = dateTf.getText().trim();
            // CRITICAL FIX: If date is empty, use current date
            if (d.isBlank()) {
                it.eventDate = LocalDate.now();
                System.out.println("No date provided, using current date: " + it.eventDate);
            } else {
                try {
                    it.eventDate = LocalDate.parse(d);
                    System.out.println("Using provided date: " + it.eventDate);
                } catch (Exception ex) {
                    System.err.println("Invalid date format, using current date");
                    it.eventDate = LocalDate.now();
                }
            }
            
            it.userId = user.id;
            
            if (imgFile != null) {
                it.imagePath = FilesUtil.saveToImages(imgFile);
            }
            
            System.out.println("Saving found item to database...");
            System.out.println("  Name: " + it.name);
            System.out.println("  Category: " + it.category);
            System.out.println("  Location: " + it.location);
            System.out.println("  Date: " + it.eventDate);
            System.out.println("  User ID: " + it.userId);
            
            itemDAO.create(it);
            System.out.println("Found item saved successfully");
            
            JOptionPane.showMessageDialog(this, 
                "Found item posted successfully!\n\n" +
                "The system will automatically check for potential matches.\n" +
                "Check the 'Chat' tab if matches are found.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            clear();
            
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error: " + ex.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clear() {
        nameTf.setText("");
        descTa.setText("");
        locTf.setText("");
        dateTf.setText("");
        imgLbl.setText("No image selected");
        catCb.setSelectedIndex(0);
    }
}