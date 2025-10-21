package com.ccms.view.admin;

import com.ccms.model.entities.*;
import com.ccms.model.dao.*;
import com.ccms.model.dao.impl.*;
import com.ccms.utils.SessionManager;
import com.ccms.view.LoginFrame;
import com.ccms.view.admin.dialogs.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

/**
 * Administrator Dashboard for the Call Center Management System
 * Provides agent management and monitoring features
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class AdminDashboard extends JFrame {
    
    private static final Logger LOGGER = Logger.getLogger(AdminDashboard.class.getName());
    
    // UI Components
    private JTabbedPane tabbedPane;
    private JLabel adminNameLabel;
    private JLabel currentTimeLabel;
    private JButton logoutButton;
    private JButton refreshButton;
    
    // Agent Management Tab
    private JTable agentsTable;
    private DefaultTableModel agentsTableModel;
    private JButton addAgentButton;
    private JButton editAgentButton;
    private JButton deleteAgentButton;
    private JButton viewAgentDetailsButton;
    
    // Call Monitoring Tab
    private JTable callsTable;
    private DefaultTableModel callsTableModel;
    private JComboBox<String> callFilterCombo;
    private JTextField searchField;
    private JButton searchButton;
    
    // Statistics Tab
    private JLabel totalAgentsLabel;
    private JLabel activeAgentsLabel;
    private JLabel totalCallsLabel;
    private JLabel avgCallDurationLabel;
    private JLabel todayCallsLabel;
    private JLabel customerSatisfactionLabel;
    
    // Performance Tab
    private JTable performanceTable;
    private DefaultTableModel performanceTableModel;
    private JComboBox<String> performancePeriodCombo;
    
    // Unified Dashboard + Call Controls
    private JLabel callTimerLabel;
    private JComboBox<AgentItem> callAgentCombo;
    private JComboBox<String> callTypeCombo;
    private JTextField customerPhoneField;
    private JTextField customerNameField;
    private JTextArea callNotesArea;
    private JButton startCallButton;
    private JButton hangUpButton;
    
    // Call state
    private Timer callTimer;
    private Integer activeCallId;
    private LocalDateTime activeCallStart;
    private boolean callInProgress = false;
    
    // Services and DAOs
    private final SessionManager sessionManager;
    private final UserDAO userDAO;
    private final AgentDAO agentDAO;
    private final CallDAO callDAO;
    private final PerformanceMetricDAO performanceDAO;
    
    // Current state
    private User currentUser;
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
     * Creates a new AdminDashboard
     */
    public AdminDashboard() {
        this.sessionManager = SessionManager.getInstance();
        this.userDAO = new UserDAOImpl();
        this.agentDAO = new AgentDAOImpl();
        this.callDAO = new CallDAOImpl();
        this.performanceDAO = new PerformanceMetricDAOImpl();
        
        initializeData();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
        startTimers();
        
        LOGGER.info("Admin dashboard initialized for: " + currentUser.getUsername());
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
        
        if (currentUser.getRole() != User.Role.ADMIN && 
            currentUser.getRole() != User.Role.SUPERVISOR) {
            JOptionPane.showMessageDialog(this, "Access denied. Administrator privileges required.");
            dispose();
            return;
        }
    }
    
    /**
     * Initializes all UI components
     */
    private void initializeComponents() {
        // Header components
        adminNameLabel = new JLabel("Administrator: " + currentUser.getFullName());
        adminNameLabel.setFont(TITLE_FONT);
        adminNameLabel.setForeground(PRIMARY_COLOR);
        
        currentTimeLabel = new JLabel();
        currentTimeLabel.setFont(LABEL_FONT);
        currentTimeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        logoutButton = createStyledButton("Logout", ERROR_COLOR);
        refreshButton = createStyledButton("Refresh", PRIMARY_COLOR);
        
        // Call controls components
        callTimerLabel = new JLabel("00:00");
        callTimerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        callAgentCombo = new JComboBox<>();
        callTypeCombo = new JComboBox<>(new String[]{"OUTBOUND","INBOUND"});
        customerPhoneField = new JTextField(12);
        customerNameField = new JTextField(12);
        callNotesArea = new JTextArea(4, 20);
        callNotesArea.setLineWrap(true);
        callNotesArea.setWrapStyleWord(true);
        startCallButton = createStyledButton("Start Call", SUCCESS_COLOR);
        hangUpButton = createStyledButton("Hang Up", ERROR_COLOR);
        hangUpButton.setEnabled(false);
        loadAgentsIntoCombo();
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(LABEL_FONT);
        
        // Initialize tab components
        initializeAgentManagementTab();
        initializeCallMonitoringTab();
        initializeStatisticsTab();
        initializePerformanceTab();
        
        // Add tabs
        tabbedPane.addTab("Agent Management", createAgentManagementPanel());
        tabbedPane.addTab("Call Monitoring", createCallMonitoringPanel());
        tabbedPane.addTab("Statistics", createStatisticsPanel());
        tabbedPane.addTab("Performance", createPerformancePanel());
    }
    
    /**
     * Initializes agent management tab components
     */
    private void initializeAgentManagementTab() {
        // Agents table
        String[] agentColumns = {
            "ID", "Name", "Username", "Department", "Status", "Phone", "Email", "Hire Date"
        };
        
        agentsTableModel = new DefaultTableModel(agentColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        agentsTable = new JTable(agentsTableModel);
        agentsTable.setFont(LABEL_FONT);
        agentsTable.setRowHeight(25);
        agentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        agentsTable.setGridColor(new Color(189, 195, 199));
        
        // Set column widths
        agentsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        agentsTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        agentsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        agentsTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        agentsTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        agentsTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        agentsTable.getColumnModel().getColumn(6).setPreferredWidth(180);
        agentsTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        
        // Custom renderer for status column
        agentsTable.getColumnModel().getColumn(4).setCellRenderer(new AgentStatusRenderer());
        
        // Buttons
        addAgentButton = createStyledButton("Add Agent", SUCCESS_COLOR);
        editAgentButton = createStyledButton("Edit Agent", PRIMARY_COLOR);
        deleteAgentButton = createStyledButton("Delete Agent", ERROR_COLOR);
        viewAgentDetailsButton = createStyledButton("View Details", new Color(142, 68, 173));
        
        // Initially disable edit/delete buttons
        editAgentButton.setEnabled(false);
        deleteAgentButton.setEnabled(false);
        viewAgentDetailsButton.setEnabled(false);
    }
    
    /**
     * Initializes call monitoring tab components
     */
    private void initializeCallMonitoringTab() {
        // Calls table
        String[] callColumns = {
            "ID", "Agent", "Customer Phone", "Type", "Start Time", "Duration", "Result", "Status"
        };
        
        callsTableModel = new DefaultTableModel(callColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        callsTable = new JTable(callsTableModel);
        callsTable.setFont(LABEL_FONT);
        callsTable.setRowHeight(25);
        callsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        callsTable.setGridColor(new Color(189, 195, 199));
        
        // Set column widths
        callsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        callsTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        callsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        callsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        callsTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        callsTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        callsTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        callsTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        
        // Custom renderers
        callsTable.getColumnModel().getColumn(6).setCellRenderer(new CallResultRenderer());
        callsTable.getColumnModel().getColumn(7).setCellRenderer(new CallStatusRenderer());
        
        // Filter and search components
        callFilterCombo = new JComboBox<>(new String[]{
            "All Calls", "Active Calls", "Completed Calls", "Today's Calls", "This Week"
        });
        callFilterCombo.setFont(LABEL_FONT);
        
        searchField = new JTextField(20);
        searchField.setFont(LABEL_FONT);
        
        searchButton = createStyledButton("Search", PRIMARY_COLOR);
    }
    
    /**
     * Initializes statistics tab components
     */
    private void initializeStatisticsTab() {
        totalAgentsLabel = new JLabel("Total Agents: 0");
        totalAgentsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        activeAgentsLabel = new JLabel("Active Agents: 0");
        activeAgentsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        totalCallsLabel = new JLabel("Total Calls: 0");
        totalCallsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        avgCallDurationLabel = new JLabel("Avg Call Duration: 0 min");
        avgCallDurationLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        todayCallsLabel = new JLabel("Today's Calls: 0");
        todayCallsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        customerSatisfactionLabel = new JLabel("Customer Satisfaction: 0%");
        customerSatisfactionLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    }
    
    /**
     * Initializes performance tab components
     */
    private void initializePerformanceTab() {
        // Performance table
        String[] performanceColumns = {
            "Agent", "Total Calls", "Avg Duration", "Success Rate", "Customer Rating", "Score"
        };
        
        performanceTableModel = new DefaultTableModel(performanceColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        performanceTable = new JTable(performanceTableModel);
        performanceTable.setFont(LABEL_FONT);
        performanceTable.setRowHeight(25);
        performanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        performanceTable.setGridColor(new Color(189, 195, 199));
        
        // Set column widths
        performanceTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        performanceTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        performanceTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        performanceTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        performanceTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        performanceTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        
        // Custom renderer for score column
        performanceTable.getColumnModel().getColumn(5).setCellRenderer(new PerformanceScoreRenderer());
        
        // Period selector
        performancePeriodCombo = new JComboBox<>(new String[]{
            "This Week", "This Month", "Last 30 Days", "This Quarter"
        });
        performancePeriodCombo.setFont(LABEL_FONT);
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
        add(createUnifiedDashboardPanel(), BorderLayout.CENTER);
        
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
        
        // Left side - admin info
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setOpaque(false);
        leftPanel.add(adminNameLabel);
        
        // Right side - time and buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(currentTimeLabel);
        rightPanel.add(Box.createHorizontalStrut(10));
        rightPanel.add(refreshButton);
        rightPanel.add(Box.createHorizontalStrut(5));
        rightPanel.add(logoutButton);
        
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Creates the agent management panel
     */
    private JPanel createAgentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setOpaque(false);
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);
        toolbar.add(addAgentButton);
        toolbar.add(editAgentButton);
        toolbar.add(deleteAgentButton);
        toolbar.add(viewAgentDetailsButton);
        
        // Table
        JScrollPane scrollPane = new JScrollPane(agentsTable);
        scrollPane.setBackground(CARD_COLOR);
        
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Creates the call monitoring panel
     */
    private JPanel createCallMonitoringPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setOpaque(false);
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Filter:"));
        filterPanel.add(callFilterCombo);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        
        // Table
        JScrollPane scrollPane = new JScrollPane(callsTable);
        scrollPane.setBackground(CARD_COLOR);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Creates the statistics panel
     */
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.anchor = GridBagConstraints.CENTER;
        
        // Create statistic cards
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStatCard("Agents", totalAgentsLabel, activeAgentsLabel), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(createStatCard("Calls", totalCallsLabel, todayCallsLabel), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStatCard("Performance", avgCallDurationLabel, customerSatisfactionLabel), gbc);
        
        return panel;
    }
    
    /**
     * Creates a statistics card
     */
    private JPanel createStatCard(String title, JLabel... labels) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(300, 150));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        
        for (JLabel label : labels) {
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(label);
            card.add(Box.createVerticalStrut(5));
        }
        
        return card;
    }
    
    // Unified dashboard panel combining statistics and call controls
    private JPanel createUnifiedDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setOpaque(false);
        
        JPanel statsPanel = createStatisticsPanel();
        JPanel callPanel = createCallControlPanel();
        
        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(callPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    // Call controls card for starting/ending calls with timer and notes
    private JPanel createCallControlPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(340, 380));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JLabel titleLabel = new JLabel("Call Controls");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // Timer
        gbc.gridx = 0; gbc.gridy = 1;
        card.add(new JLabel("Duration:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        card.add(callTimerLabel, gbc);
        
        // Agent selector
        gbc.gridx = 0; gbc.gridy = 2;
        card.add(new JLabel("Agent:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        card.add(callAgentCombo, gbc);
        
        // Call type
        gbc.gridx = 0; gbc.gridy = 3;
        card.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        card.add(callTypeCombo, gbc);
        
        // Customer name
        gbc.gridx = 0; gbc.gridy = 4;
        card.add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        card.add(customerNameField, gbc);
        
        // Customer phone
        gbc.gridx = 0; gbc.gridy = 5;
        card.add(new JLabel("Customer Phone:"), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        card.add(customerPhoneField, gbc);
        
        // Notes
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        card.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 0; gbc.gridy = 7;
        JScrollPane notesScroll = new JScrollPane(callNotesArea);
        notesScroll.setPreferredSize(new Dimension(280, 100));
        card.add(notesScroll, gbc);
        gbc.gridwidth = 1;
        
        // Buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(startCallButton);
        buttonsPanel.add(hangUpButton);
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        card.add(buttonsPanel, gbc);
        
        return card;
    }
    
    // Load agents into the combo box
    private void loadAgentsIntoCombo() {
        try {
            callAgentCombo.removeAllItems();
            List<Agent> agents = agentDAO.findAll();
            for (Agent agent : agents) {
                String name;
                if (agent.getUser() != null) {
                    name = agent.getUser().getFirstName() + " " + agent.getUser().getLastName();
                } else {
                    name = "Agent " + agent.getAgentId();
                }
                callAgentCombo.addItem(new AgentItem(agent.getAgentId(), name));
            }
        } catch (Exception e) {
            LOGGER.severe("Failed to load agents: " + e.getMessage());
        }
    }
    
    // Start a new call and begin the timer
    private void startCall() {
        if (callInProgress) {
            JOptionPane.showMessageDialog(this, "A call is already in progress.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        AgentItem agentItem = (AgentItem) callAgentCombo.getSelectedItem();
        if (agentItem == null) {
            JOptionPane.showMessageDialog(this, "Please select an agent.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String phone = customerPhoneField.getText() != null ? customerPhoneField.getText().trim() : "";
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter customer phone.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name = customerNameField.getText() != null ? customerNameField.getText().trim() : "";
        String notes = callNotesArea.getText() != null ? callNotesArea.getText().trim() : "";
        String typeStr = (String) callTypeCombo.getSelectedItem();
        Call.CallType type = "INBOUND".equalsIgnoreCase(typeStr) ? Call.CallType.INBOUND : Call.CallType.OUTBOUND;
        LocalDateTime now = LocalDateTime.now();
        
        Call call = new Call();
        call.setAgentId(agentItem.getId());
        call.setCustomerPhone(phone);
        call.setCustomerName(name);
        call.setCallType(type);
        call.setStartTime(now);
        call.setNotes(notes);
        
        try {
            int id = callDAO.create(call);
            activeCallId = id;
            activeCallStart = now;
            callInProgress = true;
            startCallButton.setEnabled(false);
            hangUpButton.setEnabled(true);
            
            callTimerLabel.setText("00:00");
            if (callTimer != null) {
                callTimer.stop();
            }
            callTimer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    long seconds = java.time.Duration.between(activeCallStart, LocalDateTime.now()).getSeconds();
                    int minutes = (int) (seconds / 60);
                    int sec = (int) (seconds % 60);
                    callTimerLabel.setText(String.format("%02d:%02d", minutes, sec));
                }
            });
            callTimer.start();
            
            JOptionPane.showMessageDialog(this, "Call started.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            LOGGER.severe("Failed to start call: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to start call: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // End the active call, stop timer, and save notes
    private void hangUpCall() {
        if (!callInProgress || activeCallId == null) {
            JOptionPane.showMessageDialog(this, "No active call to hang up.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            String notes = callNotesArea.getText() != null ? callNotesArea.getText().trim() : "";
            LocalDateTime endTime = LocalDateTime.now();
            boolean ok = callDAO.endCall(activeCallId, endTime, Call.CallResult.COMPLETED, notes);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Failed to end call.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (callTimer != null) {
                callTimer.stop();
            }
            callTimerLabel.setText("00:00");
            callInProgress = false;
            activeCallId = null;
            activeCallStart = null;
            startCallButton.setEnabled(true);
            hangUpButton.setEnabled(false);
            
            JOptionPane.showMessageDialog(this, "Call ended and saved.", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh calls data if table exists
            refreshCallData();
        } catch (Exception e) {
            LOGGER.severe("Failed to end call: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to end call: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Helper class for agent dropdown items
    private static class AgentItem {
        private final int id;
        private final String name;
        AgentItem(int id, String name) {
            this.id = id;
            this.name = name;
        }
        @Override
        public String toString() {
            return name;
        }
        public int getId() { return id; }
        public String getName() { return name; }
    }
    
    /**
     * Creates the performance panel
     */
    private JPanel createPerformancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setOpaque(false);
        
        // Period selector
        JPanel periodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        periodPanel.setOpaque(false);
        periodPanel.add(new JLabel("Period:"));
        periodPanel.add(performancePeriodCombo);
        
        // Table
        JScrollPane scrollPane = new JScrollPane(performanceTable);
        scrollPane.setBackground(CARD_COLOR);
        
        panel.add(periodPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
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
        // Logout button
        logoutButton.addActionListener(e -> logout());
        
        // Refresh button
        refreshButton.addActionListener(e -> refreshAllData());
        
        // Call controls
        startCallButton.addActionListener(e -> startCall());
        hangUpButton.addActionListener(e -> hangUpCall());
        
        // Agent management buttons
        addAgentButton.addActionListener(e -> addAgent());
        editAgentButton.addActionListener(e -> editAgent());
        deleteAgentButton.addActionListener(e -> deleteAgent());
        viewAgentDetailsButton.addActionListener(e -> viewAgentDetails());
        
        // Agent table selection
        agentsTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = agentsTable.getSelectedRow() != -1;
            editAgentButton.setEnabled(hasSelection);
            deleteAgentButton.setEnabled(hasSelection);
            viewAgentDetailsButton.setEnabled(hasSelection);
        });
        
        // Call monitoring
        searchButton.addActionListener(e -> searchCalls());
        callFilterCombo.addActionListener(e -> filterCalls());
        
        // Performance period change
        performancePeriodCombo.addActionListener(e -> refreshPerformanceData());
        
        // Tab change listener
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            switch (selectedIndex) {
                case 0: refreshAgentData(); break;
                case 1: refreshCallData(); break;
                case 2: refreshStatistics(); break;
                case 3: refreshPerformanceData(); break;
            }
        });
        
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
        setTitle("CCMS - Administrator Dashboard - " + currentUser.getFullName());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        
        // Load initial data
        refreshAllData();
    }
    
    /**
     * Starts the timers
     */
    private void startTimers() {
        // Clock timer
        clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
        
        // Refresh timer - updates data every 60 seconds
        refreshTimer = new Timer(60000, e -> refreshAllData());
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
     * Refreshes all data
     */
    private void refreshAllData() {
        SwingUtilities.invokeLater(() -> {
            refreshAgentData();
            refreshCallData();
            refreshStatistics();
            refreshPerformanceData();
        });
    }
    
    /**
     * Refreshes agent data
     */
    private void refreshAgentData() {
        try {
            List<Agent> agents = agentDAO.findAll();
            
            // Clear existing data
            agentsTableModel.setRowCount(0);
            
            // Add new data
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            for (Agent agent : agents) {
                User user = userDAO.findById(agent.getUserId());
                Object[] row = {
                    agent.getId(),
                    user != null ? user.getFullName() : "Unknown",
                    user != null ? user.getUsername() : "Unknown",
                    agent.getDepartment(),
                    agent.getStatus().toString(),
                    agent.getPhoneNumber(),
                    agent.getEmail(),
                    agent.getHireDate().format(formatter)
                };
                agentsTableModel.addRow(row);
            }
            
        } catch (Exception e) {
            LOGGER.severe("Error refreshing agent data: " + e.getMessage());
        }
    }
    
    /**
     * Refreshes call data
     */
    private void refreshCallData() {
        try {
            List<Call> calls = callDAO.findAll();
            
            // Clear existing data
            callsTableModel.setRowCount(0);
            
            // Add new data
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            
            for (Call call : calls) {
                Agent agent = agentDAO.findById(call.getAgentId());
                User user = agent != null ? userDAO.findById(agent.getUserId()) : null;
                
                Object[] row = {
                    call.getId(),
                    user != null ? user.getFullName() : "Unknown",
                    call.getCustomerPhone(),
                    call.getCallType().toString(),
                    call.getStartTime().format(formatter),
                    call.getDurationMinutes() + " min",
                    call.getCallResult() != null ? call.getCallResult().toString() : "N/A",
                    call.getStatus().toString()
                };
                callsTableModel.addRow(row);
            }
            
        } catch (Exception e) {
            LOGGER.severe("Error refreshing call data: " + e.getMessage());
        }
    }
    
    /**
     * Refreshes statistics
     */
    private void refreshStatistics() {
        try {
            // Agent statistics
            long totalAgents = agentDAO.getTotalCount();
            long activeAgents = agentDAO.getCountByStatus(Agent.Status.AVAILABLE);
            
            totalAgentsLabel.setText("Total Agents: " + totalAgents);
            activeAgentsLabel.setText("Active Agents: " + activeAgents);
            
            // Call statistics
            long totalCalls = callDAO.getTotalCount();
            double avgDurationSeconds = callDAO.getAverageCallDuration();
            double avgDurationMinutes = avgDurationSeconds / 60.0;
            
            LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);
            List<Call> todayCalls = callDAO.findByDateRange(startOfDay, endOfDay);
            
            totalCallsLabel.setText("Total Calls: " + totalCalls);
            avgCallDurationLabel.setText(String.format("Avg Duration: %.1f min", avgDurationMinutes));
            todayCallsLabel.setText("Today's Calls: " + todayCalls.size());
            
            // Customer satisfaction (last 30 days)
            LocalDate startDate = LocalDate.now().minusDays(30);
            LocalDate endDate = LocalDate.now();
            double avgSatisfaction = performanceDAO.getAverageCustomerSatisfaction(startDate, endDate);
            customerSatisfactionLabel.setText(String.format("Customer Satisfaction: %.1f%%", avgSatisfaction));
            
        } catch (Exception e) {
            LOGGER.severe("Error refreshing statistics: " + e.getMessage());
        }
    }
    
    /**
     * Refreshes performance data
     */
    private void refreshPerformanceData() {
        try {
            List<Agent> agents = agentDAO.findAll();
            
            // Clear existing data
            performanceTableModel.setRowCount(0);
            
            // Determine date range based on selected period
            String period = (String) performancePeriodCombo.getSelectedItem();
            LocalDate today = LocalDate.now();
            LocalDate startDate;
            LocalDateTime startDateTime;
            LocalDateTime endDateTime = LocalDateTime.now();
            
            if ("This Week".equals(period)) {
                startDate = today.minusDays(today.getDayOfWeek().getValue() - 1);
            } else if ("This Month".equals(period)) {
                startDate = today.withDayOfMonth(1);
            } else if ("This Quarter".equals(period)) {
                int month = today.getMonthValue();
                int quarterStartMonth = ((month - 1) / 3) * 3 + 1;
                startDate = LocalDate.of(today.getYear(), quarterStartMonth, 1);
            } else { // "Last 30 Days" or default
                startDate = today.minusDays(30);
            }
            startDateTime = startDate.atStartOfDay();
            
            // Add performance data for each agent
            for (Agent agent : agents) {
                User user = userDAO.findById(agent.getUserId());
                
                // Pull statistics for selected period
                CallDAO.AgentCallStatistics stats = callDAO.getAgentCallStatistics(agent.getId(), startDateTime, endDateTime);
                long totalCalls = stats.getTotalCalls();
                double avgDurationMinutes = stats.getAverageDuration() / 60.0;
                
                // Compute success rate safely
                int successfulCalls = stats.getSuccessfulCalls();
                double successRate = totalCalls > 0 ? (successfulCalls * 100.0) / totalCalls : 0.0;
                
                // Customer satisfaction mapped to 5-star scale
                double satisfactionPercent = performanceDAO.getAverageCustomerSatisfactionByAgent(agent.getId(), startDate, today);
                double customerRating = Math.max(0.0, Math.min(5.0, satisfactionPercent / 20.0));
                
                // Composite score combining success rate and rating
                double score = (successRate + (customerRating * 20)) / 2.0;
                
                Object[] row = {
                    user != null ? user.getFullName() : "Unknown",
                    totalCalls,
                    String.format("%.1f min", avgDurationMinutes),
                    String.format("%.1f%%", successRate),
                    String.format("%.1f/5.0", customerRating),
                    String.format("%.1f", score)
                };
                performanceTableModel.addRow(row);
            }
            
        } catch (Exception e) {
            LOGGER.severe("Error refreshing performance data: " + e.getMessage());
        }
    }
    
    /**
     * Adds a new agent
     */
    private void addAgent() {
        try {
            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
            JTextField firstNameField = new JTextField();
            JTextField lastNameField = new JTextField();
            JTextField usernameField = new JTextField();
            JTextField emailField = new JTextField();
            JPasswordField passwordField = new JPasswordField();
            JTextField employeeIdField = new JTextField();
            JTextField departmentField = new JTextField();
            JTextField extensionField = new JTextField();
            JTextField hireDateField = new JTextField(LocalDate.now().toString());

            panel.add(new JLabel("First Name:"));
            panel.add(firstNameField);
            panel.add(new JLabel("Last Name:"));
            panel.add(lastNameField);
            panel.add(new JLabel("Username:"));
            panel.add(usernameField);
            panel.add(new JLabel("Email:"));
            panel.add(emailField);
            panel.add(new JLabel("Password:"));
            panel.add(passwordField);
            panel.add(new JLabel("Employee ID:"));
            panel.add(employeeIdField);
            panel.add(new JLabel("Department:"));
            panel.add(departmentField);
            panel.add(new JLabel("Extension (optional):"));
            panel.add(extensionField);
            panel.add(new JLabel("Hire Date (YYYY-MM-DD):"));
            panel.add(hireDateField);

            int result = JOptionPane.showConfirmDialog(
                this, panel, "Add Agent", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String employeeId = employeeIdField.getText().trim();
            String department = departmentField.getText().trim();
            String extension = extensionField.getText().trim();
            String hireDateText = hireDateField.getText().trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || employeeId.isEmpty() || department.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check duplicates by username/email
            Optional<User> existingByUsername = userDAO.findByUsername(username);
            if (existingByUsername.isPresent()) {
                JOptionPane.showMessageDialog(this, "Username already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Optional<User> existingByEmail = userDAO.findByEmail(email);
            if (existingByEmail.isPresent()) {
                JOptionPane.showMessageDialog(this, "Email already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Create user with hashed password
            AuthenticationService authService = AuthenticationService.getInstance();
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setRole(User.Role.AGENT);

            boolean userCreated = authService.createUser(newUser, password);
            if (!userCreated) {
                JOptionPane.showMessageDialog(this, "Failed to create user.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Retrieve created user to get userId
            Optional<User> createdUserOpt = userDAO.findByUsername(username);
            if (!createdUserOpt.isPresent()) {
                JOptionPane.showMessageDialog(this, "User created but not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            User createdUser = createdUserOpt.get();

            // Create agent
            Agent agent = new Agent();
            agent.setUserId(createdUser.getUserId());
            agent.setEmployeeId(employeeId);
            agent.setDepartment(department);
            try {
                agent.setHireDate(LocalDate.parse(hireDateText));
            } catch (Exception ex) {
                agent.setHireDate(LocalDate.now());
            }
            agent.setStatus(Agent.Status.OFFLINE);
            if (!extension.isEmpty()) agent.setExtension(extension);
            agent.setLastActivity(LocalDateTime.now());

            int agentId = agentDAO.create(agent);

            JOptionPane.showMessageDialog(this, "Agent created successfully (ID: " + agentId + ")", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshAgentData();
        } catch (Exception ex) {
            LOGGER.severe("Error adding agent: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error adding agent: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Edits the selected agent
     */
    private void editAgent() {
        try {
            int selectedRow = agentsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an agent to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Object idObj = agentsTableModel.getValueAt(selectedRow, 0);
            if (idObj == null) {
                JOptionPane.showMessageDialog(this, "Selected row has no ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int agentId = (idObj instanceof Integer) ? (Integer) idObj : Integer.parseInt(idObj.toString());

            Optional<Agent> agentOpt = agentDAO.findById(agentId);
            if (!agentOpt.isPresent()) {
                JOptionPane.showMessageDialog(this, "Agent not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Agent agent = agentOpt.get();

            // Prepare fields for editing
            JTextField departmentField = new JTextField(agent.getDepartment() == null ? "" : agent.getDepartment());
            JComboBox<Agent.Status> statusCombo = new JComboBox<>(Agent.Status.values());
            statusCombo.setSelectedItem(agent.getStatus());
            JTextField extensionField = new JTextField(agent.getExtension() == null ? "" : agent.getExtension());
            JTextField employeeIdField = new JTextField(agent.getEmployeeId() == null ? "" : agent.getEmployeeId());
            JTextField hireDateField = new JTextField(agent.getHireDate() == null ? LocalDate.now().toString() : agent.getHireDate().toString());

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
            panel.add(new JLabel("Department:"));
            panel.add(departmentField);
            panel.add(new JLabel("Status:"));
            panel.add(statusCombo);
            panel.add(new JLabel("Extension (optional):"));
            panel.add(extensionField);
            panel.add(new JLabel("Employee ID:"));
            panel.add(employeeIdField);
            panel.add(new JLabel("Hire Date (YYYY-MM-DD):"));
            panel.add(hireDateField);

            int result = JOptionPane.showConfirmDialog(
                this, panel, "Edit Agent", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String department = departmentField.getText().trim();
            String extension = extensionField.getText().trim();
            String employeeId = employeeIdField.getText().trim();
            String hireDateText = hireDateField.getText().trim();
            Agent.Status newStatus = (Agent.Status) statusCombo.getSelectedItem();

            if (employeeId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Employee ID is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            agent.setDepartment(department);
            agent.setExtension(extension.isEmpty() ? null : extension);
            agent.setEmployeeId(employeeId);
            try {
                agent.setHireDate(LocalDate.parse(hireDateText));
            } catch (Exception ex) {
                // keep current hire date if parsing fails
            }
            agent.setStatus(newStatus);
            agent.setLastActivity(LocalDateTime.now());

            boolean updated = agentDAO.update(agent);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Agent updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAgentData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update agent.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            LOGGER.severe("Error editing agent: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error editing agent: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Deletes the selected agent
     */
    private void deleteAgent() {
        try {
            int selectedRow = agentsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an agent to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Object idObj = agentsTableModel.getValueAt(selectedRow, 0);
            if (idObj == null) {
                JOptionPane.showMessageDialog(this, "Selected row has no ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int agentId = (idObj instanceof Integer) ? (Integer) idObj : Integer.parseInt(idObj.toString());

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete agent ID: " + agentId + "?",
                "Confirm Delete",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (confirm != JOptionPane.OK_OPTION) {
                return;
            }

            boolean deleted = agentDAO.delete(agentId);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Agent deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAgentData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete agent.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            LOGGER.severe("Error deleting agent: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error deleting agent: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Views agent details
     */
    private void viewAgentDetails() {
        int selectedRow = agentsTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        // TODO: Implement AgentDetailsDialog
        JOptionPane.showMessageDialog(this, "View Agent Details functionality will be implemented.");
    }
    
    /**
     * Searches calls
     */
    private void searchCalls() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            refreshCallData();
            return;
        }
        
        // TODO: Implement call search functionality
        JOptionPane.showMessageDialog(this, "Search functionality will be implemented.");
    }
    
    /**
     * Filters calls
     */
    private void filterCalls() {
        String filter = (String) callFilterCombo.getSelectedItem();
        
        // TODO: Implement call filtering
        refreshCallData();
    }
    
    /**
     * Logs out the current user
     */
    private void logout() {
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
    
    // Custom cell renderers
    
    private class AgentStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                String status = value.toString();
                switch (status) {
                    case "AVAILABLE":
                        c.setForeground(SUCCESS_COLOR);
                        break;
                    case "UNAVAILABLE":
                        c.setForeground(WARNING_COLOR);
                        break;
                    case "ON_BREAK":
                        c.setForeground(new Color(142, 68, 173));
                        break;
                    default:
                        c.setForeground(Color.BLACK);
                }
            }
            
            return c;
        }
    }
    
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
    
    private class CallStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                String status = value.toString();
                switch (status) {
                    case "IN_PROGRESS":
                        c.setForeground(WARNING_COLOR);
                        break;
                    case "COMPLETED":
                        c.setForeground(SUCCESS_COLOR);
                        break;
                    default:
                        c.setForeground(Color.BLACK);
                }
            }
            
            return c;
        }
    }
    
    private class PerformanceScoreRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                try {
                    double score = Double.parseDouble(value.toString());
                    if (score >= 80) {
                        c.setForeground(SUCCESS_COLOR);
                    } else if (score >= 60) {
                        c.setForeground(WARNING_COLOR);
                    } else {
                        c.setForeground(ERROR_COLOR);
                    }
                } catch (NumberFormatException e) {
                    c.setForeground(Color.BLACK);
                }
            }
            
            return c;
        }
    }
}