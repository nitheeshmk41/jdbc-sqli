package com.demo;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.sql.SQLException;
import java.awt.*;

/**
 * Light-themed Swing UI that demonstrates vulnerable and secure JDBC login flows.
 */
public final class LoginForm extends JFrame {

    private static final String DEMO_USERNAME = "admin";
    private static final String DEMO_PAYLOAD = "' OR '1'='1";
    private static final String SECURE_SQL_TEMPLATE = "SELECT id, username FROM users WHERE username = ? AND password = ?";

    private final DBConnection dbConnection = new DBConnection();
    private final AuthService authService = new AuthService(dbConnection);

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JRadioButton vulnerableModeButton = new JRadioButton("Vulnerable Mode");
    private final JRadioButton secureModeButton = new JRadioButton("Secure Mode");
    private final JTextArea queryPreviewArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Ready.");
    private final JButton loginButton = new JButton("Login");
    private final JButton demoButton = new JButton("Load Demo Payload");


    public LoginForm() {
        setTitle("SQL Injection Demo");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 760));
        setSize(new Dimension(1080, 820));
        setLocationRelativeTo(null);
        setContentPane(buildContent());
        getRootPane().setDefaultButton(loginButton);
        refreshPreview();
    }

    private JComponent buildContent() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(243, 245, 248));
        outer.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(221, 227, 234), 1, true),
                new EmptyBorder(28, 30, 28, 30)
        ));
        card.setPreferredSize(new Dimension(860, 700));
        card.setMaximumSize(new Dimension(980, Integer.MAX_VALUE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 12, 0);

        card.add(buildHeaderPanel(), gbc);
        gbc.gridy++;
        card.add(buildSafetyBanner(), gbc);
        gbc.gridy++;
        card.add(buildModePanel(), gbc);
        gbc.gridy++;
        card.add(buildFormPanel(), gbc);
        gbc.gridy++;
        card.add(buildButtonPanel(), gbc);
        gbc.gridy++;
        card.add(buildPreviewPanel(), gbc);
        gbc.gridy++;
        card.add(buildStatusPanel(), gbc);

        GridBagConstraints outerConstraints = new GridBagConstraints();
        outerConstraints.gridx = 0;
        outerConstraints.gridy = 0;
        outerConstraints.weightx = 1.0;
        outerConstraints.weighty = 1.0;
        outerConstraints.fill = GridBagConstraints.NONE;
        outerConstraints.anchor = GridBagConstraints.CENTER;
        outer.add(card, outerConstraints);
        return outer;
    }

    private JComponent buildHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("SQL Injection Demo");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Learn why Statement-based concatenation is risky and how PreparedStatement prevents injection.");
        subtitle.setForeground(new Color(95, 105, 120));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(subtitle);
        return panel;
    }

    private JComponent buildSafetyBanner() {
        JLabel banner = new JLabel("Educational use only • Local/demo database only • No destructive SQL is included");
        banner.setOpaque(true);
        banner.setBackground(new Color(238, 245, 255));
        banner.setForeground(new Color(52, 84, 138));
        banner.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 219, 247), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        return banner;
    }

    private JComponent buildModePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panel.setOpaque(false);

        ButtonGroup group = new ButtonGroup();
        group.add(vulnerableModeButton);
        group.add(secureModeButton);
        vulnerableModeButton.setSelected(true);

        vulnerableModeButton.addActionListener(ignored -> refreshPreview());
        secureModeButton.addActionListener(ignored -> refreshPreview());

        panel.add(new JLabel("Mode:"));
        panel.add(vulnerableModeButton);
        panel.add(secureModeButton);
        return panel;
    }

    private JComponent buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        usernameField.putClientProperty("JTextField.placeholderText", "Enter username");
        passwordField.putClientProperty("JTextField.placeholderText", "Enter password or demo payload");
        passwordField.setEchoChar('•');

        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshPreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshPreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshPreview();
            }
        };
        usernameField.getDocument().addDocumentListener(listener);
        passwordField.getDocument().addDocumentListener(listener);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 10, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(createLabel("Username"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(createLabel("Password"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        // Add password field with a small toggle button (eye icon) to show/hide the password
        JPanel pwPanel = new JPanel(new BorderLayout());
        pwPanel.setOpaque(false);
        pwPanel.add(passwordField, BorderLayout.CENTER);

        JToggleButton showButton = new JToggleButton("\uD83D\uDC41"); // eye emoji
        showButton.setFocusable(false);
        showButton.setToolTipText("Show/Hide password");
        showButton.setMargin(new Insets(2, 8, 2, 8));
        showButton.addActionListener(e -> {
            if (showButton.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
            // keep caret position
            passwordField.requestFocusInWindow();
        });
        pwPanel.add(showButton, BorderLayout.EAST);

        panel.add(pwPanel, gbc);

        return panel;
    }

    private JComponent buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panel.setOpaque(false);
        demoButton.addActionListener(ignored -> loadDemoPayload());
        loginButton.addActionListener(ignored -> performLogin());

        stylePrimaryButton(loginButton);
        styleSecondaryButton(demoButton);

        JButton testConnectionButton = new JButton("Test Connection");
        JButton settingsButton = new JButton("DB Settings");

        testConnectionButton.addActionListener(ignored -> testConnection());
        settingsButton.addActionListener(ignored -> openSettingsDialog());

        styleSecondaryButton(testConnectionButton);
        styleSecondaryButton(settingsButton);

        panel.add(demoButton);
        panel.add(loginButton);
        panel.add(testConnectionButton);
        panel.add(settingsButton);
        return panel;
    }

    private JComponent buildPreviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        JLabel label = new JLabel("Query Preview");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(label, BorderLayout.NORTH);

        queryPreviewArea.setEditable(false);
        queryPreviewArea.setLineWrap(true);
        queryPreviewArea.setWrapStyleWord(true);
        queryPreviewArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        queryPreviewArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        queryPreviewArea.setBackground(new Color(250, 251, 253));
        queryPreviewArea.setForeground(new Color(44, 50, 56));

        JScrollPane scrollPane = new JScrollPane(queryPreviewArea);
        scrollPane.setBorder(new CompoundBorder(
                new LineBorder(new Color(226, 231, 236), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        scrollPane.setPreferredSize(new Dimension(0, 170));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JComponent buildStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        statusLabel.setBorder(new EmptyBorder(4, 2, 2, 2));
        statusLabel.setForeground(new Color(92, 99, 110));
        panel.add(statusLabel, BorderLayout.WEST);
        return panel;
    }

    private JComponent buildNotePanel() {
        // Educational note removed by request. Return a small placeholder.
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 0));
        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setBorder(new EmptyBorder(6, 0, 0, 0));
        return label;
    }

    private void stylePrimaryButton(JButton button) {
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setBackground(new Color(52, 120, 246));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
    }

    private void styleSecondaryButton(JButton button) {
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setFocusPainted(false);
        button.setOpaque(true);
    }

    private void loadDemoPayload() {
        usernameField.setText(DEMO_USERNAME);
        passwordField.setText(DEMO_PAYLOAD);
        vulnerableModeButton.setSelected(true);
        statusLabel.setForeground(new Color(92, 99, 110));
        statusLabel.setText("Demo payload loaded. Try logging in with Vulnerable Mode selected.");
        refreshPreview();
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        AuthService.LoginResult result;
        if (secureModeButton.isSelected()) {
            result = authService.secureLogin(username, password);
        } else {
            result = authService.vulnerableLogin(username, password);
        }

        statusLabel.setText(result.statusMessage());
        statusLabel.setForeground(result.success() ? new Color(25, 110, 55) : new Color(176, 53, 53));
        queryPreviewArea.setText(result.queryPreview());
        if (result.success()) {
            // Show a message dialog on successful login
            JOptionPane.showMessageDialog(this, result.statusMessage(), "Login", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshPreview() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (secureModeButton.isSelected()) {
            queryPreviewArea.setText(authService.buildSecurePreview(SECURE_SQL_TEMPLATE, username, password)
                    + "\n\nThe same payload should fail because the SQL structure is fixed.");
        } else {
            queryPreviewArea.setText(authService.buildVulnerableQuery(username, password)
                    + "\n\nTip: enter the demo payload in the password field to bypass the login in vulnerable mode.");
        }
    }

    
    private void openSettingsDialog() {
        SettingsDialog dlg = new SettingsDialog(this, dbConnection);
        dlg.setVisible(true);
        // after dialog closes, refresh preview/status
        refreshPreview();
        statusLabel.setText("Settings updated (if changed). Use Test Connection to verify.");
    }

    private void testConnection() {
        try (var conn = dbConnection.getConnection()) {
            JOptionPane.showMessageDialog(this, "Connection successful.", "Connection Test", JOptionPane.INFORMATION_MESSAGE);
            statusLabel.setText("Connection OK.");
            statusLabel.setForeground(new Color(25, 110, 55));
        } catch (SQLException ex) {
            String msg = "Connection failed: " + ex.getMessage();
            JOptionPane.showMessageDialog(this, msg, "Connection Test", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText(msg);
            statusLabel.setForeground(new Color(176, 53, 53));
        }
    }
}


