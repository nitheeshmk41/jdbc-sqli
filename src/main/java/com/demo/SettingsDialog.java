package com.demo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Small dialog that allows the user to set JDBC URL, username and password at runtime.
 * Values are saved to system properties so DBConnection will pick them up.
 */
public class SettingsDialog extends JDialog {

    private final JTextField urlField = new JTextField();
    private final JTextField userField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public SettingsDialog(Frame owner, DBConnection dbConnection) {
        super(owner, "Database Settings", true);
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

        content.add(new JLabel("JDBC URL"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        urlField.setColumns(40);
        urlField.setText(dbConnection.getJdbcUrl());
        content.add(urlField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("DB User"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        userField.setText(dbConnection.getUsername());
        content.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("DB Password"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        passwordField.setText(dbConnection.getPassword());
        content.add(passwordField, gbc);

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

        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applySettings();
            }
        });

        cancel.addActionListener(e -> dispose());

        getContentPane().add(content);
    }

    private void applySettings() {
        String url = urlField.getText().trim();
        String user = userField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (!url.isBlank()) {
            System.setProperty("SQLI_DEMO_DB_URL", url);
        }
        if (!user.isBlank()) {
            System.setProperty("SQLI_DEMO_DB_USER", user);
        }
        if (!pass.isBlank()) {
            System.setProperty("SQLI_DEMO_DB_PASSWORD", pass);
        }

        JOptionPane.showMessageDialog(this, "Settings saved. Click Test Connection to verify.", "Settings", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}

