package com.demo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Small dialog that allows the user to set MongoDB connection details at runtime.
 * Values are saved to system properties so DBConnection will pick them up.
 */
public final class SettingsDialog extends JDialog {

    private final JTextField uriField = new JTextField();
    private final JTextField databaseField = new JTextField();
    private final JTextField collectionField = new JTextField();

    public SettingsDialog(Frame owner, DBConnection dbConnection) {
        super(owner, "MongoDB Settings", true);
        initComponents(dbConnection);
        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents(DBConnection dbConnection) {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        content.add(new JLabel("MongoDB URI"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        uriField.setColumns(40);
        uriField.setText(dbConnection.getMongoUri());
        content.add(uriField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("Database Name"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        databaseField.setText(dbConnection.getDatabaseName());
        content.add(databaseField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("Collection Name"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        collectionField.setText(dbConnection.getCollectionName());
        content.add(collectionField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(cancel);
        btnPanel.add(save);
        content.add(btnPanel, gbc);

        save.addActionListener(e -> applySettings());

        cancel.addActionListener(e -> dispose());

        getContentPane().add(content);
    }

    private void applySettings() {
        String uri = uriField.getText().trim();
        String database = databaseField.getText().trim();
        String collection = collectionField.getText().trim();

        if (!uri.isBlank()) {
            System.setProperty("SQLI_DEMO_MONGODB_URI", uri);
        }
        if (!database.isBlank()) {
            System.setProperty("SQLI_DEMO_MONGODB_DATABASE", database);
        }
        if (!collection.isBlank()) {
            System.setProperty("SQLI_DEMO_MONGODB_COLLECTION", collection);
        }

        JOptionPane.showMessageDialog(this, "Settings saved. Click Test Connection to verify.", "Settings", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}

