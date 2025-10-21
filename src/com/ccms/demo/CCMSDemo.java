package com.ccms.demo;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;

/**
 * CCMS Demo Application - Advanced Professional UI
 * Enterprise-grade interface with modern design patterns
 */
public class CCMSDemo {
    
    // Professional Color Scheme
    private static final Color PRIMARY_COLOR = new Color(46, 134, 171);      // Corporate Blue
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);    // Light Blue
    private static final Color ACCENT_COLOR = new Color(231, 76, 60);        // Red Accent
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);       // Green
    private static final Color WARNING_COLOR = new Color(243, 156, 18);      // Orange
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);  // Light Gray
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(108, 117, 125);
    private static final Color BORDER_COLOR = new Color(222, 226, 230);
    
    // Professional Fonts
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    
    // Animation and UI Constants
    private static final int ANIMATION_DURATION = 200;
    private static final int CARD_RADIUS = 8;
    private static final int BUTTON_RADIUS = 6;
    
    // Dynamic System Variables
    private static int totalCalls = 1247;
    private static int activeAgents = 24;
    private static double avgResponse = 2.34;
    private static double successRate = 94.2;
    private static double customerSat = 4.8;
    private static double queueTime = 0.75;
    private static double conversionRate = 87.3;
    private static int dailyRevenue = 12450;
    
    // Real-time simulation data
    private static java.util.Random random = new java.util.Random();
    private static java.util.List<String> recentActivities = new java.util.ArrayList<>();
    private static Timer globalUpdateTimer;
    private static JLabel[] metricValueLabels = new JLabel[8];
    private static JPanel activityListPanel;
    
    // Notification system
    private static java.util.Queue<String> notifications = new java.util.LinkedList<>();
    private static JPanel notificationPanel;
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Customize UI defaults for professional appearance
            UIManager.put("Button.font", BUTTON_FONT);
            UIManager.put("Label.font", BODY_FONT);
            UIManager.put("TextField.font", BODY_FONT);
            UIManager.put("Table.font", BODY_FONT);
            UIManager.put("TabbedPane.font", BODY_FONT);
            
            // Initialize dynamic system
            initializeDynamicSystem();
            
            new CCMSDemo().showAdvancedLogin();
        });
    }
    
    private static void initializeDynamicSystem() {
        // Initialize recent activities with sample data
        recentActivities.add("📞 New call from +1-555-0123 - 2 minutes ago");
        recentActivities.add("👤 Agent John Doe went on break - 5 minutes ago");
        recentActivities.add("✅ Call completed successfully - 8 minutes ago");
        recentActivities.add("📊 Daily report generated - 15 minutes ago");
        recentActivities.add("🔄 Call transferred to supervisor - 22 minutes ago");
        
        // Initialize notifications
        notifications.offer("🎯 System performance is optimal");
        notifications.offer("📈 Call volume increased by 15%");
        notifications.offer("⚡ New agent logged in: Sarah Wilson");
        
        // Start global real-time updates
        startGlobalRealTimeUpdates();
    }
    
    private static void startGlobalRealTimeUpdates() {
        if (globalUpdateTimer != null) {
            globalUpdateTimer.cancel();
        }
        
        globalUpdateTimer = new Timer();
        globalUpdateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    updateDynamicMetrics();
                    updateActivityFeed();
                    updateNotifications();
                });
            }
        }, 0, 3000); // Update every 3 seconds
    }
    
    private static void updateDynamicMetrics() {
        // Simulate realistic metric changes
        totalCalls += random.nextInt(5) + 1;
        activeAgents += random.nextInt(3) - 1;
        if (activeAgents < 20) activeAgents = 20;
        if (activeAgents > 30) activeAgents = 30;
        
        avgResponse += (random.nextDouble() - 0.5) * 0.2;
        if (avgResponse < 1.5) avgResponse = 1.5;
        if (avgResponse > 4.0) avgResponse = 4.0;
        
        successRate += (random.nextDouble() - 0.5) * 2;
        if (successRate < 85) successRate = 85;
        if (successRate > 98) successRate = 98;
        
        customerSat += (random.nextDouble() - 0.5) * 0.1;
        if (customerSat < 4.0) customerSat = 4.0;
        if (customerSat > 5.0) customerSat = 5.0;
        
        queueTime += (random.nextDouble() - 0.5) * 0.1;
        if (queueTime < 0.3) queueTime = 0.3;
        if (queueTime > 2.0) queueTime = 2.0;
        
        conversionRate += (random.nextDouble() - 0.5) * 1;
        if (conversionRate < 80) conversionRate = 80;
        if (conversionRate > 95) conversionRate = 95;
        
        dailyRevenue += random.nextInt(200) - 50;
        if (dailyRevenue < 10000) dailyRevenue = 10000;
        
        // Update metric labels if they exist
        updateMetricLabels();
    }
    
    private static void updateMetricLabels() {
        if (metricValueLabels[0] != null) metricValueLabels[0].setText(String.format("%,d", totalCalls));
        if (metricValueLabels[1] != null) metricValueLabels[1].setText(String.valueOf(activeAgents));
        if (metricValueLabels[2] != null) metricValueLabels[2].setText(String.format("%.1f:%.0f", Math.floor(avgResponse), (avgResponse % 1) * 60));
        if (metricValueLabels[3] != null) metricValueLabels[3].setText(String.format("%.1f%%", successRate));
        if (metricValueLabels[4] != null) metricValueLabels[4].setText(String.format("%.1f/5", customerSat));
        if (metricValueLabels[5] != null) metricValueLabels[5].setText(String.format("%.1f:%.0f", Math.floor(queueTime), (queueTime % 1) * 60));
        if (metricValueLabels[6] != null) metricValueLabels[6].setText(String.format("%.1f%%", conversionRate));
        if (metricValueLabels[7] != null) metricValueLabels[7].setText(String.format("$%,d", dailyRevenue));
    }
    
    private static void updateActivityFeed() {
        // Generate new activities randomly
        if (random.nextInt(100) < 30) { // 30% chance
            String[] activities = {
                "📞 Incoming call from +1-555-" + String.format("%04d", random.nextInt(10000)),
                "✅ Call completed - Duration: " + (random.nextInt(300) + 60) + "s",
                "👤 Agent status changed to " + (random.nextBoolean() ? "Available" : "Break"),
                "📊 Performance metric updated",
                "🔄 Call transferred to department",
                "⚡ Queue time reduced by " + (random.nextInt(30) + 10) + "s",
                "🎯 Customer satisfaction rating: " + (4.0 + random.nextDouble()),
                "📈 Call volume spike detected"
            };
            
            String newActivity = activities[random.nextInt(activities.length)] + " - just now";
            recentActivities.add(0, newActivity);
            
            // Keep only last 10 activities
            if (recentActivities.size() > 10) {
                recentActivities.remove(recentActivities.size() - 1);
            }
            
            // Update activity panel if it exists
            if (activityListPanel != null) {
                updateActivityPanel();
            }
        }
    }
    
    private static void updateActivityPanel() {
        activityListPanel.removeAll();
        
        for (int i = 0; i < Math.min(5, recentActivities.size()); i++) {
            String activity = recentActivities.get(i);
            String[] parts = activity.split(" - ");
            if (parts.length >= 2) {
                String icon = parts[0].substring(0, 2);
                String text = parts[0].substring(2).trim();
                String time = parts[1];
                
                JPanel activityItem = createActivityItem(icon, text, time);
                activityListPanel.add(activityItem);
                if (i < 4) {
                    activityListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                }
            }
        }
        
        activityListPanel.revalidate();
        activityListPanel.repaint();
    }
    
    private static void updateNotifications() {
        // Generate new notifications occasionally
        if (random.nextInt(100) < 10) { // 10% chance
            String[] newNotifications = {
                "🚨 High call volume detected",
                "✅ All systems operational",
                "📊 Weekly report ready",
                "⚡ Performance threshold exceeded",
                "🎯 Customer satisfaction improved",
                "📈 Revenue target achieved",
                "🔔 Scheduled maintenance in 1 hour",
                "👥 New agent training completed"
            };
            
            notifications.offer(newNotifications[random.nextInt(newNotifications.length)]);
            
            // Keep only last 5 notifications
            while (notifications.size() > 5) {
                notifications.poll();
            }
        }
    }
    
    private void showAdvancedLogin() {
        JFrame frame = new JFrame();
        frame.setTitle("Call Center Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 700);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        
        // Create main panel with gradient background
        JPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());
        
        // Left panel with branding
        JPanel leftPanel = createBrandingPanel();
        
        // Right panel with login form
        JPanel rightPanel = createLoginFormPanel(frame);
        
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);
        
        frame.add(mainPanel);
        frame.setVisible(true);
        
        // Add subtle entrance animation
        animateFrameEntrance(frame);
    }
    
    private JPanel createBrandingPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setPreferredSize(new Dimension(400, 700));
        panel.setBackground(PRIMARY_COLOR);
        
        // Company branding section
        JPanel brandingContent = new JPanel();
        brandingContent.setLayout(new BoxLayout(brandingContent, BoxLayout.Y_AXIS));
        brandingContent.setBackground(PRIMARY_COLOR);
        brandingContent.setBorder(BorderFactory.createEmptyBorder(80, 40, 80, 40));
        
        // Logo placeholder
        JLabel logoLabel = new JLabel("📞", JLabel.CENTER);
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Company name
        JLabel companyLabel = new JLabel("CCMS", JLabel.CENTER);
        companyLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        companyLabel.setForeground(Color.WHITE);
        companyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Tagline
        JLabel taglineLabel = new JLabel("Call Center Management System", JLabel.CENTER);
        taglineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        taglineLabel.setForeground(new Color(255, 255, 255, 180));
        taglineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Features list
        JPanel featuresPanel = new JPanel();
        featuresPanel.setLayout(new BoxLayout(featuresPanel, BoxLayout.Y_AXIS));
        featuresPanel.setBackground(PRIMARY_COLOR);
        featuresPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        
        String[] features = {
            "✓ Real-time Agent Monitoring",
            "✓ Advanced Call Analytics",
            "✓ Performance Tracking",
            "✓ Comprehensive Reporting",
            "✓ Secure Authentication"
        };
        
        for (String feature : features) {
            JLabel featureLabel = new JLabel(feature);
            featureLabel.setFont(BODY_FONT);
            featureLabel.setForeground(new Color(255, 255, 255, 200));
            featureLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            featureLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
            featuresPanel.add(featureLabel);
        }
        
        brandingContent.add(logoLabel);
        brandingContent.add(Box.createRigidArea(new Dimension(0, 20)));
        brandingContent.add(companyLabel);
        brandingContent.add(Box.createRigidArea(new Dimension(0, 10)));
        brandingContent.add(taglineLabel);
        brandingContent.add(featuresPanel);
        
        panel.add(brandingContent, BorderLayout.CENTER);
        
        // Version info at bottom
        JLabel versionLabel = new JLabel("Version 2.0 Enterprise", JLabel.CENTER);
        versionLabel.setFont(SMALL_FONT);
        versionLabel.setForeground(new Color(255, 255, 255, 150));
        versionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panel.add(versionLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createLoginFormPanel(JFrame parentFrame) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        
        // Main form container
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new GridBagLayout());
        formContainer.setBackground(BACKGROUND_COLOR);
        
        // Login card
        JPanel loginCard = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        loginCard.setLayout(new BorderLayout());
        loginCard.setPreferredSize(new Dimension(400, 500));
        loginCard.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        
        JLabel welcomeLabel = new JLabel("Welcome Back", JLabel.CENTER);
        welcomeLabel.setFont(TITLE_FONT);
        welcomeLabel.setForeground(TEXT_PRIMARY);
        
        JLabel subtitleLabel = new JLabel("Sign in to your account", JLabel.CENTER);
        subtitleLabel.setFont(BODY_FONT);
        subtitleLabel.setForeground(TEXT_SECONDARY);
        
        headerPanel.add(welcomeLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.CENTER);
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        
        // Username field
        JTextField usernameField = new JTextField();
        JPanel usernamePanel = createFormFieldWithRef("Username", "Enter your username", usernameField);
        
        // Password field
        JPasswordField passwordField = new JPasswordField();
        JPanel passwordPanel = createFormFieldWithRef("Password", "Enter your password", passwordField);
        
        // Remember me checkbox
        JCheckBox rememberCheckbox = new JCheckBox("Remember me");
        rememberCheckbox.setFont(BODY_FONT);
        rememberCheckbox.setBackground(CARD_COLOR);
        rememberCheckbox.setForeground(TEXT_SECONDARY);
        
        // Login button
        JButton loginButton = createPrimaryButton("Sign In");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Status label
        JLabel statusLabel = new JLabel("", JLabel.CENTER);
        statusLabel.setFont(BODY_FONT);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        formPanel.add(usernamePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(passwordPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(rememberCheckbox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        formPanel.add(loginButton);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(statusLabel);
        
        // Demo credentials info
        JPanel infoPanel = createInfoPanel();
        
        loginCard.add(headerPanel, BorderLayout.NORTH);
        loginCard.add(formPanel, BorderLayout.CENTER);
        loginCard.add(infoPanel, BorderLayout.SOUTH);
        
        // Add login functionality
        ActionListener loginAction = createLoginAction(usernameField, passwordField, statusLabel, parentFrame);
        loginButton.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);
        
        formContainer.add(loginCard);
        panel.add(formContainer, BorderLayout.CENTER);
        
        // Focus on username field
        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
        
        return panel;
    }
    
    // Custom UI Components and Helper Methods
    
    private JPanel createRoundedPanel(Color backgroundColor, int radius) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(backgroundColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
            }
        };
    }
    
    private JPanel createFormField(String labelText, String placeholder) {
        return createFormField(labelText, placeholder, false);
    }
    
    private JPanel createFormFieldWithRef(String labelText, String placeholder, JTextField field) {
        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.Y_AXIS));
        fieldPanel.setBackground(CARD_COLOR);
        
        // Label
        JLabel label = new JLabel(labelText);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Field container with custom styling
        JPanel fieldContainer = new JPanel(new BorderLayout());
        fieldContainer.setBackground(CARD_COLOR);
        fieldContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        
        field.setFont(BODY_FONT);
        field.setBorder(null);
        field.setBackground(CARD_COLOR);
        field.setForeground(TEXT_PRIMARY);
        
        // Add placeholder functionality
        addPlaceholder(field, placeholder);
        
        // Add focus effects
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                fieldContainer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                fieldContainer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });
        
        fieldContainer.add(field, BorderLayout.CENTER);
        
        fieldPanel.add(label);
        fieldPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        fieldPanel.add(fieldContainer);
        
        return fieldPanel;
    }
    
    private JPanel createFormField(String labelText, String placeholder, boolean isPassword) {
        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.Y_AXIS));
        fieldPanel.setBackground(CARD_COLOR);
        
        // Label
        JLabel label = new JLabel(labelText);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Field container with custom styling
        JPanel fieldContainer = new JPanel(new BorderLayout());
        fieldContainer.setBackground(CARD_COLOR);
        fieldContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        
        JTextField field;
        if (isPassword) {
            field = new JPasswordField();
        } else {
            field = new JTextField();
        }
        
        field.setFont(BODY_FONT);
        field.setBorder(null);
        field.setBackground(CARD_COLOR);
        field.setForeground(TEXT_PRIMARY);
        
        // Add placeholder functionality
        addPlaceholder(field, placeholder);
        
        // Add focus effects
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                fieldContainer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                fieldContainer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });
        
        fieldContainer.add(field, BorderLayout.CENTER);
        
        fieldPanel.add(label);
        fieldPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        fieldPanel.add(fieldContainer);
        
        return fieldPanel;
    }
    
    private void addPlaceholder(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(TEXT_SECONDARY);
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_SECONDARY);
                }
            }
        });
    }
    
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(PRIMARY_COLOR.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(SECONDARY_COLOR);
                } else {
                    g2.setColor(PRIMARY_COLOR);
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BUTTON_RADIUS, BUTTON_RADIUS);
                
                // Draw text
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                
                g2.dispose();
            }
        };
        
        button.setFont(BUTTON_FONT);
        button.setPreferredSize(new Dimension(200, 45));
        button.setMaximumSize(new Dimension(200, 45));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private JPanel createInfoPanel() {
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BorderLayout());
        infoPanel.setBackground(new Color(248, 249, 250));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(20, 0, 0, 0)
        ));
        
        JLabel infoTitle = new JLabel("Demo Credentials", JLabel.CENTER);
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoTitle.setForeground(TEXT_PRIMARY);
        
        JPanel credentialsPanel = new JPanel();
        credentialsPanel.setLayout(new BoxLayout(credentialsPanel, BoxLayout.Y_AXIS));
        credentialsPanel.setBackground(new Color(248, 249, 250));
        credentialsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        String[] credentials = {
            "👨‍💼 Admin: admin / admin",
            "👤 Agent: john.doe / password"
        };
        
        for (String cred : credentials) {
            JLabel credLabel = new JLabel(cred, JLabel.CENTER);
            credLabel.setFont(SMALL_FONT);
            credLabel.setForeground(TEXT_SECONDARY);
            credLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            credentialsPanel.add(credLabel);
            credentialsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        infoPanel.add(infoTitle, BorderLayout.NORTH);
        infoPanel.add(credentialsPanel, BorderLayout.CENTER);
        
        return infoPanel;
    }
    
    private ActionListener createLoginAction(JTextField usernameField, JPasswordField passwordField, 
                                           JLabel statusLabel, JFrame parentFrame) {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                
                // Clear placeholder text
                if (username.equals("Enter your username")) username = "";
                if (password.equals("Enter your password")) password = "";
                
                if (username.isEmpty() || password.isEmpty()) {
                    showStatusMessage(statusLabel, "Please enter both username and password", ACCENT_COLOR);
                    return;
                }
                
                // Show loading state
                showStatusMessage(statusLabel, "Authenticating...", PRIMARY_COLOR);
                
                // Make variables effectively final for lambda
                final String finalUsername = username;
                final String finalPassword = password;
                
                // Simulate authentication delay
                Timer timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        SwingUtilities.invokeLater(() -> {
                            if (("admin".equals(finalUsername) && "admin".equals(finalPassword)) ||
                                ("john.doe".equals(finalUsername) && "password".equals(finalPassword))) {
                                
                                showStatusMessage(statusLabel, "Login successful! ✓", SUCCESS_COLOR);
                                
                                // Animate transition to dashboard
                                Timer transitionTimer = new Timer();
                                transitionTimer.schedule(new TimerTask() {
                                    @Override
                                    public void run() {
                                        SwingUtilities.invokeLater(() -> {
                                            parentFrame.dispose();
                                            showAdvancedDashboard(finalUsername);
                                        });
                                    }
                                }, 1000);
                            } else {
                                showStatusMessage(statusLabel, "Invalid credentials ✗", ACCENT_COLOR);
                                passwordField.setText("");
                                addPlaceholder(passwordField, "Enter your password");
                            }
                        });
                    }
                }, 800);
            }
        };
    }
    
    private void showStatusMessage(JLabel label, String message, Color color) {
        label.setText(message);
        label.setForeground(color);
    }
    
    private void animateFrameEntrance(JFrame frame) {
        // Simple fade-in effect without opacity (compatibility fix)
        frame.setVisible(true);
    }
    
    // Custom Components Classes
    
    private class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            GradientPaint gradient = new GradientPaint(
                0, 0, BACKGROUND_COLOR,
                getWidth(), getHeight(), new Color(240, 242, 245)
            );
            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
    
    private class DropShadowBorder extends AbstractBorder {
        private final int shadowSize = 8;
        private final Color shadowColor = new Color(0, 0, 0, 30);
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw shadow
            for (int i = 0; i < shadowSize; i++) {
                g2.setColor(new Color(0, 0, 0, 30 - (i * 3)));
                g2.drawRoundRect(x + i, y + i, width - (i * 2), height - (i * 2), 
                               CARD_RADIUS + i, CARD_RADIUS + i);
            }
            
            g2.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(shadowSize, shadowSize, shadowSize, shadowSize);
        }
    }
    
    private void showLoginDemo() {
        JFrame frame = new JFrame("Call Center Management System - Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);
        frame.setLocationRelativeTo(null);
        
        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("CCMS Demo Login", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Login form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField usernameField = new JTextField(15);
        formPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JPasswordField passwordField = new JPasswordField(15);
        formPanel.add(passwordField, gbc);
        
        // Login button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        JButton loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(100, 30));
        formPanel.add(loginButton, gbc);
        
        // Status label
        JLabel statusLabel = new JLabel("Enter credentials to continue", JLabel.CENTER);
        statusLabel.setForeground(Color.GRAY);
        
        // Demo credentials info
        JPanel infoPanel = new JPanel(new BorderLayout());
        JTextArea infoArea = new JTextArea(
            "Demo Credentials:\n" +
            "Admin: admin / admin\n" +
            "Agent: john.doe / password\n\n" +
            "Note: This is a demo version without database connectivity.\n" +
            "The full version requires MySQL setup."
        );
        infoArea.setEditable(false);
        infoArea.setBackground(frame.getBackground());
        infoArea.setBorder(BorderFactory.createTitledBorder("Demo Information"));
        infoPanel.add(infoArea, BorderLayout.CENTER);
        
        // Add login action
        ActionListener loginAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                
                if (username.isEmpty() || password.isEmpty()) {
                    statusLabel.setText("Please enter both username and password");
                    statusLabel.setForeground(Color.RED);
                    return;
                }
                
                // Demo authentication
                if (("admin".equals(username) && "admin".equals(password)) ||
                    ("john.doe".equals(username) && "password".equals(password))) {
                    
                    statusLabel.setText("Login successful!");
                    statusLabel.setForeground(Color.GREEN);
                    
                    // Show dashboard demo
                    SwingUtilities.invokeLater(() -> {
                        frame.dispose();
                        showDashboardDemo(username);
                    });
                } else {
                    statusLabel.setText("Invalid credentials");
                    statusLabel.setForeground(Color.RED);
                    passwordField.setText("");
                }
            }
        };
        
        loginButton.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);
        
        // Layout
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(infoPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        frame.add(mainPanel);
        frame.setVisible(true);
        
        // Focus on username field
        usernameField.requestFocusInWindow();
    }
    
    private void showAdvancedDashboard(String username) {
        JFrame frame = new JFrame("CCMS Dashboard - " + username);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 900);
        frame.setLocationRelativeTo(null);
        frame.setBackground(BACKGROUND_COLOR);
        
        // Create main layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Top navigation bar
        JPanel navBar = createNavigationBar(username, frame);
        
        // Sidebar
        JPanel sidebar = createSidebar(username);
        
        // Main content area
        JPanel contentArea = createContentArea(username);
        
        mainPanel.add(navBar, BorderLayout.NORTH);
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentArea, BorderLayout.CENTER);
        
        frame.add(mainPanel);
        frame.setVisible(true);
        
        // Start real-time updates
        startRealTimeUpdates(frame);
        
        // Animate entrance
        animateFrameEntrance(frame);
    }
    
    private JPanel createNavigationBar(String username, JFrame parentFrame) {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(Color.WHITE);
        navBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));
        navBar.setPreferredSize(new Dimension(0, 70));
        
        // Left side - Logo and title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);
        
        JLabel logoLabel = new JLabel("📞");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        
        JLabel titleLabel = new JLabel("Call Center Management System");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        
        leftPanel.add(logoLabel);
        leftPanel.add(titleLabel);
        
        // Center - Real-time clock
        JLabel clockLabel = new JLabel();
        clockLabel.setFont(BODY_FONT);
        clockLabel.setForeground(TEXT_SECONDARY);
        clockLabel.setHorizontalAlignment(JLabel.CENTER);
        updateClock(clockLabel);
        
        // Right side - Notifications, user info and actions
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setBackground(Color.WHITE);
        
        // Notification bell
        JButton notificationBtn = createNotificationButton();
        
        // System status indicator
        JPanel statusIndicator = createSystemStatusIndicator();
        
        // User avatar and name
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userPanel.setBackground(Color.WHITE);
        
        JLabel avatarLabel = new JLabel(username.equals("admin") ? "👨‍💼" : "👤");
        avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        
        JLabel userLabel = new JLabel(username.equals("admin") ? "Administrator" : "Agent: " + username);
        userLabel.setFont(BODY_FONT);
        userLabel.setForeground(TEXT_PRIMARY);
        
        userPanel.add(avatarLabel);
        userPanel.add(userLabel);
        
        // Logout button
        JButton logoutBtn = createSecondaryButton("Logout");
        logoutBtn.addActionListener(e -> {
            if (globalUpdateTimer != null) {
                globalUpdateTimer.cancel();
            }
            parentFrame.dispose();
            showAdvancedLogin();
        });
        
        rightPanel.add(notificationBtn);
        rightPanel.add(statusIndicator);
        rightPanel.add(userPanel);
        rightPanel.add(logoutBtn);
        
        navBar.add(leftPanel, BorderLayout.WEST);
        navBar.add(clockLabel, BorderLayout.CENTER);
        navBar.add(rightPanel, BorderLayout.EAST);
        
        return navBar;
    }
    
    private JPanel createSidebar(String username) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(52, 58, 64));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Navigation items
        String[][] navItems = {
            {"📊", "Dashboard", "true"},
            {"📞", "Calls", "false"},
            {"👥", "Agents", username.equals("admin") ? "false" : "hidden"},
            {"📈", "Analytics", "false"},
            {"📋", "Reports", "false"},
            {"⚙️", "Settings", "false"}
        };
        
        for (String[] item : navItems) {
            if (!"hidden".equals(item[2])) {
                JPanel navItem = createNavItem(item[0], item[1], "true".equals(item[2]));
                sidebar.add(navItem);
                sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        }
        
        // Add flexible space
        sidebar.add(Box.createVerticalGlue());
        
        // Status indicator at bottom
        JPanel statusPanel = createStatusPanel();
        sidebar.add(statusPanel);
        
        return sidebar;
    }
    
    private JPanel createNavItem(String icon, String text, boolean active) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(active ? PRIMARY_COLOR : new Color(52, 58, 64));
        item.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(BODY_FONT);
        textLabel.setForeground(Color.WHITE);
        
        item.add(iconLabel, BorderLayout.WEST);
        item.add(textLabel, BorderLayout.CENTER);
        
        // Hover effect
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!active) {
                    item.setBackground(new Color(73, 80, 87));
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (!active) {
                    item.setBackground(new Color(52, 58, 64));
                }
            }
        });
        
        return item;
    }
    
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(52, 58, 64));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));
        
        JLabel statusTitle = new JLabel("System Status");
        statusTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusTitle.setForeground(Color.WHITE);
        statusTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel statusIndicator = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
        statusIndicator.setBackground(new Color(52, 58, 64));
        
        JLabel statusDot = new JLabel("●");
        statusDot.setFont(new Font("Arial", Font.PLAIN, 12));
        statusDot.setForeground(SUCCESS_COLOR);
        
        JLabel statusText = new JLabel("Online");
        statusText.setFont(SMALL_FONT);
        statusText.setForeground(Color.WHITE);
        
        statusIndicator.add(statusDot);
        statusIndicator.add(statusText);
        
        panel.add(statusTitle);
        panel.add(statusIndicator);
        
        return panel;
    }
    
    private JPanel createContentArea(String username) {
        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BACKGROUND_COLOR);
        contentArea.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // Create tabbed interface
        JTabbedPane tabbedPane = createAdvancedTabbedPane(username);
        contentArea.add(tabbedPane, BorderLayout.CENTER);
        
        return contentArea;
    }
    
    private JTabbedPane createAdvancedTabbedPane(String username) {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(BODY_FONT);
        tabbedPane.setBackground(BACKGROUND_COLOR);
        
        // Dashboard tab
        JPanel dashboardPanel = createAdvancedDashboardPanel(username);
        tabbedPane.addTab("📊 Dashboard", dashboardPanel);
        
        // Calls tab
        JPanel callsPanel = createAdvancedCallsPanel();
        tabbedPane.addTab("📞 Calls", callsPanel);
        
        // Agents tab (admin only)
        if ("admin".equals(username)) {
            JPanel agentsPanel = createAdvancedAgentsPanel();
            tabbedPane.addTab("👥 Agents", agentsPanel);
        }
        
        // Analytics tab
        JPanel analyticsPanel = createAdvancedAnalyticsPanel();
        tabbedPane.addTab("📈 Analytics", analyticsPanel);
        
        // Reports tab
        JPanel reportsPanel = createAdvancedReportsPanel();
        tabbedPane.addTab("📋 Reports", reportsPanel);
        
        return tabbedPane;
    }
    
    // Helper Methods for Advanced UI
    
    private JButton createNotificationButton() {
        JButton button = new JButton("🔔");
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        button.setPreferredSize(new Dimension(40, 40));
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add notification badge
        button.setText("🔔" + (notifications.size() > 0 ? " " + notifications.size() : ""));
        
        button.addActionListener(e -> showNotificationPopup(button));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BACKGROUND_COLOR);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
            }
        });
        
        return button;
    }
    
    private JPanel createSystemStatusIndicator() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        panel.setBackground(Color.WHITE);
        
        JLabel statusDot = new JLabel("●");
        statusDot.setFont(new Font("Arial", Font.PLAIN, 12));
        statusDot.setForeground(SUCCESS_COLOR);
        
        JLabel statusText = new JLabel("Online");
        statusText.setFont(SMALL_FONT);
        statusText.setForeground(TEXT_SECONDARY);
        
        panel.add(statusDot);
        panel.add(statusText);
        
        // Animate status dot
        Timer blinkTimer = new Timer();
        blinkTimer.scheduleAtFixedRate(new TimerTask() {
            boolean visible = true;
            
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    statusDot.setForeground(visible ? SUCCESS_COLOR : BACKGROUND_COLOR);
                    visible = !visible;
                });
            }
        }, 0, 1000);
        
        return panel;
    }
    
    private void showNotificationPopup(JButton button) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        if (notifications.isEmpty()) {
            JMenuItem noNotifications = new JMenuItem("No new notifications");
            noNotifications.setFont(BODY_FONT);
            noNotifications.setEnabled(false);
            popup.add(noNotifications);
        } else {
            for (String notification : notifications) {
                JMenuItem item = new JMenuItem(notification);
                item.setFont(BODY_FONT);
                item.setPreferredSize(new Dimension(300, 35));
                popup.add(item);
            }
            
            popup.addSeparator();
            JMenuItem clearAll = new JMenuItem("Clear All");
            clearAll.setFont(BODY_FONT);
            clearAll.addActionListener(e -> {
                notifications.clear();
                button.setText("🔔");
                popup.setVisible(false);
            });
            popup.add(clearAll);
        }
        
        popup.show(button, 0, button.getHeight());
    }
    
    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(TEXT_SECONDARY);
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BACKGROUND_COLOR);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
            }
        });
        
        return button;
    }
    
    private void updateClock(JLabel clockLabel) {
        Timer clockTimer = new Timer();
        clockTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    LocalDateTime now = LocalDateTime.now();
                    String timeString = now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy - HH:mm:ss"));
                    clockLabel.setText(timeString);
                });
            }
        }, 0, 1000);
    }
    
    private void startRealTimeUpdates(JFrame frame) {
        // Simulate real-time data updates
        Timer updateTimer = new Timer();
        updateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    // Update dashboard metrics, call counts, etc.
                    frame.repaint();
                });
            }
        }, 0, 5000); // Update every 5 seconds
    }
    
    private JPanel createAdvancedDashboardPanel(String username) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        
        // Welcome header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        
        JLabel welcomeLabel = new JLabel("Welcome back, " + (username.equals("admin") ? "Administrator" : username) + "!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(TEXT_PRIMARY);
        
        JLabel subtitleLabel = new JLabel("Here's what's happening in your call center today");
        subtitleLabel.setFont(BODY_FONT);
        subtitleLabel.setForeground(TEXT_SECONDARY);
        
        headerPanel.add(welcomeLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.CENTER);
        
        // Metrics cards
        JPanel metricsPanel = createMetricsPanel();
        
        // Charts and activity
        JPanel chartsPanel = createChartsPanel();
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(metricsPanel, BorderLayout.CENTER);
        panel.add(chartsPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        // Create dynamic metric cards
        String[] icons = {"📞", "👥", "⏱️", "📈", "🎯", "⚡", "📊", "💰"};
        String[] titles = {"Total Calls", "Active Agents", "Avg Response", "Success Rate", 
                          "Customer Satisfaction", "Queue Time", "Conversion Rate", "Revenue Today"};
        String[] changes = {"+12%", "+2", "-8%", "+1.2%", "+0.1", "-15%", "+2.1%", "+18%"};
        
        for (int i = 0; i < 8; i++) {
            JPanel card = createDynamicMetricCard(icons[i], titles[i], changes[i], SUCCESS_COLOR, i);
            panel.add(card);
        }
        
        return panel;
    }
    
    private JPanel createDynamicMetricCard(String icon, String title, String change, Color changeColor, int index) {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(200, 120));
        
        // Icon and title
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(CARD_COLOR);
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(SMALL_FONT);
        titleLabel.setForeground(TEXT_SECONDARY);
        
        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        
        // Value and change
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(CARD_COLOR);
        
        // Create dynamic value label
        JLabel valueLabel = new JLabel(getCurrentMetricValue(index));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_PRIMARY);
        
        // Store reference for updates
        metricValueLabels[index] = valueLabel;
        
        JLabel changeLabel = new JLabel(change);
        changeLabel.setFont(SMALL_FONT);
        changeLabel.setForeground(changeColor);
        
        bottomPanel.add(valueLabel, BorderLayout.WEST);
        bottomPanel.add(changeLabel, BorderLayout.EAST);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(bottomPanel, BorderLayout.SOUTH);
        
        // Add hover animation
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    new DropShadowBorder(),
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(18, 18, 18, 18)
                    )
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    new DropShadowBorder(),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });
        
        return card;
    }
    
    private String getCurrentMetricValue(int index) {
        switch (index) {
            case 0: return String.format("%,d", totalCalls);
            case 1: return String.valueOf(activeAgents);
            case 2: return String.format("%.1f:%.0f", Math.floor(avgResponse), (avgResponse % 1) * 60);
            case 3: return String.format("%.1f%%", successRate);
            case 4: return String.format("%.1f/5", customerSat);
            case 5: return String.format("%.1f:%.0f", Math.floor(queueTime), (queueTime % 1) * 60);
            case 6: return String.format("%.1f%%", conversionRate);
            case 7: return String.format("$%,d", dailyRevenue);
            default: return "N/A";
        }
    }
    
    private JPanel createMetricCard(String icon, String title, String value, String change, Color changeColor) {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(200, 120));
        
        // Icon and title
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(CARD_COLOR);
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(SMALL_FONT);
        titleLabel.setForeground(TEXT_SECONDARY);
        
        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        
        // Value and change
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(CARD_COLOR);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_PRIMARY);
        
        JLabel changeLabel = new JLabel(change);
        changeLabel.setFont(SMALL_FONT);
        changeLabel.setForeground(changeColor);
        
        bottomPanel.add(valueLabel, BorderLayout.WEST);
        bottomPanel.add(changeLabel, BorderLayout.EAST);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(bottomPanel, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel createChartsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setPreferredSize(new Dimension(0, 300));
        
        // Activity feed
        JPanel activityCard = createActivityFeed();
        
        // Performance chart placeholder
        JPanel chartCard = createChartPlaceholder();
        
        panel.add(activityCard);
        panel.add(chartCard);
        
        return panel;
    }
    
    private JPanel createActivityFeed() {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header with live indicator
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        
        JLabel titleLabel = new JLabel("Recent Activity");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        
        JLabel liveIndicator = new JLabel("🔴 LIVE");
        liveIndicator.setFont(SMALL_FONT);
        liveIndicator.setForeground(ACCENT_COLOR);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(liveIndicator, BorderLayout.EAST);
        
        // Dynamic activity list
        activityListPanel = new JPanel();
        activityListPanel.setLayout(new BoxLayout(activityListPanel, BoxLayout.Y_AXIS));
        activityListPanel.setBackground(CARD_COLOR);
        
        // Initialize with current activities
        updateActivityPanel();
        
        JScrollPane scrollPane = new JScrollPane(activityListPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(CARD_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Animate live indicator
        Timer liveTimer = new Timer();
        liveTimer.scheduleAtFixedRate(new TimerTask() {
            boolean visible = true;
            
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    liveIndicator.setText(visible ? "🔴 LIVE" : "⚪ LIVE");
                    visible = !visible;
                });
            }
        }, 0, 800);
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private static JPanel createActivityItem(String icon, String text, String time) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(CARD_COLOR);
        item.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(CARD_COLOR);
        
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(BODY_FONT);
        textLabel.setForeground(TEXT_PRIMARY);
        
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(SMALL_FONT);
        timeLabel.setForeground(TEXT_SECONDARY);
        
        textPanel.add(textLabel, BorderLayout.NORTH);
        textPanel.add(timeLabel, BorderLayout.SOUTH);
        
        item.add(iconLabel, BorderLayout.WEST);
        item.add(textPanel, BorderLayout.CENTER);
        
        return item;
    }
    
    private JPanel createChartPlaceholder() {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header with controls
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        
        JLabel titleLabel = new JLabel("Call Volume Trends");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        controlPanel.setBackground(CARD_COLOR);
        
        JButton refreshBtn = new JButton("🔄");
        refreshBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        refreshBtn.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        refreshBtn.setBackground(BACKGROUND_COLOR);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel timeLabel = new JLabel("Last 24h");
        timeLabel.setFont(SMALL_FONT);
        timeLabel.setForeground(TEXT_SECONDARY);
        
        controlPanel.add(timeLabel);
        controlPanel.add(refreshBtn);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(controlPanel, BorderLayout.EAST);
        
        // Dynamic chart area
        JPanel chartArea = new DynamicChart();
        chartArea.setBackground(CARD_COLOR);
        
        // Refresh button action
        refreshBtn.addActionListener(e -> {
            chartArea.repaint();
            // Add rotation animation
            Timer rotateTimer = new Timer();
            rotateTimer.schedule(new TimerTask() {
                int rotation = 0;
                
                @Override
                public void run() {
                    rotation += 45;
                    if (rotation >= 360) {
                        rotation = 0;
                        rotateTimer.cancel();
                    }
                    
                    SwingUtilities.invokeLater(() -> {
                        refreshBtn.setText(rotation == 0 ? "🔄" : "⟳");
                    });
                }
            }, 0, 50);
        });
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(chartArea, BorderLayout.CENTER);
        
        return card;
    }
    
    // Dynamic Chart Component
    private class DynamicChart extends JPanel {
        private java.util.List<Integer> dataPoints;
        private Timer animationTimer;
        
        public DynamicChart() {
            dataPoints = new java.util.ArrayList<>();
            generateInitialData();
            startAnimation();
        }
        
        private void generateInitialData() {
            dataPoints.clear();
            for (int i = 0; i < 24; i++) {
                dataPoints.add(50 + random.nextInt(100));
            }
        }
        
        private void startAnimation() {
            if (animationTimer != null) {
                animationTimer.cancel();
            }
            
            animationTimer = new Timer();
            animationTimer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    SwingUtilities.invokeLater(() -> {
                        // Add new data point
                        dataPoints.add(50 + random.nextInt(100));
                        if (dataPoints.size() > 24) {
                            dataPoints.remove(0);
                        }
                        repaint();
                    });
                }
            }, 0, 2000);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            int padding = 20;
            
            // Draw grid
            g2.setColor(new Color(240, 240, 240));
            g2.setStroke(new BasicStroke(1));
            for (int i = 0; i < 5; i++) {
                int y = padding + (height - 2 * padding) * i / 4;
                g2.drawLine(padding, y, width - padding, y);
            }
            
            // Draw chart line
            if (dataPoints.size() > 1) {
                g2.setColor(PRIMARY_COLOR);
                g2.setStroke(new BasicStroke(3));
                
                for (int i = 0; i < dataPoints.size() - 1; i++) {
                    int x1 = padding + (width - 2 * padding) * i / (dataPoints.size() - 1);
                    int x2 = padding + (width - 2 * padding) * (i + 1) / (dataPoints.size() - 1);
                    int y1 = height - padding - (height - 2 * padding) * dataPoints.get(i) / 150;
                    int y2 = height - padding - (height - 2 * padding) * dataPoints.get(i + 1) / 150;
                    g2.drawLine(x1, y1, x2, y2);
                }
                
                // Draw data points
                g2.setColor(SECONDARY_COLOR);
                for (int i = 0; i < dataPoints.size(); i++) {
                    int x = padding + (width - 2 * padding) * i / (dataPoints.size() - 1);
                    int y = height - padding - (height - 2 * padding) * dataPoints.get(i) / 150;
                    g2.fillOval(x - 3, y - 3, 6, 6);
                }
            }
            
            g2.dispose();
        }
    }
    
    private JPanel createAdvancedCallsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        
        // Header with call controls
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Call Management Center");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        
        // Call action buttons
        JPanel actionPanel = createCallActionPanel();
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        // Main content area
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        // Active call panel
        JPanel activeCallPanel = createActiveCallPanel();
        
        // Call history panel
        JPanel historyPanel = createCallHistoryPanel();
        
        contentPanel.add(activeCallPanel);
        contentPanel.add(historyPanel);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // Interactive Call Management Components
    
    private JPanel createCallActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(BACKGROUND_COLOR);
        
        JButton startCallBtn = createActionButton("📞 Start Call", PRIMARY_COLOR);
        JButton endCallBtn = createActionButton("📴 End Call", ACCENT_COLOR);
        JButton transferBtn = createActionButton("🔄 Transfer", WARNING_COLOR);
        JButton holdBtn = createActionButton("⏸️ Hold", TEXT_SECONDARY);
        
        // Add interactive functionality
        startCallBtn.addActionListener(e -> handleStartCall());
        endCallBtn.addActionListener(e -> handleEndCall());
        transferBtn.addActionListener(e -> handleTransferCall());
        holdBtn.addActionListener(e -> handleHoldCall());
        
        panel.add(startCallBtn);
        panel.add(endCallBtn);
        panel.add(transferBtn);
        panel.add(holdBtn);
        
        return panel;
    }
    
    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private JPanel createActiveCallPanel() {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(400, 500));
        
        // Header
        JLabel headerLabel = new JLabel("Active Call");
        headerLabel.setFont(HEADER_FONT);
        headerLabel.setForeground(TEXT_PRIMARY);
        
        // Call status indicator
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        statusPanel.setBackground(CARD_COLOR);
        
        JLabel statusDot = new JLabel("●");
        statusDot.setFont(new Font("Arial", Font.PLAIN, 16));
        statusDot.setForeground(SUCCESS_COLOR);
        
        JLabel statusLabel = new JLabel("Ready for calls");
        statusLabel.setFont(BODY_FONT);
        statusLabel.setForeground(TEXT_SECONDARY);
        
        statusPanel.add(statusDot);
        statusPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        statusPanel.add(statusLabel);
        
        // Call form
        JPanel formPanel = createCallForm();
        
        // Call timer
        JPanel timerPanel = createCallTimer();
        
        card.add(headerLabel, BorderLayout.NORTH);
        card.add(statusPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(CARD_COLOR);
        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(timerPanel, BorderLayout.SOUTH);
        
        card.add(bottomPanel, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel createCallForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Customer phone
        JTextField phoneField = new JTextField();
        JPanel phonePanel = createFormFieldWithRef("Customer Phone", "+1-555-0000", phoneField);
        
        // Customer name
        JTextField nameField = new JTextField();
        JPanel namePanel = createFormFieldWithRef("Customer Name", "Enter customer name", nameField);
        
        // Call type
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        typePanel.setBackground(CARD_COLOR);
        
        JLabel typeLabel = new JLabel("Call Type:");
        typeLabel.setFont(BODY_FONT);
        typeLabel.setForeground(TEXT_PRIMARY);
        
        JRadioButton inboundBtn = new JRadioButton("Inbound", true);
        JRadioButton outboundBtn = new JRadioButton("Outbound");
        
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(inboundBtn);
        typeGroup.add(outboundBtn);
        
        inboundBtn.setBackground(CARD_COLOR);
        outboundBtn.setBackground(CARD_COLOR);
        inboundBtn.setFont(BODY_FONT);
        outboundBtn.setFont(BODY_FONT);
        
        typePanel.add(typeLabel);
        typePanel.add(Box.createRigidArea(new Dimension(20, 0)));
        typePanel.add(inboundBtn);
        typePanel.add(Box.createRigidArea(new Dimension(10, 0)));
        typePanel.add(outboundBtn);
        
        // Notes
        JTextArea notesArea = new JTextArea(3, 20);
        notesArea.setFont(BODY_FONT);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        
        JLabel notesLabel = new JLabel("Call Notes:");
        notesLabel.setFont(BODY_FONT);
        notesLabel.setForeground(TEXT_PRIMARY);
        
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setPreferredSize(new Dimension(300, 80));
        
        panel.add(phonePanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(namePanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(typePanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(notesLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(notesScroll);
        
        return panel;
    }
    
    private JPanel createCallTimer() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JLabel timerLabel = new JLabel("00:00:00", JLabel.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        timerLabel.setForeground(PRIMARY_COLOR);
        
        JLabel durationLabel = new JLabel("Call Duration", JLabel.CENTER);
        durationLabel.setFont(SMALL_FONT);
        durationLabel.setForeground(TEXT_SECONDARY);
        
        panel.add(durationLabel, BorderLayout.NORTH);
        panel.add(timerLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createCallHistoryPanel() {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header with search
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        
        JLabel titleLabel = new JLabel("Call History");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        
        JTextField searchField = new JTextField(15);
        searchField.setFont(BODY_FONT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        addPlaceholder(searchField, "Search calls...");
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(searchField, BorderLayout.EAST);
        
        // Call history table
        String[] columns = {"Time", "Customer", "Phone", "Duration", "Status", "Notes"};
        Object[][] data = {
            {"14:32", "John Smith", "+1-555-0123", "5:23", "Completed", "Issue resolved"},
            {"14:15", "Jane Doe", "+1-555-0456", "3:45", "Completed", "Product inquiry"},
            {"13:58", "Mike Johnson", "+1-555-0789", "2:10", "Transferred", "Technical support"},
            {"13:42", "Sarah Wilson", "+1-555-0321", "7:32", "Completed", "Billing question"},
            {"13:25", "David Brown", "+1-555-0654", "1:45", "No Answer", "Follow-up needed"}
        };
        
        JTable historyTable = new JTable(data, columns);
        historyTable.setFont(BODY_FONT);
        historyTable.setRowHeight(30);
        historyTable.getTableHeader().setFont(BODY_FONT);
        historyTable.getTableHeader().setBackground(BACKGROUND_COLOR);
        historyTable.setSelectionBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), PRIMARY_COLOR.getBlue(), 50));
        
        // Custom cell renderer for status column
        historyTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) value;
                
                if (!isSelected) {
                    switch (status) {
                        case "Completed":
                            c.setForeground(SUCCESS_COLOR);
                            break;
                        case "Transferred":
                            c.setForeground(WARNING_COLOR);
                            break;
                        case "No Answer":
                            c.setForeground(ACCENT_COLOR);
                            break;
                        default:
                            c.setForeground(TEXT_PRIMARY);
                    }
                } else {
                    c.setForeground(Color.WHITE);
                }
                
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(Box.createRigidArea(new Dimension(0, 15)), BorderLayout.CENTER);
        card.add(scrollPane, BorderLayout.SOUTH);
        
        return card;
    }
    
    // Interactive Call Handlers
    
    private void handleStartCall() {
        JOptionPane.showMessageDialog(null, 
            "📞 Call Started!\n\nTimer is now running.\nPlease fill in customer details.", 
            "Call Management", 
            JOptionPane.INFORMATION_MESSAGE);
        
        // Add to activity feed
        recentActivities.add(0, "📞 New call started - just now");
        if (recentActivities.size() > 10) {
            recentActivities.remove(recentActivities.size() - 1);
        }
        updateActivityPanel();
    }
    
    private void handleEndCall() {
        String[] options = {"Completed", "No Answer", "Transferred", "Dropped"};
        String result = (String) JOptionPane.showInputDialog(null,
            "Select call outcome:",
            "End Call",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);
        
        if (result != null) {
            JOptionPane.showMessageDialog(null,
                "📴 Call Ended!\n\nOutcome: " + result + "\nCall logged successfully.",
                "Call Management",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Add to activity feed
            recentActivities.add(0, "✅ Call completed - Outcome: " + result + " - just now");
            if (recentActivities.size() > 10) {
                recentActivities.remove(recentActivities.size() - 1);
            }
            updateActivityPanel();
        }
    }
    
    private void handleTransferCall() {
        String[] departments = {"Technical Support", "Billing", "Sales", "Supervisor"};
        String department = (String) JOptionPane.showInputDialog(null,
            "Transfer call to:",
            "Transfer Call",
            JOptionPane.QUESTION_MESSAGE,
            null,
            departments,
            departments[0]);
        
        if (department != null) {
            JOptionPane.showMessageDialog(null,
                "🔄 Call Transferred!\n\nTransferred to: " + department + "\nTransfer logged.",
                "Call Management",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Add to activity feed
            recentActivities.add(0, "🔄 Call transferred to " + department + " - just now");
            if (recentActivities.size() > 10) {
                recentActivities.remove(recentActivities.size() - 1);
            }
            updateActivityPanel();
        }
    }
    
    private void handleHoldCall() {
        JOptionPane.showMessageDialog(null,
            "⏸️ Call On Hold!\n\nCustomer is now on hold.\nTimer paused.",
            "Call Management",
            JOptionPane.INFORMATION_MESSAGE);
        
        // Add to activity feed
        recentActivities.add(0, "⏸️ Call placed on hold - just now");
        if (recentActivities.size() > 10) {
            recentActivities.remove(recentActivities.size() - 1);
        }
        updateActivityPanel();
    }
    
    private JPanel createAdvancedAgentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        
        // Header with agent controls
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Agent Management Center");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        
        // Agent action buttons
        JPanel actionPanel = createAgentActionPanel();
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        // Main content area
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        // Agent status panel
        JPanel statusPanel = createAgentStatusPanel();
        
        // Agent details panel
        JPanel detailsPanel = createAgentDetailsPanel();
        
        contentPanel.add(statusPanel);
        contentPanel.add(detailsPanel);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAgentActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(BACKGROUND_COLOR);
        
        JButton addAgentBtn = createActionButton("👤 Add Agent", SUCCESS_COLOR);
        JButton editAgentBtn = createActionButton("✏️ Edit Agent", PRIMARY_COLOR);
        JButton statusBtn = createActionButton("🔄 Change Status", WARNING_COLOR);
        JButton scheduleBtn = createActionButton("📅 Schedule", SECONDARY_COLOR);
        
        // Add interactive functionality
        addAgentBtn.addActionListener(e -> handleAddAgent());
        editAgentBtn.addActionListener(e -> handleEditAgent());
        statusBtn.addActionListener(e -> handleChangeAgentStatus());
        scheduleBtn.addActionListener(e -> handleAgentSchedule());
        
        panel.add(addAgentBtn);
        panel.add(editAgentBtn);
        panel.add(statusBtn);
        panel.add(scheduleBtn);
        
        return panel;
    }
    
    private JPanel createAgentStatusPanel() {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header
        JLabel headerLabel = new JLabel("Real-Time Agent Status");
        headerLabel.setFont(HEADER_FONT);
        headerLabel.setForeground(TEXT_PRIMARY);
        
        // Status grid
        JPanel statusGrid = new JPanel(new GridLayout(0, 2, 15, 15));
        statusGrid.setBackground(CARD_COLOR);
        statusGrid.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        // Sample agents with different statuses
        String[][] agents = {
            {"John Doe", "EMP001", "Available", "Customer Service"},
            {"Jane Smith", "EMP002", "Busy", "Technical Support"},
            {"Mike Johnson", "EMP003", "Break", "Sales"},
            {"Sarah Wilson", "EMP004", "Available", "Customer Service"},
            {"David Brown", "EMP005", "Offline", "Technical Support"},
            {"Lisa Garcia", "EMP006", "Busy", "Sales"}
        };
        
        for (String[] agent : agents) {
            JPanel agentCard = createAgentStatusCard(agent[0], agent[1], agent[2], agent[3]);
            statusGrid.add(agentCard);
        }
        
        JScrollPane scrollPane = new JScrollPane(statusGrid);
        scrollPane.setBorder(null);
        scrollPane.setBackground(CARD_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        card.add(headerLabel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createAgentStatusCard(String name, String empId, String status, String department) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Agent info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(TEXT_PRIMARY);
        
        JLabel empLabel = new JLabel(empId + " • " + department);
        empLabel.setFont(SMALL_FONT);
        empLabel.setForeground(TEXT_SECONDARY);
        
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        infoPanel.add(empLabel);
        
        // Status indicator
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        statusPanel.setBackground(Color.WHITE);
        
        Color statusColor;
        switch (status) {
            case "Available": statusColor = SUCCESS_COLOR; break;
            case "Busy": statusColor = ACCENT_COLOR; break;
            case "Break": statusColor = WARNING_COLOR; break;
            default: statusColor = TEXT_SECONDARY;
        }
        
        JLabel statusDot = new JLabel("●");
        statusDot.setFont(new Font("Arial", Font.PLAIN, 16));
        statusDot.setForeground(statusColor);
        
        JLabel statusLabel = new JLabel(status);
        statusLabel.setFont(SMALL_FONT);
        statusLabel.setForeground(statusColor);
        
        statusPanel.add(statusDot);
        statusPanel.add(Box.createRigidArea(new Dimension(5, 0)));
        statusPanel.add(statusLabel);
        
        card.add(infoPanel, BorderLayout.WEST);
        card.add(statusPanel, BorderLayout.EAST);
        
        // Add hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        });
        
        return card;
    }
    
    private JPanel createAgentDetailsPanel() {
        JPanel card = createRoundedPanel(CARD_COLOR, CARD_RADIUS);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new DropShadowBorder(),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header
        JLabel headerLabel = new JLabel("Agent Performance Details");
        headerLabel.setFont(HEADER_FONT);
        headerLabel.setForeground(TEXT_PRIMARY);
        
        // Performance table
        String[] columns = {"Agent", "Calls Today", "Avg Duration", "Success Rate", "Customer Rating"};
        Object[][] data = {
            {"John Doe", "23", "4:32", "96%", "4.8/5"},
            {"Jane Smith", "18", "5:15", "94%", "4.7/5"},
            {"Mike Johnson", "31", "3:45", "98%", "4.9/5"},
            {"Sarah Wilson", "15", "6:20", "92%", "4.6/5"},
            {"David Brown", "27", "4:10", "95%", "4.8/5"},
            {"Lisa Garcia", "22", "3:55", "97%", "4.9/5"}
        };
        
        JTable performanceTable = new JTable(data, columns);
        performanceTable.setFont(BODY_FONT);
        performanceTable.setRowHeight(35);
        performanceTable.getTableHeader().setFont(BODY_FONT);
        performanceTable.getTableHeader().setBackground(BACKGROUND_COLOR);
        performanceTable.setSelectionBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), PRIMARY_COLOR.getBlue(), 50));
        
        // Custom cell renderer for success rate column
        performanceTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String rate = (String) value;
                
                if (!isSelected) {
                    double rateValue = Double.parseDouble(rate.replace("%", ""));
                    if (rateValue >= 95) {
                        c.setForeground(SUCCESS_COLOR);
                    } else if (rateValue >= 90) {
                        c.setForeground(WARNING_COLOR);
                    } else {
                        c.setForeground(ACCENT_COLOR);
                    }
                } else {
                    c.setForeground(Color.WHITE);
                }
                
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(performanceTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        
        card.add(headerLabel, BorderLayout.NORTH);
        card.add(Box.createRigidArea(new Dimension(0, 15)), BorderLayout.CENTER);
        card.add(scrollPane, BorderLayout.SOUTH);
        
        return card;
    }
    
    // Interactive Agent Handlers
    
    private void handleAddAgent() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JComboBox<String> deptCombo = new JComboBox<>(new String[]{"Customer Service", "Technical Support", "Sales", "Billing"});
        
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Department:"));
        panel.add(deptCombo);
        
        int result = JOptionPane.showConfirmDialog(null, panel, "Add New Agent", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "👤 Agent Added Successfully!\n\nName: " + name + "\nDepartment: " + deptCombo.getSelectedItem() + "\n\nAgent can now log in to the system.",
                    "Agent Management",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Add to activity feed
                recentActivities.add(0, "👤 New agent added: " + name + " - just now");
                if (recentActivities.size() > 10) {
                    recentActivities.remove(recentActivities.size() - 1);
                }
                updateActivityPanel();
            }
        }
    }
    
    private void handleEditAgent() {
        String[] agents = {"John Doe (EMP001)", "Jane Smith (EMP002)", "Mike Johnson (EMP003)", "Sarah Wilson (EMP004)"};
        String selectedAgent = (String) JOptionPane.showInputDialog(null,
            "Select agent to edit:",
            "Edit Agent",
            JOptionPane.QUESTION_MESSAGE,
            null,
            agents,
            agents[0]);
        
        if (selectedAgent != null) {
            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            
            JTextField phoneField = new JTextField("+1-555-0123");
            JTextField emailField = new JTextField("john.doe@company.com");
            JComboBox<String> deptCombo = new JComboBox<>(new String[]{"Customer Service", "Technical Support", "Sales", "Billing"});
            
            panel.add(new JLabel("Phone:"));
            panel.add(phoneField);
            panel.add(new JLabel("Email:"));
            panel.add(emailField);
            panel.add(new JLabel("Department:"));
            panel.add(deptCombo);
            
            int result = JOptionPane.showConfirmDialog(null, panel, "Edit Agent: " + selectedAgent, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                JOptionPane.showMessageDialog(null,
                    "✏️ Agent Updated Successfully!\n\nAgent: " + selectedAgent + "\nChanges have been saved.",
                    "Agent Management",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Add to activity feed
                recentActivities.add(0, "✏️ Agent profile updated: " + selectedAgent.split(" ")[0] + " - just now");
                if (recentActivities.size() > 10) {
                    recentActivities.remove(recentActivities.size() - 1);
                }
                updateActivityPanel();
            }
        }
    }
    
    private void handleChangeAgentStatus() {
        String[] agents = {"John Doe (EMP001)", "Jane Smith (EMP002)", "Mike Johnson (EMP003)", "Sarah Wilson (EMP004)"};
        String selectedAgent = (String) JOptionPane.showInputDialog(null,
            "Select agent:",
            "Change Agent Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            agents,
            agents[0]);
        
        if (selectedAgent != null) {
            String[] statuses = {"Available", "Busy", "Break", "Offline"};
            String newStatus = (String) JOptionPane.showInputDialog(null,
                "Select new status for " + selectedAgent + ":",
                "Change Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                statuses[0]);
            
            if (newStatus != null) {
                JOptionPane.showMessageDialog(null,
                    "🔄 Status Changed!\n\nAgent: " + selectedAgent + "\nNew Status: " + newStatus + "\n\nStatus updated successfully.",
                    "Agent Management",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Add to activity feed
                recentActivities.add(0, "🔄 Agent status changed: " + selectedAgent.split(" ")[0] + " → " + newStatus + " - just now");
                if (recentActivities.size() > 10) {
                    recentActivities.remove(recentActivities.size() - 1);
                }
                updateActivityPanel();
            }
        }
    }
    
    private void handleAgentSchedule() {
        String[] agents = {"John Doe (EMP001)", "Jane Smith (EMP002)", "Mike Johnson (EMP003)", "Sarah Wilson (EMP004)"};
        String selectedAgent = (String) JOptionPane.showInputDialog(null,
            "Select agent to schedule:",
            "Agent Scheduling",
            JOptionPane.QUESTION_MESSAGE,
            null,
            agents,
            agents[0]);
        
        if (selectedAgent != null) {
            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            
            JTextField dateField = new JTextField("2024-12-20");
            JTextField startField = new JTextField("09:00");
            JTextField endField = new JTextField("17:00");
            JTextField breakField = new JTextField("12:00-13:00");
            
            panel.add(new JLabel("Date (YYYY-MM-DD):"));
            panel.add(dateField);
            panel.add(new JLabel("Start Time:"));
            panel.add(startField);
            panel.add(new JLabel("End Time:"));
            panel.add(endField);
            panel.add(new JLabel("Break Time:"));
            panel.add(breakField);
            
            int result = JOptionPane.showConfirmDialog(null, panel, "Schedule Agent: " + selectedAgent, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                JOptionPane.showMessageDialog(null,
                    "📅 Schedule Created!\n\nAgent: " + selectedAgent + "\nDate: " + dateField.getText() + "\nShift: " + startField.getText() + " - " + endField.getText() + "\n\nSchedule saved successfully.",
                    "Agent Management",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Add to activity feed
                recentActivities.add(0, "📅 Schedule created for " + selectedAgent.split(" ")[0] + " - just now");
                if (recentActivities.size() > 10) {
                    recentActivities.remove(recentActivities.size() - 1);
                }
                updateActivityPanel();
            }
        }
    }
    
    private JPanel createAdvancedAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("Analytics Dashboard");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel contentLabel = new JLabel("<html><center>Advanced analytics and reporting features<br/>Real-time performance metrics and insights</center></html>");
        contentLabel.setFont(BODY_FONT);
        contentLabel.setForeground(TEXT_SECONDARY);
        contentLabel.setHorizontalAlignment(JLabel.CENTER);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(contentLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAdvancedReportsPanel() {
        // Implementation for advanced reports panel
        return createReportsPanel(); // Use existing implementation for now
    }
    
    private void showDashboardDemo(String username) {
        JFrame frame = new JFrame("CCMS Dashboard - " + username);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        
        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Dashboard tab
        JPanel dashboardPanel = createDashboardPanel(username);
        tabbedPane.addTab("Dashboard", dashboardPanel);
        
        // Calls tab (if admin or agent)
        JPanel callsPanel = createCallsPanel();
        tabbedPane.addTab("Calls", callsPanel);
        
        // Agents tab (if admin)
        if ("admin".equals(username)) {
            JPanel agentsPanel = createAgentsPanel();
            tabbedPane.addTab("Agents", agentsPanel);
        }
        
        // Reports tab
        JPanel reportsPanel = createReportsPanel();
        tabbedPane.addTab("Reports", reportsPanel);
        
        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> {
            frame.dispose();
            showLoginDemo();
        });
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        
        frame.setJMenuBar(menuBar);
        frame.add(tabbedPane);
        frame.setVisible(true);
    }
    
    private JPanel createDashboardPanel(String username) {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Welcome message
        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Today's Statistics"));
        
        statsPanel.add(createStatCard("Total Calls", "127", Color.BLUE));
        statsPanel.add(createStatCard("Active Agents", "8", Color.GREEN));
        statsPanel.add(createStatCard("Avg Call Time", "4:32", Color.ORANGE));
        statsPanel.add(createStatCard("Success Rate", "94%", Color.MAGENTA));
        
        // Recent activity
        JPanel activityPanel = new JPanel(new BorderLayout());
        activityPanel.setBorder(BorderFactory.createTitledBorder("Recent Activity"));
        
        String[] columns = {"Time", "Agent", "Action", "Details"};
        Object[][] data = {
            {"14:32", "John Doe", "Call Completed", "Customer: +1234567890"},
            {"14:28", "Jane Smith", "Call Started", "Customer: +1234567891"},
            {"14:25", "Admin", "Agent Added", "New agent: Mike Johnson"},
            {"14:20", "John Doe", "Status Changed", "Available -> Busy"}
        };
        
        JTable activityTable = new JTable(data, columns);
        activityTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(activityTable);
        activityPanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(welcomeLabel, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(activityPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createCallsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Call controls
        JPanel controlPanel = new JPanel(new FlowLayout());
        JButton startCallBtn = new JButton("Start Call");
        JButton endCallBtn = new JButton("End Call");
        JButton transferBtn = new JButton("Transfer");
        
        controlPanel.add(startCallBtn);
        controlPanel.add(endCallBtn);
        controlPanel.add(transferBtn);
        
        // Call history table
        String[] columns = {"Call ID", "Customer", "Type", "Duration", "Status", "Agent"};
        Object[][] data = {
            {"#001", "+1234567890", "Inbound", "5:23", "Completed", "John Doe"},
            {"#002", "+1234567891", "Outbound", "3:45", "Completed", "Jane Smith"},
            {"#003", "+1234567892", "Inbound", "2:10", "Active", "John Doe"},
            {"#004", "+1234567893", "Inbound", "7:32", "Completed", "Mike Johnson"}
        };
        
        JTable callTable = new JTable(data, columns);
        callTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(callTable);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAgentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Agent controls
        JPanel controlPanel = new JPanel(new FlowLayout());
        JButton addAgentBtn = new JButton("Add Agent");
        JButton editAgentBtn = new JButton("Edit Agent");
        JButton removeAgentBtn = new JButton("Remove Agent");
        
        controlPanel.add(addAgentBtn);
        controlPanel.add(editAgentBtn);
        controlPanel.add(removeAgentBtn);
        
        // Agents table
        String[] columns = {"ID", "Name", "Department", "Status", "Calls Today", "Performance"};
        Object[][] data = {
            {"EMP001", "John Doe", "Customer Service", "Available", "12", "95%"},
            {"EMP002", "Jane Smith", "Technical Support", "Busy", "8", "92%"},
            {"EMP003", "Mike Johnson", "Sales", "Break", "15", "98%"},
            {"EMP004", "Sarah Wilson", "Customer Service", "Available", "10", "89%"}
        };
        
        JTable agentTable = new JTable(data, columns);
        agentTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(agentTable);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Report controls
        JPanel controlPanel = new JPanel(new FlowLayout());
        JButton dailyReportBtn = new JButton("Daily Report");
        JButton weeklyReportBtn = new JButton("Weekly Report");
        JButton performanceReportBtn = new JButton("Performance Report");
        
        controlPanel.add(dailyReportBtn);
        controlPanel.add(weeklyReportBtn);
        controlPanel.add(performanceReportBtn);
        
        // Report content area
        JTextArea reportArea = new JTextArea();
        reportArea.setText(
            "CALL CENTER DAILY REPORT\n" +
            "========================\n\n" +
            "Date: " + java.time.LocalDate.now() + "\n\n" +
            "SUMMARY:\n" +
            "- Total Calls: 127\n" +
            "- Completed Calls: 119\n" +
            "- Average Call Duration: 4:32\n" +
            "- Customer Satisfaction: 94%\n\n" +
            "AGENT PERFORMANCE:\n" +
            "- John Doe: 12 calls, 95% success rate\n" +
            "- Jane Smith: 8 calls, 92% success rate\n" +
            "- Mike Johnson: 15 calls, 98% success rate\n" +
            "- Sarah Wilson: 10 calls, 89% success rate\n\n" +
            "PEAK HOURS:\n" +
            "- 10:00-11:00: 23 calls\n" +
            "- 14:00-15:00: 31 calls\n" +
            "- 16:00-17:00: 28 calls\n\n" +
            "Note: This is demo data. In the full version,\n" +
            "reports are generated from actual database records."
        );
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(reportArea);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
}