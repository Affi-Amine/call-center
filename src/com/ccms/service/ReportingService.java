package com.ccms.service;

import com.ccms.model.entities.*;
import com.ccms.model.dao.*;
import com.ccms.model.dao.impl.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Reporting Service for the Call Center Management System
 * Provides comprehensive reporting functionality with PDF export capabilities
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class ReportingService {
    
    private static final Logger LOGGER = Logger.getLogger(ReportingService.class.getName());
    
    // DAOs
    private final UserDAO userDAO;
    private final AgentDAO agentDAO;
    private final CallDAO callDAO;
    private final PerformanceMetricDAO performanceDAO;
    
    // PDF styling constants
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.DARK_GRAY);
    private static final Font NORMAL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
    private static final Font SMALL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
    
    private static final BaseColor HEADER_COLOR = new BaseColor(41, 128, 185);
    private static final BaseColor ALT_ROW_COLOR = new BaseColor(236, 240, 241);
    
    /**
     * Creates a new ReportingService
     */
    public ReportingService() {
        this.userDAO = new UserDAOImpl();
        this.agentDAO = new AgentDAOImpl();
        this.callDAO = new CallDAOImpl();
        this.performanceDAO = new PerformanceMetricDAOImpl();
    }
    
    /**
     * Generates a comprehensive call center report
     */
    public void generateCallCenterReport(String filePath, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException, IOException {
        
        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));
        
        // Add header and footer
        HeaderFooterPageEvent event = new HeaderFooterPageEvent();
        writer.setPageEvent(event);
        
        document.open();
        
        try {
            // Title page
            addTitlePage(document, startDate, endDate);
            document.newPage();
            
            // Executive summary
            addExecutiveSummary(document, startDate, endDate);
            document.newPage();
            
            // Agent performance report
            addAgentPerformanceReport(document, startDate, endDate);
            document.newPage();
            
            // Call statistics report
            addCallStatisticsReport(document, startDate, endDate);
            document.newPage();
            
            // Department analysis
            addDepartmentAnalysis(document, startDate, endDate);
            
        } finally {
            document.close();
        }
        
        LOGGER.info("Call center report generated: " + filePath);
    }
    
    /**
     * Generates an agent performance report
     */
    public void generateAgentPerformanceReport(String filePath, Long agentId, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException, IOException {
        
        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));
        
        HeaderFooterPageEvent event = new HeaderFooterPageEvent();
        writer.setPageEvent(event);
        
        document.open();
        
        try {
            Agent agent = agentDAO.findById(agentId);
            User user = userDAO.findById(agent.getUserId());
            
            // Title
            Paragraph title = new Paragraph("Agent Performance Report", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);
            
            // Agent info
            addAgentInfo(document, agent, user);
            
            // Performance metrics
            addAgentPerformanceMetrics(document, agentId, startDate, endDate);
            
            // Call history
            addAgentCallHistory(document, agentId, startDate, endDate);
            
        } finally {
            document.close();
        }
        
        LOGGER.info("Agent performance report generated: " + filePath);
    }
    
    /**
     * Generates a daily operations report
     */
    public void generateDailyOperationsReport(String filePath, LocalDateTime date) 
            throws DocumentException, IOException {
        
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));
        
        HeaderFooterPageEvent event = new HeaderFooterPageEvent();
        writer.setPageEvent(event);
        
        document.open();
        
        try {
            // Title
            Paragraph title = new Paragraph("Daily Operations Report", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);
            
            Paragraph dateInfo = new Paragraph("Date: " + date.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")), HEADER_FONT);
            dateInfo.setAlignment(Element.ALIGN_CENTER);
            dateInfo.setSpacingAfter(20);
            document.add(dateInfo);
            
            // Daily statistics
            addDailyStatistics(document, startOfDay, endOfDay);
            
            // Agent status summary
            addAgentStatusSummary(document);
            
            // Hourly call distribution
            addHourlyCallDistribution(document, startOfDay, endOfDay);
            
        } finally {
            document.close();
        }
        
        LOGGER.info("Daily operations report generated: " + filePath);
    }
    
    /**
     * Adds the title page to the document
     */
    private void addTitlePage(Document document, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException {
        
        // Company logo placeholder
        Paragraph logo = new Paragraph("CALL CENTER MANAGEMENT SYSTEM", TITLE_FONT);
        logo.setAlignment(Element.ALIGN_CENTER);
        logo.setSpacingAfter(30);
        document.add(logo);
        
        // Report title
        Paragraph title = new Paragraph("Comprehensive Call Center Report", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);
        
        // Date range
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        Paragraph dateRange = new Paragraph(
            "Report Period: " + startDate.format(formatter) + " - " + endDate.format(formatter), 
            HEADER_FONT
        );
        dateRange.setAlignment(Element.ALIGN_CENTER);
        dateRange.setSpacingAfter(30);
        document.add(dateRange);
        
        // Generation info
        Paragraph generatedInfo = new Paragraph(
            "Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm")),
            NORMAL_FONT
        );
        generatedInfo.setAlignment(Element.ALIGN_CENTER);
        generatedInfo.setSpacingAfter(50);
        document.add(generatedInfo);
        
        // Table of contents
        addTableOfContents(document);
    }
    
    /**
     * Adds table of contents
     */
    private void addTableOfContents(Document document) throws DocumentException {
        Paragraph tocTitle = new Paragraph("Table of Contents", HEADER_FONT);
        tocTitle.setSpacingAfter(15);
        document.add(tocTitle);
        
        String[] sections = {
            "Executive Summary",
            "Agent Performance Report",
            "Call Statistics Report",
            "Department Analysis"
        };
        
        for (String section : sections) {
            Paragraph tocItem = new Paragraph("• " + section, NORMAL_FONT);
            tocItem.setIndentationLeft(20);
            tocItem.setSpacingAfter(5);
            document.add(tocItem);
        }
    }
    
    /**
     * Adds executive summary section
     */
    private void addExecutiveSummary(Document document, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException {
        
        Paragraph title = new Paragraph("Executive Summary", TITLE_FONT);
        title.setSpacingAfter(20);
        document.add(title);
        
        try {
            // Key metrics
            List<Call> calls = callDAO.findByDateRange(startDate, endDate);
            List<Agent> agents = agentDAO.findAll();
            
            long totalCalls = calls.size();
            long successfulCalls = calls.stream()
                .filter(call -> call.getCallResult() == Call.CallResult.SUCCESSFUL)
                .count();
            double successRate = totalCalls > 0 ? (double) successfulCalls / totalCalls * 100 : 0;
            
            double avgDuration = calls.stream()
                .mapToDouble(Call::getDurationMinutes)
                .average()
                .orElse(0.0);
            
            // Summary table
            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(100);
            summaryTable.setSpacingAfter(20);
            
            addTableHeader(summaryTable, "Metric", "Value");
            addTableRow(summaryTable, "Total Calls", String.valueOf(totalCalls));
            addTableRow(summaryTable, "Successful Calls", String.valueOf(successfulCalls));
            addTableRow(summaryTable, "Success Rate", String.format("%.1f%%", successRate));
            addTableRow(summaryTable, "Average Call Duration", String.format("%.1f minutes", avgDuration));
            addTableRow(summaryTable, "Total Agents", String.valueOf(agents.size()));
            addTableRow(summaryTable, "Active Agents", String.valueOf(
                agents.stream().filter(a -> a.getStatus() == Agent.Status.AVAILABLE).count()
            ));
            
            document.add(summaryTable);
            
            // Key insights
            Paragraph insightsTitle = new Paragraph("Key Insights", HEADER_FONT);
            insightsTitle.setSpacingAfter(10);
            document.add(insightsTitle);
            
            List insights = new List(List.UNORDERED);
            insights.add(new ListItem("Call volume: " + (totalCalls > 1000 ? "High" : totalCalls > 500 ? "Medium" : "Low"), NORMAL_FONT));
            insights.add(new ListItem("Success rate: " + (successRate > 80 ? "Excellent" : successRate > 60 ? "Good" : "Needs Improvement"), NORMAL_FONT));
            insights.add(new ListItem("Average call duration: " + (avgDuration < 5 ? "Efficient" : avgDuration < 10 ? "Acceptable" : "Long"), NORMAL_FONT));
            
            document.add(insights);
            
        } catch (Exception e) {
            LOGGER.severe("Error generating executive summary: " + e.getMessage());
            document.add(new Paragraph("Error generating executive summary: " + e.getMessage(), NORMAL_FONT));
        }
    }
    
    /**
     * Adds agent performance report section
     */
    private void addAgentPerformanceReport(Document document, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException {
        
        Paragraph title = new Paragraph("Agent Performance Report", TITLE_FONT);
        title.setSpacingAfter(20);
        document.add(title);
        
        try {
            List<Agent> agents = agentDAO.findAll();
            
            // Performance table
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 2, 2, 2, 2, 2});
            table.setSpacingAfter(20);
            
            addTableHeader(table, "Agent Name", "Total Calls", "Avg Duration", "Success Rate", "Rating", "Score");
            
            for (Agent agent : agents) {
                User user = userDAO.findById(agent.getUserId());
                
                List<Call> agentCalls = callDAO.findByAgentIdAndDateRange(agent.getId(), startDate, endDate);
                
                long totalCalls = agentCalls.size();
                double avgDuration = agentCalls.stream()
                    .mapToDouble(Call::getDurationMinutes)
                    .average()
                    .orElse(0.0);
                
                long successfulCalls = agentCalls.stream()
                    .filter(call -> call.getCallResult() == Call.CallResult.SUCCESSFUL)
                    .count();
                double successRate = totalCalls > 0 ? (double) successfulCalls / totalCalls * 100 : 0;
                
                // Placeholder values for rating and score
                double rating = 4.2;
                double score = (successRate + (rating * 20)) / 2;
                
                addTableRow(table, 
                    user != null ? user.getFullName() : "Unknown",
                    String.valueOf(totalCalls),
                    String.format("%.1f min", avgDuration),
                    String.format("%.1f%%", successRate),
                    String.format("%.1f/5.0", rating),
                    String.format("%.1f", score)
                );
            }
            
            document.add(table);
            
        } catch (Exception e) {
            LOGGER.severe("Error generating agent performance report: " + e.getMessage());
            document.add(new Paragraph("Error generating agent performance report: " + e.getMessage(), NORMAL_FONT));
        }
    }
    
    /**
     * Adds call statistics report section
     */
    private void addCallStatisticsReport(Document document, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException {
        
        Paragraph title = new Paragraph("Call Statistics Report", TITLE_FONT);
        title.setSpacingAfter(20);
        document.add(title);
        
        try {
            List<Call> calls = callDAO.findByDateRange(startDate, endDate);
            
            // Call type distribution
            Paragraph typeTitle = new Paragraph("Call Type Distribution", HEADER_FONT);
            typeTitle.setSpacingAfter(10);
            document.add(typeTitle);
            
            Map<Call.CallType, Long> typeDistribution = calls.stream()
                .collect(Collectors.groupingBy(Call::getCallType, Collectors.counting()));
            
            PdfPTable typeTable = new PdfPTable(2);
            typeTable.setWidthPercentage(60);
            typeTable.setSpacingAfter(20);
            
            addTableHeader(typeTable, "Call Type", "Count");
            for (Map.Entry<Call.CallType, Long> entry : typeDistribution.entrySet()) {
                addTableRow(typeTable, entry.getKey().toString(), String.valueOf(entry.getValue()));
            }
            document.add(typeTable);
            
            // Call result distribution
            Paragraph resultTitle = new Paragraph("Call Result Distribution", HEADER_FONT);
            resultTitle.setSpacingAfter(10);
            document.add(resultTitle);
            
            Map<Call.CallResult, Long> resultDistribution = calls.stream()
                .filter(call -> call.getCallResult() != null)
                .collect(Collectors.groupingBy(Call::getCallResult, Collectors.counting()));
            
            PdfPTable resultTable = new PdfPTable(2);
            resultTable.setWidthPercentage(60);
            resultTable.setSpacingAfter(20);
            
            addTableHeader(resultTable, "Call Result", "Count");
            for (Map.Entry<Call.CallResult, Long> entry : resultDistribution.entrySet()) {
                addTableRow(resultTable, entry.getKey().toString(), String.valueOf(entry.getValue()));
            }
            document.add(resultTable);
            
        } catch (Exception e) {
            LOGGER.severe("Error generating call statistics report: " + e.getMessage());
            document.add(new Paragraph("Error generating call statistics report: " + e.getMessage(), NORMAL_FONT));
        }
    }
    
    /**
     * Adds department analysis section
     */
    private void addDepartmentAnalysis(Document document, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException {
        
        Paragraph title = new Paragraph("Department Analysis", TITLE_FONT);
        title.setSpacingAfter(20);
        document.add(title);
        
        try {
            List<Agent> agents = agentDAO.findAll();
            
            // Group agents by department
            Map<String, List<Agent>> departmentGroups = agents.stream()
                .collect(Collectors.groupingBy(Agent::getDepartment));
            
            PdfPTable deptTable = new PdfPTable(4);
            deptTable.setWidthPercentage(100);
            deptTable.setSpacingAfter(20);
            
            addTableHeader(deptTable, "Department", "Agent Count", "Total Calls", "Avg Performance");
            
            for (Map.Entry<String, List<Agent>> entry : departmentGroups.entrySet()) {
                String department = entry.getKey();
                List<Agent> deptAgents = entry.getValue();
                
                long totalCalls = 0;
                double totalPerformance = 0;
                
                for (Agent agent : deptAgents) {
                    List<Call> agentCalls = callDAO.findByAgentIdAndDateRange(agent.getId(), startDate, endDate);
                    totalCalls += agentCalls.size();
                    
                    // Calculate performance score (simplified)
                    long successfulCalls = agentCalls.stream()
                        .filter(call -> call.getCallResult() == Call.CallResult.SUCCESSFUL)
                        .count();
                    double successRate = agentCalls.size() > 0 ? (double) successfulCalls / agentCalls.size() * 100 : 0;
                    totalPerformance += successRate;
                }
                
                double avgPerformance = deptAgents.size() > 0 ? totalPerformance / deptAgents.size() : 0;
                
                addTableRow(deptTable,
                    department,
                    String.valueOf(deptAgents.size()),
                    String.valueOf(totalCalls),
                    String.format("%.1f%%", avgPerformance)
                );
            }
            
            document.add(deptTable);
            
        } catch (Exception e) {
            LOGGER.severe("Error generating department analysis: " + e.getMessage());
            document.add(new Paragraph("Error generating department analysis: " + e.getMessage(), NORMAL_FONT));
        }
    }
    
    /**
     * Adds agent information section
     */
    private void addAgentInfo(Document document, Agent agent, User user) throws DocumentException {
        Paragraph infoTitle = new Paragraph("Agent Information", HEADER_FONT);
        infoTitle.setSpacingAfter(10);
        document.add(infoTitle);
        
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(70);
        infoTable.setSpacingAfter(20);
        
        addTableRow(infoTable, "Name", user.getFullName());
        addTableRow(infoTable, "Username", user.getUsername());
        addTableRow(infoTable, "Department", agent.getDepartment());
        addTableRow(infoTable, "Status", agent.getStatus().toString());
        addTableRow(infoTable, "Phone", agent.getPhoneNumber());
        addTableRow(infoTable, "Email", agent.getEmail());
        addTableRow(infoTable, "Hire Date", agent.getHireDate().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        
        document.add(infoTable);
    }
    
    /**
     * Adds agent performance metrics
     */
    private void addAgentPerformanceMetrics(Document document, Long agentId, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException {
        
        Paragraph metricsTitle = new Paragraph("Performance Metrics", HEADER_FONT);
        metricsTitle.setSpacingAfter(10);
        document.add(metricsTitle);
        
        try {
            List<Call> calls = callDAO.findByAgentIdAndDateRange(agentId, startDate, endDate);
            
            long totalCalls = calls.size();
            long successfulCalls = calls.stream()
                .filter(call -> call.getCallResult() == Call.CallResult.SUCCESSFUL)
                .count();
            double successRate = totalCalls > 0 ? (double) successfulCalls / totalCalls * 100 : 0;
            double avgDuration = calls.stream().mapToDouble(Call::getDurationMinutes).average().orElse(0.0);
            
            PdfPTable metricsTable = new PdfPTable(2);
            metricsTable.setWidthPercentage(70);
            metricsTable.setSpacingAfter(20);
            
            addTableRow(metricsTable, "Total Calls", String.valueOf(totalCalls));
            addTableRow(metricsTable, "Successful Calls", String.valueOf(successfulCalls));
            addTableRow(metricsTable, "Success Rate", String.format("%.1f%%", successRate));
            addTableRow(metricsTable, "Average Duration", String.format("%.1f minutes", avgDuration));
            
            document.add(metricsTable);
            
        } catch (Exception e) {
            LOGGER.severe("Error adding agent performance metrics: " + e.getMessage());
        }
    }
    
    /**
     * Adds agent call history
     */
    private void addAgentCallHistory(Document document, Long agentId, LocalDateTime startDate, LocalDateTime endDate) 
            throws DocumentException {
        
        Paragraph historyTitle = new Paragraph("Call History", HEADER_FONT);
        historyTitle.setSpacingAfter(10);
        document.add(historyTitle);
        
        try {
            List<Call> calls = callDAO.findByAgentIdAndDateRange(agentId, startDate, endDate);
            
            PdfPTable historyTable = new PdfPTable(5);
            historyTable.setWidthPercentage(100);
            historyTable.setWidths(new float[]{2, 2, 2, 1, 2});
            
            addTableHeader(historyTable, "Date/Time", "Customer Phone", "Type", "Duration", "Result");
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd HH:mm");
            
            for (Call call : calls) {
                addTableRow(historyTable,
                    call.getStartTime().format(formatter),
                    call.getCustomerPhone(),
                    call.getCallType().toString(),
                    call.getDurationMinutes() + " min",
                    call.getCallResult() != null ? call.getCallResult().toString() : "N/A"
                );
            }
            
            document.add(historyTable);
            
        } catch (Exception e) {
            LOGGER.severe("Error adding agent call history: " + e.getMessage());
        }
    }
    
    /**
     * Adds daily statistics
     */
    private void addDailyStatistics(Document document, LocalDateTime startOfDay, LocalDateTime endOfDay) 
            throws DocumentException {
        
        Paragraph statsTitle = new Paragraph("Daily Statistics", HEADER_FONT);
        statsTitle.setSpacingAfter(10);
        document.add(statsTitle);
        
        try {
            List<Call> todayCalls = callDAO.findByDateRange(startOfDay, endOfDay);
            
            PdfPTable statsTable = new PdfPTable(2);
            statsTable.setWidthPercentage(60);
            statsTable.setSpacingAfter(20);
            
            addTableHeader(statsTable, "Metric", "Value");
            addTableRow(statsTable, "Total Calls", String.valueOf(todayCalls.size()));
            addTableRow(statsTable, "Completed Calls", String.valueOf(
                todayCalls.stream().filter(call -> call.getStatus() == Call.CallStatus.COMPLETED).count()
            ));
            addTableRow(statsTable, "Active Calls", String.valueOf(
                todayCalls.stream().filter(call -> call.getStatus() == Call.CallStatus.IN_PROGRESS).count()
            ));
            addTableRow(statsTable, "Average Duration", String.format("%.1f minutes", 
                todayCalls.stream().mapToDouble(Call::getDurationMinutes).average().orElse(0.0)
            ));
            
            document.add(statsTable);
            
        } catch (Exception e) {
            LOGGER.severe("Error adding daily statistics: " + e.getMessage());
        }
    }
    
    /**
     * Adds agent status summary
     */
    private void addAgentStatusSummary(Document document) throws DocumentException {
        Paragraph statusTitle = new Paragraph("Agent Status Summary", HEADER_FONT);
        statusTitle.setSpacingAfter(10);
        document.add(statusTitle);
        
        try {
            List<Agent> agents = agentDAO.findAll();
            
            Map<Agent.Status, Long> statusCounts = agents.stream()
                .collect(Collectors.groupingBy(Agent::getStatus, Collectors.counting()));
            
            PdfPTable statusTable = new PdfPTable(2);
            statusTable.setWidthPercentage(60);
            statusTable.setSpacingAfter(20);
            
            addTableHeader(statusTable, "Status", "Count");
            for (Map.Entry<Agent.Status, Long> entry : statusCounts.entrySet()) {
                addTableRow(statusTable, entry.getKey().toString(), String.valueOf(entry.getValue()));
            }
            
            document.add(statusTable);
            
        } catch (Exception e) {
            LOGGER.severe("Error adding agent status summary: " + e.getMessage());
        }
    }
    
    /**
     * Adds hourly call distribution
     */
    private void addHourlyCallDistribution(Document document, LocalDateTime startOfDay, LocalDateTime endOfDay) 
            throws DocumentException {
        
        Paragraph hourlyTitle = new Paragraph("Hourly Call Distribution", HEADER_FONT);
        hourlyTitle.setSpacingAfter(10);
        document.add(hourlyTitle);
        
        try {
            List<CallDAO.HourlyCallCount> hourlyCounts = callDAO.getHourlyCallDistribution(startOfDay, endOfDay);
            
            PdfPTable hourlyTable = new PdfPTable(2);
            hourlyTable.setWidthPercentage(60);
            
            addTableHeader(hourlyTable, "Hour", "Call Count");
            for (CallDAO.HourlyCallCount count : hourlyCounts) {
                addTableRow(hourlyTable, 
                    String.format("%02d:00", count.getHour()), 
                    String.valueOf(count.getCallCount())
                );
            }
            
            document.add(hourlyTable);
            
        } catch (Exception e) {
            LOGGER.severe("Error adding hourly call distribution: " + e.getMessage());
        }
    }
    
    /**
     * Adds a table header
     */
    private void addTableHeader(PdfPTable table, String... headers) {
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, HEADER_FONT));
            cell.setBackgroundColor(HEADER_COLOR);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(8);
            table.addCell(cell);
        }
    }
    
    /**
     * Adds a table row
     */
    private void addTableRow(PdfPTable table, String... values) {
        for (String value : values) {
            PdfPCell cell = new PdfPCell(new Phrase(value, NORMAL_FONT));
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }
    
    /**
     * Header and footer page event handler
     */
    private static class HeaderFooterPageEvent extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            
            // Header
            Phrase header = new Phrase("Call Center Management System - Report", SMALL_FONT);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, header, 
                (document.right() - document.left()) / 2 + document.leftMargin(), 
                document.top() + 10, 0);
            
            // Footer
            Phrase footer = new Phrase("Page " + writer.getPageNumber(), SMALL_FONT);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, footer, 
                (document.right() - document.left()) / 2 + document.leftMargin(), 
                document.bottom() - 10, 0);
        }
    }
}