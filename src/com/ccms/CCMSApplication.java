package com.ccms;

import com.ccms.config.DatabaseConfig;
import com.ccms.service.AuthenticationService;
import com.ccms.utils.SessionManager;
import com.ccms.view.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Main Application Class for Call Center Management System
 * 
 * This class serves as the entry point for the CCMS application.
 * It initializes the database connection, sets up the UI look and feel,
 * and launches the login screen.
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class CCMSApplication {
    
    private static final Logger LOGGER = Logger.getLogger(CCMSApplication.class.getName());
    
    // Application constants
    public static final String APP_NAME = "Call Center Management System";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_VENDOR = "CCMS Development Team";
    
    /**
     * Main method - Application entry point
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        LOGGER.info("Starting " + APP_NAME + " v" + APP_VERSION);
        
        try {
            // Set system properties for better UI experience
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");
            
            // Initialize the application
            SwingUtilities.invokeLater(() -> {
                try {
                    initializeApplication();
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Failed to initialize application", e);
                    showErrorDialog("Application Initialization Error", 
                        "Failed to start the application: " + e.getMessage());
                    System.exit(1);
                }
            });
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Critical error during application startup", e);
            showErrorDialog("Critical Error", 
                "A critical error occurred during startup: " + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Initializes the application components
     */
    private static void initializeApplication() {
        try {
            // Set look and feel
            setLookAndFeel();
            
            // Initialize database
            initializeDatabase();
            
            // Initialize services
            initializeServices();
            
            // Show splash screen (optional)
            showSplashScreen();
            
            // Launch login screen
            launchLoginScreen();
            
            LOGGER.info("Application initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during application initialization", e);
            throw new RuntimeException("Application initialization failed", e);
        }
    }
    
    /**
     * Sets the application look and feel
     */
    private static void setLookAndFeel() {
        try {
            // Try to use system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
            LOGGER.info("Using system look and feel: " + UIManager.getLookAndFeel().getName());
            
            // Customize UI defaults
            customizeUIDefaults();
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to set system look and feel, using default", e);
            try {
                // Fallback to cross-platform look and feel
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeel());
            } catch (Exception fallbackException) {
                LOGGER.log(Level.WARNING, "Failed to set cross-platform look and feel", fallbackException);
            }
        }
    }
    
    /**
     * Customizes UI defaults for better appearance
     */
    private static void customizeUIDefaults() {
        // Set custom colors and fonts
        UIManager.put("Button.font", new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        UIManager.put("Label.font", new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        UIManager.put("TextField.font", new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        UIManager.put("Table.font", new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        UIManager.put("TableHeader.font", new Font(Font.SANS_SERIF, Font.BOLD, 11));
        
        // Set custom colors
        UIManager.put("Button.background", new Color(52, 152, 219));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Panel.background", new Color(248, 249, 250));
        
        // Set table colors
        UIManager.put("Table.selectionBackground", new Color(52, 152, 219));
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", new Color(220, 220, 220));
        
        LOGGER.info("UI defaults customized");
    }
    
    /**
     * Initializes the database connection
     */
    private static void initializeDatabase() {
        try {
            LOGGER.info("Initializing database connection...");
            
            // Test database connection
            DatabaseConfig.testConnection();
            
            LOGGER.info("Database connection initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database connection", e);
            throw new RuntimeException("Database initialization failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Initializes application services
     */
    private static void initializeServices() {
        try {
            LOGGER.info("Initializing application services...");
            
            // Initialize authentication service
            AuthenticationService.getInstance();
            
            // Initialize session manager
            SessionManager.getInstance();
            
            LOGGER.info("Application services initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize application services", e);
            throw new RuntimeException("Service initialization failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Shows a splash screen (optional)
     */
    private static void showSplashScreen() {
        try {
            // Create and show splash screen
            JWindow splash = createSplashScreen();
            splash.setVisible(true);
            
            // Show splash for 2 seconds
            Thread.sleep(2000);
            
            splash.dispose();
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error showing splash screen", e);
            // Continue without splash screen
        }
    }
    
    /**
     * Creates the splash screen
     */
    private static JWindow createSplashScreen() {
        JWindow splash = new JWindow();
        
        // Create splash panel
        JPanel splashPanel = new JPanel(new BorderLayout());
        splashPanel.setBackground(new Color(52, 152, 219));
        splashPanel.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 2));
        
        // Application title
        JLabel titleLabel = new JLabel(APP_NAME, JLabel.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 20, 10, 20));
        
        // Version label
        JLabel versionLabel = new JLabel("Version " + APP_VERSION, JLabel.CENTER);
        versionLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        versionLabel.setForeground(Color.WHITE);
        
        // Loading label
        JLabel loadingLabel = new JLabel("Loading...", JLabel.CENTER);
        loadingLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
        loadingLabel.setForeground(Color.WHITE);
        loadingLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 40, 20));
        
        // Add components
        splashPanel.add(titleLabel, BorderLayout.NORTH);
        splashPanel.add(versionLabel, BorderLayout.CENTER);
        splashPanel.add(loadingLabel, BorderLayout.SOUTH);
        
        splash.add(splashPanel);
        splash.setSize(400, 200);
        splash.setLocationRelativeTo(null);
        
        return splash;
    }
    
    /**
     * Launches the login screen
     */
    private static void launchLoginScreen() {
        try {
            LOGGER.info("Launching login screen...");
            
            // Create and show login frame
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
            
            LOGGER.info("Login screen launched successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to launch login screen", e);
            throw new RuntimeException("Login screen launch failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Shows an error dialog
     */
    private static void showErrorDialog(String title, String message) {
        try {
            JOptionPane.showMessageDialog(
                null,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception e) {
            // If GUI fails, print to console
            System.err.println(title + ": " + message);
        }
    }
    
    /**
     * Gracefully shuts down the application
     */
    public static void shutdown() {
        try {
            LOGGER.info("Shutting down application...");
            
            // Clear any active sessions
            SessionManager.getInstance().clearAllSessions();
            
            // Close database connections
            DatabaseConfig.closeAllConnections();
            
            LOGGER.info("Application shutdown completed");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error during application shutdown", e);
        } finally {
            System.exit(0);
        }
    }
    
    /**
     * Gets application information
     */
    public static String getApplicationInfo() {
        return String.format("%s v%s by %s", APP_NAME, APP_VERSION, APP_VENDOR);
    }
    
    /**
     * Restarts the application
     */
    public static void restart() {
        try {
            LOGGER.info("Restarting application...");
            
            // Clear sessions and close connections
            SessionManager.getInstance().clearAllSessions();
            DatabaseConfig.closeAllConnections();
            
            // Hide all windows
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
            
            // Restart application
            SwingUtilities.invokeLater(() -> {
                try {
                    initializeApplication();
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Failed to restart application", e);
                    showErrorDialog("Restart Error", 
                        "Failed to restart the application: " + e.getMessage());
                    System.exit(1);
                }
            });
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during application restart", e);
            showErrorDialog("Restart Error", 
                "An error occurred while restarting: " + e.getMessage());
        }
    }
}