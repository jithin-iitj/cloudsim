package org.cloudbus.cloudsim.examples.healthwearables;

import org.cloudbus.cloudsim.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Analyzer for simulation results
 */
public class ResultsAnalyzer {
    
    /**
     * Analyze cloudlets and calculate comprehensive metrics
     */
    public static SimulationResults analyzeResults(String approachName, 
                                                   List<Cloudlet> cloudlets, 
                                                   double startTime, 
                                                   double endTime) {
        SimulationResults results = new SimulationResults();
        results.approachName = approachName;
        
        // 1. Categorize cloudlets by type
        Map<String, List<Cloudlet>> cloudletsByType = categorizeCloudlets(cloudlets);
        
        // 2. Calculate performance metrics
        calculatePerformanceMetrics(results, cloudlets, startTime, endTime);
        
        // 3. Calculate per-type metrics
        calculateTypeMetrics(results, cloudletsByType);
        
        // 4. Calculate cost breakdown
        calculateCostMetrics(results, cloudlets);
        
        // 5. Calculate reliability metrics
        calculateReliabilityMetrics(results, cloudlets);
        
        return results;
    }
    
    /**
     * Categorize cloudlets by type based on length
     */
    private static Map<String, List<Cloudlet>> categorizeCloudlets(List<Cloudlet> cloudlets) {
        Map<String, List<Cloudlet>> map = new HashMap<>();
        
        for (Cloudlet cloudlet : cloudlets) {
            String type;
            long length = cloudlet.getCloudletLength();
            
            if (length <= 500) {
                type = "Normal Data";
            } else if (length <= 800) {
                type = "Doctor Query";
            } else if (length <= 1500) {
                type = "Doctor Update";
            } else {
                type = "Emergency";
            }
            
            map.computeIfAbsent(type, k -> new ArrayList<>()).add(cloudlet);
        }
        
        return map;
    }
    
    /**
     * Calculate overall performance metrics
     */
    private static void calculatePerformanceMetrics(SimulationResults results, 
                                                    List<Cloudlet> cloudlets,
                                                    double startTime, 
                                                    double endTime) {
        if (cloudlets.isEmpty()) return;
        
        // Response times
        List<Double> responseTimes = cloudlets.stream()
            .map(c -> c.getFinishTime() - c.getExecStartTime())
            .sorted()
            .collect(Collectors.toList());
        
        // Average response time
        results.avgResponseTime = responseTimes.stream()
            .mapToDouble(Double::doubleValue)
            .average()
            .orElse(0.0);
        
        // Min/Max
        results.minResponseTime = responseTimes.get(0);
        results.maxResponseTime = responseTimes.get(responseTimes.size() - 1);
        
        // Percentiles
        results.p50Latency = getPercentile(responseTimes, 50);
        results.p95Latency = getPercentile(responseTimes, 95);
        results.p99Latency = getPercentile(responseTimes, 99);
        
        // Throughput (cloudlets per second)
        double duration = endTime - startTime;
        // Convert to seconds if duration is very small (simulation time units)
        results.throughput = duration > 0 ? (cloudlets.size() * 1000.0) / duration : 0;
        
        // Success rate
        long successCount = cloudlets.stream()
            .filter(c -> c.getStatus() == Cloudlet.CloudletStatus.SUCCESS)
            .count();
        results.successRate = (successCount * 100.0) / cloudlets.size();
    }
    
    /**
     * Calculate metrics per cloudlet type
     */
    private static void calculateTypeMetrics(SimulationResults results, 
                                            Map<String, List<Cloudlet>> cloudletsByType) {
        for (Map.Entry<String, List<Cloudlet>> entry : cloudletsByType.entrySet()) {
            String type = entry.getKey();
            List<Cloudlet> typeCloudlets = entry.getValue();
            
            if (typeCloudlets.isEmpty()) continue;
            
            SimulationResults.CloudletTypeMetrics metrics = new SimulationResults.CloudletTypeMetrics();
            metrics.count = typeCloudlets.size();
            
            // Calculate average response time for this type
            metrics.avgResponseTime = typeCloudlets.stream()
                .mapToDouble(c -> c.getFinishTime() - c.getExecStartTime())
                .average()
                .orElse(0.0);
            
            // Success rate for this type
            long typeSuccess = typeCloudlets.stream()
                .filter(c -> c.getStatus() == Cloudlet.CloudletStatus.SUCCESS)
                .count();
            metrics.successRate = (typeSuccess * 100.0) / typeCloudlets.size();
            
            results.cloudletTypeMetrics.put(type, metrics);
        }
    }
    
