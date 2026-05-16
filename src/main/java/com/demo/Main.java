package com.demo;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;

/**
 * Application launcher for the MongoDB injection demo.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applyLookAndFeel();
            new LoginForm().setVisible(true);
        });
    }

    private static void applyLookAndFeel() {
        try {
            FlatLightLaf.setup();
        } catch (Exception ex) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // If the fallback also fails, Swing will keep its default LAF.
            }
        }

        FontUIResource defaultFont = new FontUIResource("Segoe UI", Font.PLAIN, 14);
        UIManager.put("defaultFont", defaultFont);
        UIManager.put("Button.arc", 18);
        UIManager.put("Component.arc", 14);
        UIManager.put("TextComponent.arc", 14);
        UIManager.put("TextField.arc", 14);
        UIManager.put("PasswordField.arc", 14);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("TitlePane.unifiedBackground", true);
    }
}

