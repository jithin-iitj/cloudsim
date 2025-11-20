package org.cloudbus.cloudsim.examples.healthwearables;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;

import java.io.*;
import java.util.*;

/**
 * Excel report generator using Apache POI
 */
public class ExcelReportGenerator {
    
    /**
     * Generate comprehensive Excel report
     */
    public static void generateReport(String filename, List<SimulationResults> allResults) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            // Create sheets
            createPerformanceSheet(workbook, allResults);
            createCostSheet(workbook, allResults);
            createCloudletTypeSheet(workbook, allResults);
            createSummarySheet(workbook, allResults);
            
            // Write to file
            try (FileOutputStream fos = new FileOutputStream(filename)) {
                workbook.write(fos);
                System.out.println("✓ Excel report generated: " + filename);
            }
        } catch (Exception e) {
            System.err.println("Error generating Excel report: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Create Performance Metrics sheet
     */
    private static void createPerformanceSheet(XSSFWorkbook workbook, List<SimulationResults> allResults) {
        Sheet sheet = workbook.createSheet("Performance Metrics");
        
        // Create header style
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        
        // Headers
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Approach", "Avg Response (ms)", "Min Response (ms)", "Max Response (ms)",
                           "P50 Latency (ms)", "P95 Latency (ms)", "P99 Latency (ms)", 
                           "Throughput (req/s)", "Success Rate (%)"};
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // Data rows
        int rowNum = 1;
        for (SimulationResults results : allResults) {
            Row row = sheet.createRow(rowNum++);
            int col = 0;
            
            createCell(row, col++, results.approachName, dataStyle);
            createCell(row, col++, results.avgResponseTime, dataStyle);
            createCell(row, col++, results.minResponseTime, dataStyle);
            createCell(row, col++, results.maxResponseTime, dataStyle);
            createCell(row, col++, results.p50Latency, dataStyle);
            createCell(row, col++, results.p95Latency, dataStyle);
            createCell(row, col++, results.p99Latency, dataStyle);
            createCell(row, col++, results.throughput, dataStyle);
            createCell(row, col++, results.successRate, dataStyle);
        }
        
        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /**
     * Create Cost Analysis sheet
     */
    private static void createCostSheet(XSSFWorkbook workbook, List<SimulationResults> allResults) {
        Sheet sheet = workbook.createSheet("Cost Analysis");
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        CellStyle currencyStyle = createCurrencyStyle(workbook);
        
        // Headers
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Approach", "Total Cost ($)", "CPU Cost ($)", "Memory Cost ($)",
                           "Storage Cost ($)", "Bandwidth Cost ($)"};
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // Data rows
        int rowNum = 1;
        for (SimulationResults results : allResults) {
            Row row = sheet.createRow(rowNum++);
            int col = 0;
            
            createCell(row, col++, results.approachName, dataStyle);
            createCell(row, col++, results.totalCost, currencyStyle);
            createCell(row, col++, results.cpuCost, currencyStyle);
            createCell(row, col++, results.memoryCost, currencyStyle);
            createCell(row, col++, results.storageCost, currencyStyle);
            createCell(row, col++, results.bandwidthCost, currencyStyle);
        }
        
        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /**
     * Create Cloudlet Type Breakdown sheet
     */
    private static void createCloudletTypeSheet(XSSFWorkbook workbook, List<SimulationResults> allResults) {
        Sheet sheet = workbook.createSheet("Cloudlet Type Breakdown");
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        
        int rowNum = 0;
        
        for (SimulationResults results : allResults) {
            // Approach title
            Row titleRow = sheet.createRow(rowNum++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(results.approachName);
            titleCell.setCellStyle(headerStyle);
            
            // Sub-headers
            Row headerRow = sheet.createRow(rowNum++);
            String[] headers = {"Type", "Count", "Avg Response (ms)", "Success Rate (%)"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Type data
            for (Map.Entry<String, SimulationResults.CloudletTypeMetrics> entry : 
                 results.cloudletTypeMetrics.entrySet()) {
                Row row = sheet.createRow(rowNum++);
                SimulationResults.CloudletTypeMetrics metrics = entry.getValue();
                
                createCell(row, 0, entry.getKey(), dataStyle);
                createCell(row, 1, metrics.count, dataStyle);
                createCell(row, 2, metrics.avgResponseTime, dataStyle);
                createCell(row, 3, metrics.successRate, dataStyle);
            }
            
            rowNum++; // Empty row between approaches
        }
        
        // Auto-size columns
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /**
     * Create Summary sheet
     */
    private static void createSummarySheet(XSSFWorkbook workbook, List<SimulationResults> allResults) {
        Sheet sheet = workbook.createSheet("Summary");
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        
        int rowNum = 0;
        
        // Title
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Health Wearables Cloud Architecture Comparison");
        titleCell.setCellStyle(headerStyle);
        rowNum++;
        
        // Configuration
        Row configHeader = sheet.createRow(rowNum++);
        configHeader.createCell(0).setCellValue("Configuration");
        configHeader.getCell(0).setCellStyle(headerStyle);
        
        Row citizensRow = sheet.createRow(rowNum++);
        createCell(citizensRow, 0, "Citizens", dataStyle);
        createCell(citizensRow, 1, SimulationConfig.SIMULATION_CITIZENS, dataStyle);
        
        Row cloudletsRow = sheet.createRow(rowNum++);
        createCell(cloudletsRow, 0, "Total Cloudlets", dataStyle);
        createCell(cloudletsRow, 1, allResults.get(0).totalCloudlets, dataStyle);
        
        rowNum++;
        
        // Winner analysis
        Row winnerHeader = sheet.createRow(rowNum++);
        winnerHeader.createCell(0).setCellValue("Best Performance");
        winnerHeader.getCell(0).setCellStyle(headerStyle);
        
        SimulationResults bestLatency = allResults.stream()
            .min(Comparator.comparing(r -> r.avgResponseTime))
            .orElse(allResults.get(0));
        
        SimulationResults lowestCost = allResults.stream()
            .min(Comparator.comparing(r -> r.totalCost))
            .orElse(allResults.get(0));
        
        Row latencyRow = sheet.createRow(rowNum++);
        createCell(latencyRow, 0, "Lowest Latency", dataStyle);
        createCell(latencyRow, 1, bestLatency.approachName + " (" + 
                  String.format("%.2f ms", bestLatency.avgResponseTime) + ")", dataStyle);
        
        Row costRow = sheet.createRow(rowNum++);
        createCell(costRow, 0, "Lowest Cost", dataStyle);
        createCell(costRow, 1, lowestCost.approachName + " ($" + 
                  String.format("%.2f", lowestCost.totalCost) + ")", dataStyle);
        
        // Auto-size columns
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }
    
    /**
     * Create header cell style
     */
    private static CellStyle createHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
    
    /**
     * Create data cell style
     */
    private static CellStyle createDataStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
    
    /**
     * Create currency cell style
     */
    private static CellStyle createCurrencyStyle(XSSFWorkbook workbook) {
        CellStyle style = createDataStyle(workbook);
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("$#,##0.00"));
        return style;
    }
    
    /**
     * Helper to create cell with string value
     */
    private static void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
    
    /**
     * Helper to create cell with numeric value
     */
    private static void createCell(Row row, int col, double value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
    
    /**
     * Helper to create cell with integer value
     */
    private static void createCell(Row row, int col, int value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
