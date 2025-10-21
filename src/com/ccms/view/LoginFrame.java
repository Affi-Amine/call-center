package com.ccms.view;

import com.ccms.service.AuthenticationService;
import com.ccms.utils.SessionManager;
import com.ccms.model.entities.User;
import com.ccms.view.admin.AdminDashboard;
import com.ccms.view.agent.AgentDashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.logging.Logger;

/**
 * Login frame for the Call Center Management System
 * Provides secure user authentication with professional UI design
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class LoginFrame extends JFrame {
    
    private static final Logger LOGGER = Logger.getLogger(LoginFrame.class.getName());
    
    // UI Components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JCheckBox rememberMeCheckBox;
    
    // Services
    private final AuthenticationService authService;
    private final SessionManager sessionManager;
    
    // UI Constants
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color ERROR_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    
    /**
     * Creates a new LoginFrame
     */
    public LoginFrame() {
        this.authService = AuthenticationService.getInstance();
        this.sessionManager = SessionManager.getInstance();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
        
        LOGGER.info("Login frame initialized");
    }
    
    /**
     * Initializes all UI components
     */
    private void initializeComponents() {
        // Text fields
        usernameField = new JTextField(20);
        usernameField.setFont(LABEL_FONT);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        passwordField = new JPasswordField(20);
        passwordField.setFont(LABEL_FONT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // Buttons
        loginButton = createStyledButton("Login", PRIMARY_COLOR);
        exitButton = createStyledButton("Exit", new Color(149, 165, 166));
        
        // Labels
        statusLabel = new JLabel(" ");
        statusLabel.setFont(LABEL_FONT);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Progress bar
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setStringPainted(true);
        progressBar.setString("Authenticating...");
        
        // Remember me checkbox
        rememberMeCheckBox = new JCheckBox("Remember me");
        rememberMeCheckBox.setFont(LABEL_FONT);
        rememberMeCheckBox.setOpaque(false);
    }
    
    /**
     * Creates a styled button with the specified text and color
     */
    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = backgroundColor;
            
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker());
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });
        
        return button;
    }
    
    /**
     * Sets up the layout of components
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setOpaque(false);
        
        // Login card
        JPanel loginCard = createLoginCard();
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(50, 50, 50, 50);
        
        mainPanel.add(loginCard, gbc);
        add(mainPanel, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Creates the main login card panel
     */
    private JPanel createLoginCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(40, 40, 40, 40)
        ));
        
        // Title
        JLabel titleLabel = new JLabel("Call Center Management System");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Please sign in to continue");
        subtitleLabel.setFont(LABEL_FONT);
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Form panel
        JPanel formPanel = createFormPanel();
        
        // Button panel
        JPanel buttonPanel = createButtonPanel();
        
        // Status panel
        JPanel statusPanel = createStatusPanel();
        
        // Add components to card
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitleLabel);
        card.add(Box.createVerticalStrut(30));
        card.add(formPanel);
        card.add(Box.createVerticalStrut(20));
        card.add(buttonPanel);
        card.add(Box.createVerticalStrut(15));
        card.add(statusPanel);
        
        return card;
    }
    
    /**
     * Creates the form panel with input fields
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(LABEL_FONT);
        panel.add(usernameLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(LABEL_FONT);
        panel.add(passwordLabel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(passwordField, gbc);
        
        // Remember me
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(rememberMeCheckBox, gbc);
        
        return panel;
    }
    
    /**
     * Creates the button panel
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panel.setOpaque(false);
        
        panel.add(loginButton);
        panel.add(exitButton);
        
        return panel;
    }
    
    /**
     * Creates the status panel
     */
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Creates the footer panel
     */
    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel footerLabel = new JLabel("© 2024 Call Center Management System - Version 1.0");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(127, 140, 141));
        
        panel.add(footerLabel);
        return panel;
    }
    
    /**
     * Sets up event handlers for UI components
     */
    private void setupEventHandlers() {
        // Login button action
        loginButton.addActionListener(new LoginActionListener());
        
        // Exit button action
        exitButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (result == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        
        // Enter key listeners
        KeyListener enterKeyListener = new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginButton.doClick();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {}
            
            @Override
            public void keyTyped(KeyEvent e) {}
        };
        
        usernameField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);
        
        // Focus management
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> loginButton.doClick());
    }
    
    /**
     * Sets up the frame properties
     */
    private void setupFrame() {
        setTitle("CCMS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        
        // Set icon (if available)
        try {
            // You can add an icon here if you have one
            // setIconImage(ImageIO.read(getClass().getResource("/icons/app-icon.png")));
        } catch (Exception e) {
            // Icon not found, continue without it
        }
        
        // Set focus to username field
        SwingUtilities.invokeLater(() -> usernameField.requestFocus());
    }
    
    /**
     * Shows a status message with the specified color
     */
    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }
    
    /**
     * Clears the status message
     */
    private void clearStatus() {
        statusLabel.setText(" ");
    }
    
    /**
     * Shows the progress bar
     */
    private void showProgress() {
        progressBar.setVisible(true);
        loginButton.setEnabled(false);
        exitButton.setEnabled(false);
    }
    
    /**
     * Hides the progress bar
     */
    private void hideProgress() {
        progressBar.setVisible(false);
        loginButton.setEnabled(true);
        exitButton.setEnabled(true);
    }
    
    /**
     * Validates input fields
     */
    private boolean validateInput() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty()) {
            showStatus("Please enter your username", ERROR_COLOR);
            usernameField.requestFocus();
            return false;
        }
        
        if (password.isEmpty()) {
            showStatus("Please enter your password", ERROR_COLOR);
            passwordField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    /**
     * Clears the input fields
     */
    private void clearFields() {
        passwordField.setText("");
        if (!rememberMeCheckBox.isSelected()) {
            usernameField.setText("");
        }
    }
    
    /**
     * Opens the appropriate dashboard based on user role
     */
    private void openDashboard(User user) {
        SwingUtilities.invokeLater(() -> {
            try {
                switch (user.getRole()) {
                    case ADMIN:
                    case SUPERVISOR:
                        new AdminDashboard().setVisible(true);
                        break;
                    case AGENT:
                        new AgentDashboard().setVisible(true);
                        break;
                    default:
                        showStatus("Unknown user role: " + user.getRole(), ERROR_COLOR);
                        return;
                }
                
                // Close login frame
                dispose();
                
            } catch (Exception e) {
                LOGGER.severe("Error opening dashboard: " + e.getMessage());
                showStatus("Error opening dashboard. Please try again.", ERROR_COLOR);
            }
        });
    }
    
    /**
     * Action listener for login button
     */
    private class LoginActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!validateInput()) {
                return;
            }
            
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            // Show progress
            showProgress();
            clearStatus();
            
            // Perform authentication in background thread
            SwingWorker<AuthenticationService.AuthenticationResult, Void> worker = 
                new SwingWorker<AuthenticationService.AuthenticationResult, Void>() {
                
                @Override
                protected AuthenticationService.AuthenticationResult doInBackground() throws Exception {
                    return authService.authenticate(username, password);
                }
                
                @Override
                protected void done() {
                    try {
                        AuthenticationService.AuthenticationResult result = get();
                        
                        hideProgress();
                        
                        if (result.isSuccess()) {
                            // Set session
                            sessionManager.setCurrentSession(result.getSessionId(), result.getUser());
                            
                            showStatus("Login successful! Opening dashboard...", SUCCESS_COLOR);
                            
                            // Clear password for security
                            passwordField.setText("");
                            
                            // Open appropriate dashboard
                            Timer timer = new Timer(1000, evt -> openDashboard(result.getUser()));
                            timer.setRepeats(false);
                            timer.start();
                            
                        } else {
                            showStatus(result.getMessage(), ERROR_COLOR);
                            clearFields();
                            usernameField.requestFocus();
                        }
                        
                    } catch (Exception ex) {
                        hideProgress();
                        LOGGER.severe("Login error: " + ex.getMessage());
                        showStatus("System error. Please try again later.", ERROR_COLOR);
                        clearFields();
                    }
                }
            };
            
            worker.execute();
        }
    }
    
    /**
     * Main method for testing the login frame
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
            } catch (Exception e) {
                // Use default look and feel
            }
            
            new LoginFrame().setVisible(true);
        });
    }
}