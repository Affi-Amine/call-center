package com.ccms.view.agent;

import com.ccms.model.entities.*;
import com.ccms.model.dao.*;
import com.ccms.model.dao.impl.*;
import com.ccms.utils.SessionManager;
import com.ccms.view.LoginFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

/**
 * Agent Dashboard for the Call Center Management System
 * Provides real-time status updates and call logging functionality
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class AgentDashboard extends JFrame {
    
    private static final Logger LOGGER = Logger.getLogger(AgentDashboard.class.getName());
    
    // UI Components
    private JLabel agentNameLabel;
    private JLabel statusLabel;
    private JLabel currentTimeLabel;
    private JButton statusToggleButton;
    private JButton logoutButton;
    private JButton newCallButton;
    private JButton endCallButton;
    private JTable callHistoryTable;
    private DefaultTableModel callTableModel;
    private JTextArea callNotesArea;
    private JTextField customerPhoneField;
    private JComboBox<Call.CallType> callTypeCombo;
    private JComboBox<Call.CallResult> callResultCombo;
    private JLabel totalCallsLabel;
    private JLabel avgDurationLabel;
    private JLabel todayCallsLabel;
    
    // Services and DAOs
    private final SessionManager sessionManager;
    private final AgentDAO agentDAO;
    private final CallDAO callDAO;
    private final PerformanceMetricDAO performanceDAO;
    
    // Current state
    private Agent currentAgent;
    private User currentUser;
    private Call activeCall;
    private Timer refreshTimer;
    private Timer clockTimer;
    
    // UI Constants
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(243, 156, 18);
    private static final Color ERROR_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    
    /**
     * Creates a new AgentDashboard
     */
    public AgentDashboard() {
        this.sessionManager = SessionManager.getInstance();
        this.agentDAO = new AgentDAOImpl();
        this.callDAO = new CallDAOImpl();
        this.performanceDAO = new PerformanceMetricDAOImpl();
        
        initializeData();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
        startTimers();
        
        LOGGER.info("Agent dashboard initialized for: " + currentUser.getUsername());
    }
    
    /**
     * Initializes data from session
     */
    private void initializeData() {
        currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Session expired. Please login again.");
            dispose();
            new LoginFrame().setVisible(true);
            return;
        }
        
        try {
            currentAgent = agentDAO.findByUserId(currentUser.getId());
            if (currentAgent == null) {
                JOptionPane.showMessageDialog(this, "Agent profile not found.");
                dispose();
                return;
            }
        } catch (Exception e) {
            LOGGER.severe("Error loading agent data: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading agent data: " + e.getMessage());
            dispose();
        }
    }
    
    /**
     * Initializes all UI components
     */
    private void initializeComponents() {
        // Header labels
        agentNameLabel = new JLabel("Agent: " + currentUser.getFullName());
        agentNameLabel.setFont(TITLE_FONT);
        agentNameLabel.setForeground(PRIMARY_COLOR);
        
        statusLabel = new JLabel("Status: " + currentAgent.getStatus().toString());
        statusLabel.setFont(LABEL_FONT);
        updateStatusLabelColor();
        
        currentTimeLabel = new JLabel();
        currentTimeLabel.setFont(LABEL_FONT);
        currentTimeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        // Buttons
        statusToggleButton = createStyledButton(getStatusToggleText(), getStatusToggleColor());
        logoutButton = createStyledButton("Logout", ERROR_COLOR);
        newCallButton = createStyledButton("New Call", SUCCESS_COLOR);
        endCallButton = createStyledButton("End Call", WARNING_COLOR);
        endCallButton.setEnabled(false);
        
        // Call form components
        customerPhoneField = new JTextField(15);
        customerPhoneField.setFont(LABEL_FONT);
        
        callTypeCombo = new JComboBox<>(Call.CallType.values());
        callTypeCombo.setFont(LABEL_FONT);
        
        callResultCombo = new JComboBox<>(Call.CallResult.values());
        callResultCombo.setFont(LABEL_FONT);
        callResultCombo.setEnabled(false);
        
        callNotesArea = new JTextArea(4, 30);
        callNotesArea.setFont(LABEL_FONT);
        callNotesArea.setLineWrap(true);
        callNotesArea.setWrapStyleWord(true);
        
        // Statistics labels
        totalCallsLabel = new JLabel("Total Calls: 0");
        totalCallsLabel.setFont(LABEL_FONT);
        
        avgDurationLabel = new JLabel("Avg Duration: 0 min");
        avgDurationLabel.setFont(LABEL_FONT);
        
        todayCallsLabel = new JLabel("Today's Calls: 0");
        todayCallsLabel.setFont(LABEL_FONT);
        
        // Call history table
        setupCallHistoryTable();
    }
    
    /**
     * Sets up the call history table
     */
    private void setupCallHistoryTable() {
        String[] columnNames = {
            "Time", "Customer Phone", "Type", "Duration", "Result", "Notes"
        };
        
        callTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        callHistoryTable = new JTable(callTableModel);
        callHistoryTable.setFont(LABEL_FONT);
        callHistoryTable.setRowHeight(25);
        callHistoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        callHistoryTable.setGridColor(new Color(189, 195, 199));
        
        // Set column widths
        callHistoryTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        callHistoryTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        callHistoryTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        callHistoryTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        callHistoryTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        callHistoryTable.getColumnModel().getColumn(5).setPreferredWidth(200);
        
        // Custom cell renderer for result column
        callHistoryTable.getColumnModel().getColumn(4).setCellRenderer(new CallResultRenderer());
    }
    
    /**
     * Creates a styled button
     */
    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = backgroundColor;
            
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(backgroundColor.darker());
                }
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(originalColor);
                }
            }
        });
        
        return button;
    }
    
    /**
     * Sets up the layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Header panel
        add(createHeaderPanel(), BorderLayout.NORTH);
        
        // Main content
        add(createMainPanel(), BorderLayout.CENTER);
        
        // Status bar
        add(createStatusBar(), BorderLayout.SOUTH);
    }
    
    /**
     * Creates the header panel
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        // Left side - agent info
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setOpaque(false);
        leftPanel.add(agentNameLabel);
        leftPanel.add(Box.createHorizontalStrut(20));
        leftPanel.add(statusLabel);
        
        // Right side - time and buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(currentTimeLabel);
        rightPanel.add(Box.createHorizontalStrut(10));
        rightPanel.add(statusToggleButton);
        rightPanel.add(Box.createHorizontalStrut(5));
        rightPanel.add(logoutButton);
        
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Creates the main panel
     */
    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setOpaque(false);
        
        // Left side - call management
        panel.add(createCallManagementPanel(), BorderLayout.WEST);
        
        // Center - call history
        panel.add(createCallHistoryPanel(), BorderLayout.CENTER);
        
        // Right side - statistics
        panel.add(createStatisticsPanel(), BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Creates the call management panel
     */
    private JPanel createCallManagementPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Call Management"),
            new EmptyBorder(10, 10, 10, 10)
        ));
        panel.setPreferredSize(new Dimension(300, 0));
        
        // Call buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.add(newCallButton);
        buttonPanel.add(endCallButton);
        
        // Call form
        JPanel formPanel = createCallFormPanel();
        
        panel.add(buttonPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(formPanel);
        
        return panel;
    }
    
    /**
     * Creates the call form panel
     */
    private JPanel createCallFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Customer phone
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Customer Phone:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(customerPhoneField, gbc);
        
        // Call type
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Call Type:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(callTypeCombo, gbc);
        
        // Call result
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Call Result:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(callResultCombo, gbc);
        
        // Notes
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        panel.add(new JScrollPane(callNotesArea), gbc);
        
        return panel;
    }
    
    /**
     * Creates the call history panel
     */
    private JPanel createCallHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Call History"),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        JScrollPane scrollPane = new JScrollPane(callHistoryTable);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Creates the statistics panel
     */
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Statistics"),
            new EmptyBorder(10, 10, 10, 10)
        ));
        panel.setPreferredSize(new Dimension(200, 0));
        
        panel.add(totalCallsLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(avgDurationLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(todayCallsLabel);
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    /**
     * Creates the status bar
     */
    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        JLabel statusBarLabel = new JLabel("Ready");
        statusBarLabel.setForeground(Color.WHITE);
        statusBarLabel.setFont(LABEL_FONT);
        
        panel.add(statusBarLabel);
        
        return panel;
    }
    
    /**
     * Sets up event handlers
     */
    private void setupEventHandlers() {
        // Status toggle button
        statusToggleButton.addActionListener(e -> toggleAgentStatus());
        
        // Logout button
        logoutButton.addActionListener(e -> logout());
        
        // New call button
        newCallButton.addActionListener(e -> startNewCall());
        
        // End call button
        endCallButton.addActionListener(e -> endCurrentCall());
        
        // Window closing
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                logout();
            }
        });
    }
    
    /**
     * Sets up the frame
     */
    private void setupFrame() {
        setTitle("CCMS - Agent Dashboard - " + currentUser.getFullName());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        
        // Load and refresh data
        refreshCallHistory();
        refreshStatistics();
    }
    
    /**
     * Starts the refresh and clock timers
     */
    private void startTimers() {
        // Clock timer - updates every second
        clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
        
        // Refresh timer - updates data every 30 seconds
        refreshTimer = new Timer(30000, e -> {
            refreshCallHistory();
            refreshStatistics();
        });
        refreshTimer.start();
        
        // Initial clock update
        updateClock();
    }
    
    /**
     * Updates the clock display
     */
    private void updateClock() {
        LocalDateTime now = LocalDateTime.now();
        String timeString = now.format(DateTimeFormatter.ofPattern("HH:mm:ss - MMM dd, yyyy"));
        currentTimeLabel.setText(timeString);
    }
    
    /**
     * Toggles agent status
     */
    private void toggleAgentStatus() {
        try {
            Agent.Status newStatus = currentAgent.getStatus() == Agent.Status.AVAILABLE 
                ? Agent.Status.OFFLINE 
                : Agent.Status.AVAILABLE;
            
            currentAgent.setStatus(newStatus);
            agentDAO.update(currentAgent);
            
            statusLabel.setText("Status: " + newStatus.toString());
            updateStatusLabelColor();
            statusToggleButton.setText(getStatusToggleText());
            statusToggleButton.setBackground(getStatusToggleColor());
            
            LOGGER.info("Agent status changed to: " + newStatus);
            
        } catch (Exception e) {
            LOGGER.severe("Error updating agent status: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error updating status: " + e.getMessage());
        }
    }
    
    /**
     * Starts a new call
     */
    private void startNewCall() {
        if (activeCall != null) {
            JOptionPane.showMessageDialog(this, "Please end the current call first.");
            return;
        }
        
        String customerPhone = customerPhoneField.getText().trim();
        if (customerPhone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter customer phone number.");
            customerPhoneField.requestFocus();
            return;
        }
        
        try {
            Call.CallType callType = (Call.CallType) callTypeCombo.getSelectedItem();
            
            activeCall = new Call();
            activeCall.setAgentId(currentAgent.getId());
            activeCall.setCustomerPhone(customerPhone);
            activeCall.setCallType(callType);
            activeCall.setStartTime(LocalDateTime.now());
            activeCall.setStatus(Call.CallStatus.IN_PROGRESS);
            
            callDAO.create(activeCall);
            
            // Update UI
            newCallButton.setEnabled(false);
            endCallButton.setEnabled(true);
            callResultCombo.setEnabled(true);
            customerPhoneField.setEnabled(false);
            callTypeCombo.setEnabled(false);
            
            LOGGER.info("New call started: " + activeCall.getId());
            
        } catch (Exception e) {
            LOGGER.severe("Error starting call: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error starting call: " + e.getMessage());
        }
    }
    
    /**
     * Ends the current call
     */
    private void endCurrentCall() {
        if (activeCall == null) {
            return;
        }
        
        try {
            Call.CallResult callResult = (Call.CallResult) callResultCombo.getSelectedItem();
            String notes = callNotesArea.getText().trim();
            
            activeCall.setEndTime(LocalDateTime.now());
            activeCall.setCallResult(callResult);
            activeCall.setNotes(notes);
            activeCall.setStatus(Call.CallStatus.COMPLETED);
            
            callDAO.update(activeCall);
            
            // Reset UI
            newCallButton.setEnabled(true);
            endCallButton.setEnabled(false);
            callResultCombo.setEnabled(false);
            customerPhoneField.setEnabled(true);
            callTypeCombo.setEnabled(true);
            
            // Clear form
            customerPhoneField.setText("");
            callNotesArea.setText("");
            callTypeCombo.setSelectedIndex(0);
            callResultCombo.setSelectedIndex(0);
            
            activeCall = null;
            
            // Refresh data
            refreshCallHistory();
            refreshStatistics();
            
            LOGGER.info("Call ended successfully");
            
        } catch (Exception e) {
            LOGGER.severe("Error ending call: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error ending call: " + e.getMessage());
        }
    }
    
    /**
     * Refreshes the call history table
     */
    private void refreshCallHistory() {
        try {
            List<Call> calls = callDAO.findByAgentId(currentAgent.getId());
            
            // Clear existing data
            callTableModel.setRowCount(0);
            
            // Add new data
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            
            for (Call call : calls) {
                Object[] row = {
                    call.getStartTime().format(formatter),
                    call.getCustomerPhone(),
                    call.getCallType().toString(),
                    call.getDurationMinutes() + " min",
                    call.getCallResult() != null ? call.getCallResult().toString() : "In Progress",
                    call.getNotes() != null ? call.getNotes() : ""
                };
                callTableModel.addRow(row);
            }
            
        } catch (Exception e) {
            LOGGER.severe("Error refreshing call history: " + e.getMessage());
        }
    }
    
    /**
     * Refreshes the statistics
     */
    private void refreshStatistics() {
        try {
            // Total calls
            long totalCalls = callDAO.getCallCountByAgent(currentAgent.getId());
            totalCallsLabel.setText("Total Calls: " + totalCalls);
            
            // Average duration
            double avgDuration = callDAO.getAverageCallDurationByAgent(currentAgent.getId());
            avgDurationLabel.setText(String.format("Avg Duration: %.1f min", avgDuration));
            
            // Today's calls
            LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);
            List<Call> todayCalls = callDAO.findByAgentIdAndDateRange(currentAgent.getId(), startOfDay, endOfDay);
            todayCallsLabel.setText("Today's Calls: " + todayCalls.size());
            
        } catch (Exception e) {
            LOGGER.severe("Error refreshing statistics: " + e.getMessage());
        }
    }
    
    /**
     * Logs out the current user
     */
    private void logout() {
        if (activeCall != null) {
            int result = JOptionPane.showConfirmDialog(
                this,
                "You have an active call. Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
            );
            
            if (result != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        try {
            // Stop timers
            if (refreshTimer != null) {
                refreshTimer.stop();
            }
            if (clockTimer != null) {
                clockTimer.stop();
            }
            
            // Clear session
            sessionManager.logout();
            
            // Close dashboard and show login
            dispose();
            new LoginFrame().setVisible(true);
            
        } catch (Exception e) {
            LOGGER.severe("Error during logout: " + e.getMessage());
        }
    }
    
    /**
     * Gets the status toggle button text
     */
    private String getStatusToggleText() {
        return currentAgent.getStatus() == Agent.Status.AVAILABLE 
            ? "Go Offline" 
            : "Go Available";
    }
    
    /**
     * Gets the status toggle button color
     */
    private Color getStatusToggleColor() {
        return currentAgent.getStatus() == Agent.Status.AVAILABLE 
            ? WARNING_COLOR 
            : SUCCESS_COLOR;
    }
    
    /**
     * Updates the status label color
     */
    private void updateStatusLabelColor() {
        Color color = currentAgent.getStatus() == Agent.Status.AVAILABLE 
            ? SUCCESS_COLOR 
            : WARNING_COLOR;
        statusLabel.setForeground(color);
    }
    
    /**
     * Custom cell renderer for call result column
     */
    private class CallResultRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                String result = value.toString();
                switch (result) {
                    case "SUCCESSFUL":
                        c.setForeground(SUCCESS_COLOR);
                        break;
                    case "FAILED":
                        c.setForeground(ERROR_COLOR);
                        break;
                    case "NO_ANSWER":
                    case "BUSY":
                        c.setForeground(WARNING_COLOR);
                        break;
                    default:
                        c.setForeground(Color.BLACK);
                }
            }
            
            return c;
        }
    }
}