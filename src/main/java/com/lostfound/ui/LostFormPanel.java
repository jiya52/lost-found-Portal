package com.lostfound.ui;

import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.Item;
import com.lostfound.model.User;
import com.lostfound.service.MatchingService;
import com.lostfound.service.NotificationService;
import com.lostfound.util.FilesUtil;
import com.lostfound.util.Validators;
import net.miginfocom.swing.MigLayout;
import javax.swing.JOptionPane;
import javax.swing.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class LostFormPanel extends JPanel {
    private final User user;
    private final JTextField nameTf = new JTextField(28);
    private final JComboBox<String> catCb = new JComboBox<>(new String[]{"Electronics","Documents","Keys","Bags","Clothing","Other"});
    private final JTextArea descTa = new JTextArea(4,28);
    private final JTextField locTf = new JTextField(28);
    private final JFormattedTextField dateTf = new JFormattedTextField("yyyy-mm-dd");
    private final JLabel imgLbl = new JLabel("No image selected");
    private File imgFile;

    private final LostItemDAO itemDAO = new LostItemDAO();
    private final MatchingService matching = new MatchingService();
    private final NotificationService notify = new NotificationService();

    public LostFormPanel(User user) {
        this.user = user;
        setLayout(new MigLayout("wrap 2", "[right][grow,fill]", "[]10[]10[]10[]10[]10[]20[]"));
        add(new JLabel("Item name:")); add(nameTf);
        add(new JLabel("Category:")); add(catCb);
        add(new JLabel("Description:")); add(new JScrollPane(descTa));
        add(new JLabel("Location:")); add(locTf);
        add(new JLabel("Date (YYYY-MM-DD):")); add(dateTf);
        JButton choose = new JButton("Choose Image"); add(new JLabel("Image:")); add(choose);
        add(new JLabel()); add(imgLbl);
        JButton submit = new JButton("Submit Lost Report"); add(new JLabel()); add(submit);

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
        System.out.println("\n=== SUBMITTING LOST ITEM ===");
        
        try {
            Validators.nonEmpty(nameTf.getText(), "Item name");
            Validators.nonEmpty(locTf.getText(), "Location");

            Item it = new Item();
            it.type = "LOST";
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

            System.out.println("Saving lost item to database...");
            System.out.println("  Name: " + it.name);
            System.out.println("  Category: " + it.category);
            System.out.println("  Location: " + it.location);
            System.out.println("  Date: " + it.eventDate);
            System.out.println("  User ID: " + it.userId);

            // Save to database
            it = itemDAO.create(it);
            System.out.println("Lost item saved with ID: " + it.id);

            // CRITICAL: Run matching in background to avoid UI freeze
            SwingWorker<List<Integer>, Void> worker = new SwingWorker<>() {
                private int matchCount = 0;
                
                @Override
                protected List<Integer> doInBackground() throws Exception {
                    System.out.println("\nStarting auto-match process...");
                    List<Integer> foundIds = matching.matchForLost(it);
                    matchCount = foundIds.size();
                    System.out.println("Auto-match complete. Found " + matchCount + " matches.\n");
                    return foundIds;
                }

                @Override
                protected void done() {
                    try {
                        List<Integer> foundIds = get();
                        
                        // Show success message
                        String message = "Lost item reported successfully!\n\n" +
                                       "Automatic matching found " + matchCount + " potential match" +
                                       (matchCount == 1 ? "" : "es") + ".\n\n" +
                                       (matchCount > 0 ? "Check the 'Chat' tab to contact finders!" :
                                        "We'll notify you if any matches are found.");
                        
                        JOptionPane.showMessageDialog(
                                LostFormPanel.this,
                                message,
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        // Send notification
                        notify.push("Lost item posted", "Found " + matchCount + " potential matches.");

                        // Clear form
                        clear();
                        imgFile = null;
                        
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(
                                LostFormPanel.this,
                                "Item saved but matching failed: " + ex.getMessage(),
                                "Warning",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                }
            };
            
            worker.execute();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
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