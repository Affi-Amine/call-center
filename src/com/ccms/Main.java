package com.ccms;

import com.ccms.view.auth.LoginFrame;
import com.ccms.config.database.DatabaseConfig;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Main class for Call Center Management System (CCMS)
 * Entry point of the application
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    
    public static void main(String[] args) {
        try {
            // Set Look and Feel to Nimbus for professional appearance
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            
            // Initialize database configuration
            DatabaseConfig.initialize();
            
            // Launch the application on EDT
            SwingUtilities.invokeLater(() -> {
                try {
                    LoginFrame loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);
                    LOGGER.info("CCMS Application started successfully");
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Failed to start CCMS Application", e);
                }
            });
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize CCMS Application", e);
            System.exit(1);
        }
    }
}