    /**
     * Calculate cost breakdown using Azure VM Linux pricing
     * Based on Azure D-series VMs (General Purpose) pricing
     */
    private static void calculateCostMetrics(SimulationResults results, List<Cloudlet> cloudlets) {
        double cpuCost = 0.0;
        double memoryCost = 0.0;
        double storageCost = 0.0;
        double bandwidthCost = 0.0;
        
        // Azure VM Pricing (approximated for D-series Linux VMs)
        // D4s_v3: 4 vCPU, 16 GB RAM = $0.192/hour
        // D8s_v3: 8 vCPU, 32 GB RAM = $0.384/hour
        // Average: ~$0.048/hour per vCPU, ~$0.012/hour per GB RAM
        
        for (Cloudlet cloudlet : cloudlets) {
            double executionTimeHours = cloudlet.getFinishTime() / 3600.0;
            
            // CPU cost: $0.048 per vCPU per hour (Azure D-series)
            int vCPUs = cloudlet.getNumberOfPes();
            cpuCost += executionTimeHours * vCPUs * 0.048;
            
            // Memory cost: $0.012 per GB per hour (included in VM cost)
            memoryCost += executionTimeHours * 8.0 * 0.012; // 8GB per VM average
            
            // Storage cost: $0.05 per GB-month for managed disks = ~$0.000069/GB/hour
            storageCost += executionTimeHours * 0.1 * 0.000069; // 100MB per cloudlet
            
            // Bandwidth cost: $0.087 per GB outbound (first 5GB free)
            long dataTransferBytes = cloudlet.getCloudletOutputSize() + cloudlet.getCloudletFileSize();
            double dataTransferGB = dataTransferBytes / (1024.0 * 1024.0 * 1024.0);
            bandwidthCost += dataTransferGB * 0.087;
        }
        
        results.cpuCost = cpuCost;
        results.memoryCost = memoryCost;
        results.storageCost = storageCost;
        results.bandwidthCost = bandwidthCost;
        results.totalCost = cpuCost + memoryCost + storageCost + bandwidthCost;
    }
    
    /**
     * Calculate reliability metrics
     */
    private static void calculateReliabilityMetrics(SimulationResults results, List<Cloudlet> cloudlets) {
        // Already calculated in calculatePerformanceMetrics
        // Additional reliability metrics can be added here (e.g., failure rate, retry count)
    }
    
    /**
     * Get percentile value from sorted list
     */
    private static double getPercentile(List<Double> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) return 0.0;
        
        int index = (int) Math.ceil((percentile / 100.0) * sortedValues.size()) - 1;
        index = Math.max(0, Math.min(index, sortedValues.size() - 1));
        return sortedValues.get(index);
    }
    
    /**
     * Print detailed analysis to console
     */
    public static void printDetailedAnalysis(SimulationResults results) {
        System.out.println("\n========================================");
        System.out.println("        " + results.approachName);
        System.out.println("========================================");
        
        System.out.println("\n--- Performance Metrics ---");
        System.out.printf("Average Response Time: %.2f ms\n", results.avgResponseTime);
        System.out.printf("Min Response Time: %.2f ms\n", results.minResponseTime);
        System.out.printf("Max Response Time: %.2f ms\n", results.maxResponseTime);
        System.out.printf("P50 Latency: %.2f ms\n", results.p50Latency);
        System.out.printf("P95 Latency: %.2f ms\n", results.p95Latency);
        System.out.printf("P99 Latency: %.2f ms\n", results.p99Latency);
        System.out.printf("Throughput: %.2f cloudlets/sec\n", results.throughput);
        System.out.printf("Success Rate: %.2f%%\n", results.successRate);
        
        System.out.println("\n--- Cloudlet Type Breakdown ---");
        for (Map.Entry<String, SimulationResults.CloudletTypeMetrics> entry : 
             results.cloudletTypeMetrics.entrySet()) {
            SimulationResults.CloudletTypeMetrics metrics = entry.getValue();
            System.out.printf("%s: %d cloudlets, avg %.2f ms, %.2f%% success\n",
                            entry.getKey(), metrics.count, metrics.avgResponseTime, metrics.successRate);
        }
        
        System.out.println("\n--- Cost Analysis ---");
        System.out.printf("CPU Cost: $%.2f\n", results.cpuCost);
        System.out.printf("Memory Cost: $%.2f\n", results.memoryCost);
        System.out.printf("Storage Cost: $%.2f\n", results.storageCost);
        System.out.printf("Bandwidth Cost: $%.2f\n", results.bandwidthCost);
        System.out.printf("Total Cost: $%.2f\n", results.totalCost);
        
        System.out.println("========================================\n");
    }
}
