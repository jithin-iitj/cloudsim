package org.cloudbus.cloudsim.examples.healthwearables;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.examples.healthwearables.infrastructure.*;

import java.util.*;

/**
 * Health Wearables Cloud Architecture Simulation
 * 
 * Compares 3 cloud architectures for health monitoring:
 * - Approach 1: Centralized Cloud
 * - Approach 2: Geo-Distributed Regional
 * - Approach 3: Edge-Cloud Hybrid
 */
public class HealthWearablesSimulation {
    
    private static final String USAGE = 
        "Usage: java HealthWearablesSimulation [approach1|approach2|approach3|full|stress]\n" +
        "  approach1 - Run Centralized Cloud only\n" +
        "  approach2 - Run Regional Distributed only\n" +
        "  approach3 - Run Edge-Cloud Hybrid only\n" +
        "  full      - Run all 3 approaches (default)\n" +
        "  stress    - Stress test with increasing load";
    
    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0].toLowerCase() : "full";
        
        System.out.println("========================================");
        System.out.println("Health Wearables Cloud Simulation");
        System.out.println("========================================");
        System.out.println("Target: 138 Million Users (India 60+ Population)");
        System.out.println(SimulationConfig.getScaleInfo());
        System.out.println("Mode: " + mode);
        System.out.println("Simulation Cloudlets: " + SimulationConfig.getTotalCloudlets());
        System.out.println("Projected Scale: " + String.format("%,d", SimulationConfig.getProjectedTotalCloudlets()) + " cloudlets/day");
        System.out.println("========================================\n");
        
        try {
            switch (mode) {
                case "approach1":
                    runSingleApproach(1);
                    break;
                case "approach2":
                    runSingleApproach(2);
                    break;
                case "approach3":
                    runSingleApproach(3);
                    break;
                case "stress":
                    runStressTest();
                    break;
                case "full":
                default:
                    runFullSimulation();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Simulation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Run full simulation with all 3 approaches
     */
    private static void runFullSimulation() throws Exception {
        List<SimulationResults> allResults = new ArrayList<>();
        
        allResults.add(runApproach(1, "Approach 1: Centralized Cloud", 
                                   SimulationConfig.CENTRALIZED_LATENCY_MS));
        allResults.add(runApproach(2, "Approach 2: Geo-Distributed Regional", 
                                   SimulationConfig.REGIONAL_LATENCY_MS));
        allResults.add(runApproach(3, "Approach 3: Edge-Cloud Hybrid", 
                                   SimulationConfig.EDGE_LATENCY_MS));
        
        // Generate Excel report
        ExcelReportGenerator.generateReport("simulation.xlsx", allResults);
        
        // Print comparison
        printComparison(allResults);
    }
    
    /**
     * Run single approach
     */
    private static void runSingleApproach(int approachNum) throws Exception {
        SimulationResults results;
        
        switch (approachNum) {
            case 1:
                results = runApproach(1, "Approach 1: Centralized Cloud", 
                                     SimulationConfig.CENTRALIZED_LATENCY_MS);
                break;
            case 2:
                results = runApproach(2, "Approach 2: Geo-Distributed Regional", 
                                     SimulationConfig.REGIONAL_LATENCY_MS);
                break;
            case 3:
                results = runApproach(3, "Approach 3: Edge-Cloud Hybrid", 
                                     SimulationConfig.EDGE_LATENCY_MS);
                break;
            default:
                throw new IllegalArgumentException("Invalid approach number: " + approachNum);
        }
        
        ResultsAnalyzer.printDetailedAnalysis(results);
        ExcelReportGenerator.generateReport("simulation_approach" + approachNum + ".xlsx", 
                                           Arrays.asList(results));
    }
    
    /**
     * Run stress test with increasing load
     */
    private static void runStressTest() throws Exception {
        System.out.println("Running stress test on Approach 1 (Centralized)...\n");
        
        int[] citizenCounts = {500, 1000, 2500, 5000, 7500, 10000};
        List<SimulationResults> stressResults = new ArrayList<>();
        
        for (int citizens : citizenCounts) {
            System.out.println("Testing with " + citizens + " citizens...");
            SimulationConfig.setWorkload(citizens, 5, 0.01, 100, 100);
            
            try {
                SimulationResults results = runApproach(1, "Centralized (" + citizens + " citizens)", 
                                                       SimulationConfig.CENTRALIZED_LATENCY_MS);
                stressResults.add(results);
                System.out.printf("  ✓ Completed - Avg Response: %.2f ms\n\n", results.avgResponseTime);
            } catch (Exception e) {
                System.out.println("  ✗ Failed at " + citizens + " citizens: " + e.getMessage());
                break;
            }
        }
        
        ExcelReportGenerator.generateReport("stress_test.xlsx", stressResults);
        System.out.println("Stress test complete!");
    }
    
    /**
     * Core simulation runner for a single approach
     */
    private static SimulationResults runApproach(int approachNum, String approachName, 
                                                 double networkLatency) throws Exception {
        System.out.println("\n========================================");
        System.out.println("Running: " + approachName);
        System.out.println("========================================");
        
        // Step 1: Initialize CloudSim
        System.out.println("1/7 Initializing CloudSim...");
        int numUsers = 1;
        Calendar calendar = Calendar.getInstance();
        boolean traceFlag = false;
        CloudSim.init(numUsers, calendar, traceFlag);
        
        // Step 2: Create Datacenter
        System.out.println("2/7 Creating datacenters...");
        List<Datacenter> datacenters;
        switch (approachNum) {
            case 1:
                datacenters = Arrays.asList(CentralizedInfrastructure.createDatacenter());
                break;
            case 2:
                datacenters = RegionalInfrastructure.createDatacenters();
                break;
            case 3:
                datacenters = EdgeCloudInfrastructure.createDatacenters();
                break;
            default:
                throw new IllegalArgumentException("Invalid approach: " + approachNum);
        }
        
        // Step 3: Create Broker
        System.out.println("3/7 Creating broker...");
        DatacenterBroker broker = new DatacenterBroker("Broker");
        int brokerId = broker.getId();
        
        // Step 4: Create VMs
        System.out.println("4/7 Creating VMs...");
        List<Vm> vmList;
        switch (approachNum) {
            case 1:
                vmList = CentralizedInfrastructure.createVMs(brokerId);
                break;
            case 2:
                vmList = RegionalInfrastructure.createVMs(brokerId);
                break;
            case 3:
                vmList = EdgeCloudInfrastructure.createVMs(brokerId);
                break;
            default:
                throw new IllegalArgumentException("Invalid approach: " + approachNum);
        }
        broker.submitGuestList(vmList);
        
        // Step 5: Create Workload
        System.out.println("5/7 Creating workload...");
        String workloadType = (approachNum == 3) ? "edge" : "standard";
        List<Cloudlet> cloudletList = WorkloadFactory.createWorkload(brokerId, workloadType);
        broker.submitCloudletList(cloudletList);
        
        // Step 6: Run simulation
        System.out.println("6/7 Running simulation...");
        double startTime = CloudSim.clock();
        CloudSim.startSimulation();
        CloudSim.stopSimulation();
        double endTime = CloudSim.clock();
        
        // Step 7: Analyze results
        System.out.println("7/7 Analyzing results...");
        List<Cloudlet> receivedCloudlets = broker.getCloudletReceivedList();
        
        SimulationResults results = ResultsAnalyzer.analyzeResults(
            approachName, receivedCloudlets, startTime, endTime);
        
        results.numDatacenters = datacenters.size();
        results.numVMs = vmList.size();
        results.baseNetworkLatency = networkLatency;
        results.totalCloudlets = cloudletList.size();
        results.successfulCloudlets = receivedCloudlets.size();
        results.failedCloudlets = cloudletList.size() - receivedCloudlets.size();
        
        System.out.printf("✓ Completed - %d/%d cloudlets successful (%.2f%%)\n", 
                         results.successfulCloudlets, results.totalCloudlets, results.successRate);
        
        return results;
    }
    
    /**
     * Print comparison of all approaches
     */
    private static void printComparison(List<SimulationResults> allResults) {
        System.out.println("\n========================================");
        System.out.println("        COMPARISON SUMMARY");
        System.out.println("========================================\n");
        
        System.out.printf("%-30s %-15s %-15s %-15s\n", 
                         "Metric", "Centralized", "Regional", "Edge-Cloud");
        System.out.println("-".repeat(75));
        
        System.out.printf("%-30s %-15.2f %-15.2f %-15.2f\n", 
                         "Avg Response Time (ms)",
                         allResults.get(0).avgResponseTime,
                         allResults.get(1).avgResponseTime,
                         allResults.get(2).avgResponseTime);
        
        System.out.printf("%-30s %-15.2f %-15.2f %-15.2f\n", 
                         "P95 Latency (ms)",
                         allResults.get(0).p95Latency,
                         allResults.get(1).p95Latency,
                         allResults.get(2).p95Latency);
        
        System.out.printf("%-30s $%-14.2f $%-14.2f $%-14.2f\n", 
                         "Total Cost",
                         allResults.get(0).totalCost,
                         allResults.get(1).totalCost,
                         allResults.get(2).totalCost);
        
        System.out.printf("%-30s %-15.2f %-15.2f %-15.2f\n", 
                         "Throughput (req/s)",
                         allResults.get(0).throughput,
                         allResults.get(1).throughput,
                         allResults.get(2).throughput);
        
        System.out.println("=".repeat(75));
        
        // Determine winners
        SimulationResults bestLatency = allResults.stream()
            .min(Comparator.comparing(r -> r.avgResponseTime))
            .orElse(allResults.get(0));
        
        SimulationResults lowestCost = allResults.stream()
            .min(Comparator.comparing(r -> r.totalCost))
            .orElse(allResults.get(0));
        
        System.out.println("\nRecommendations:");
        System.out.println("  • Best Performance: " + bestLatency.approachName + 
                          String.format(" (%.2f ms avg)", bestLatency.avgResponseTime));
        System.out.println("  • Lowest Cost: " + lowestCost.approachName + 
                          String.format(" ($%.2f)", lowestCost.totalCost));
        System.out.println();
    }
}
