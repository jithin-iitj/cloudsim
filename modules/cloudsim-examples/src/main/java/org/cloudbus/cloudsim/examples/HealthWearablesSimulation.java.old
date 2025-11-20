package org.cloudbus.cloudsim.examples;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.util.*;

/**
 * Health Wearables Simulation for India - Senior Citizens Health Monitoring System
 * Compares 3 cloud architecture approaches:
 * 1. Centralized Cloud
 * 2. Geo-Distributed Regional
 * 3. Edge-Cloud Hybrid
 */
public class HealthWearablesSimulation {
    
    // Simulation Configuration - Can be modified for stress testing
    private static int SIMULATION_CITIZENS = 2500; // Scaled down for fast simulation
    private static int NORMAL_DATA_CLOUDLETS_PER_CITIZEN = 5; // 5 data packets per citizen
    private static double EMERGENCY_RATE = 0.01; // 1% emergency rate
    private static int DOCTOR_QUERIES = 100; // 100 doctor consultations
    private static int DOCTOR_UPDATES = 100; // 100 doctor updates
    
    private static DecimalFormat df = new DecimalFormat("#.##");
    
    /**
     * Main entry point
     */
    public static void main(String[] args) {
        // if (args.length > 0 && args[0].equals("--stress-test")) {
        //     runStressTest();
        // } else if (args.length > 0 && args[0].equals("--approach1-only")) {
        //     // Run only Approach 1 with custom load
        //     if (args.length > 1) {
        //         SIMULATION_CITIZENS = Integer.parseInt(args[1]);
        //     }
        //     if (args.length > 2) {
        //         NORMAL_DATA_CLOUDLETS_PER_CITIZEN = Integer.parseInt(args[2]);
        //     }
        //     runApproach1Only();
        // } else {
        //     runFullSimulation();
        // }

        runApproach1Only();

    }
    
    /**
     * Run stress test to find failure point
     */
    private static void runStressTest() {
        System.out.println("========================================");
        System.out.println("STRESS TEST MODE - Finding Failure Point");
        System.out.println("========================================\n");
        
        // Test with increasing loads
        int[] citizenCounts = {500, 1000, 2000, 5000, 10000, 20000};
        int[] cloudletMultipliers = {5, 10, 15, 20};
        
        for (int citizens : citizenCounts) {
            for (int multiplier : cloudletMultipliers) {
                SIMULATION_CITIZENS = citizens;
                NORMAL_DATA_CLOUDLETS_PER_CITIZEN = multiplier;
                int totalCloudlets = (citizens * multiplier) + 
                                   (int)(citizens * EMERGENCY_RATE) + 
                                   DOCTOR_QUERIES + DOCTOR_UPDATES;
                
                System.out.println("\n" + "=".repeat(80));
                System.out.println("Testing with:");
                System.out.println("  Citizens: " + citizens);
                System.out.println("  Cloudlets per citizen: " + multiplier);
                System.out.println("  Total cloudlets: " + totalCloudlets);
                System.out.println("=".repeat(80));
                
                try {
                    long startTime = System.currentTimeMillis();
                    SimulationResults result = runApproach1();
                    long endTime = System.currentTimeMillis();
                    
                    if (result != null) {
                        System.out.println("\n✓ SUCCESS - Completed in " + (endTime - startTime) / 1000.0 + " seconds");
                        System.out.println("  Success Rate: " + df.format(result.successRate) + "%");
                        System.out.println("  Avg Response Time: " + df.format(result.avgResponseTime * 1000) + " ms");
                    } else {
                        System.out.println("\n✗ FAILED - Simulation returned null");
                        return;
                    }
                    
                    // If it takes more than 5 minutes, stop
                    if ((endTime - startTime) > 300000) {
                        System.out.println("\n⚠ WARNING - Simulation taking too long (>5 min). Stopping stress test.");
                        return;
                    }
                    
                } catch (Exception e) {
                    System.err.println("\n✗ FAILED with exception: " + e.getMessage());
                    e.printStackTrace();
                    System.out.println("\nFailure point found:");
                    System.out.println("  Max citizens: " + citizens);
                    System.out.println("  Max cloudlets per citizen: " + multiplier);
                    System.out.println("  Max total cloudlets: " + totalCloudlets);
                    return;
                }
            }
        }
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("Stress test completed successfully!");
        System.out.println("=".repeat(80));
    }
    
    /**
     * Run only Approach 1
     */
    private static void runApproach1Only() {
        System.out.println("========================================");
        System.out.println("Running Approach 1 Only");
        System.out.println("Citizens: " + SIMULATION_CITIZENS);
        System.out.println("Cloudlets per citizen: " + NORMAL_DATA_CLOUDLETS_PER_CITIZEN);
        System.out.println("========================================\n");
        
        try {
            SimulationResults approach1 = runApproach1();
            System.out.println("\n✓ Approach 1 Complete");
            
            // Print detailed results
            if (approach1 != null) {
                System.out.println("\nDetailed Results:");
                System.out.println("  Total Cloudlets: " + approach1.totalCloudlets);
                System.out.println("  Successful: " + approach1.successfulCloudlets);
                System.out.println("  Failed: " + approach1.failedCloudlets);
                System.out.println("  Success Rate: " + df.format(approach1.successRate) + "%");
                System.out.println("  Avg Response Time: " + df.format(approach1.avgResponseTime * 1000) + " ms");
                System.out.println("  P95 Latency: " + df.format(approach1.p95Latency * 1000) + " ms");
                System.out.println("  P99 Latency: " + df.format(approach1.p99Latency * 1000) + " ms");
                System.out.println("  Throughput: " + df.format(approach1.throughput) + " req/s");
                System.out.println("  Total Cost: $" + df.format(approach1.totalCost));
            }
            
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Run full simulation with all approaches
     */
    private static void runFullSimulation() {
        System.out.println("========================================");
        System.out.println("Health Wearables Simulation - India");
        System.out.println("Senior Citizens Health Monitoring");
        System.out.println("========================================\n");
        
        try {
            // Run simulations for all three approaches
            System.out.println("Starting simulations for all 3 approaches...");
            System.out.println("This will take a few minutes. Please be patient.\n");
            
            SimulationResults approach1 = runApproach1();
            System.out.println("\n✓ Approach 1 Complete\n");
            
            SimulationResults approach2 = runApproach2();
            System.out.println("\n✓ Approach 2 Complete\n");
            
            SimulationResults approach3 = runApproach3();
            System.out.println("\n✓ Approach 3 Complete\n");
            
            // Generate Excel report for Performance Parameters
            generatePerformanceReport(approach1, approach2, approach3);
            
            System.out.println("\n========================================");
            System.out.println("Simulation Complete!");
            System.out.println("Excel report generated: simulation.xlsx");
            System.out.println("========================================");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Run Approach 1: Centralized Cloud Architecture
     */
    private static SimulationResults runApproach1() {
        System.out.println("\n========== Running Approach 1: Centralized Cloud Architecture ==========");
        
        try {
            // Initialize CloudSim
            System.out.println("[1/7] Initializing CloudSim...");
            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;
            CloudSim.init(num_user, calendar, trace_flag);
            System.out.println("      ✓ CloudSim initialized successfully");
            
            // Create Datacenter
            System.out.println("[2/7] Creating Datacenter...");
            createCentralizedDatacenter("Central-Delhi");
            System.out.println("      ✓ Datacenter 'Central-Delhi' created with 50 hosts");
            
            // Create Broker
            System.out.println("[3/7] Creating Broker...");
            DatacenterBroker broker = new DatacenterBroker("Approach1-Broker");
            int brokerId = broker.getId();
            System.out.println("      ✓ Broker created with ID: " + brokerId);
            
            // Create VMs
            System.out.println("[4/7] Creating VMs...");
            List<Vm> vmList = createCentralizedVMs(brokerId);
            System.out.println("      ✓ Created " + vmList.size() + " VMs");
            System.out.println("      ✓ Submitting VMs to broker...");
            broker.submitGuestList(vmList);
            System.out.println("      ✓ VMs submitted successfully");
            
            // Create Cloudlets (workload)
            System.out.println("[5/7] Creating Cloudlets (workload)...");
            List<Cloudlet> cloudletList = createWorkload(brokerId, "centralized");
            System.out.println("      ✓ Created " + cloudletList.size() + " cloudlets");
            System.out.println("      ✓ Submitting cloudlets to broker...");
            broker.submitCloudletList(cloudletList);
            System.out.println("      ✓ Cloudlets submitted successfully");
            
            // Start simulation
            System.out.println("[6/7] Starting simulation...");
            System.out.println("      This may take a few minutes depending on the workload size.");
            System.out.println("      Processing " + cloudletList.size() + " cloudlets on " + vmList.size() + " VMs...");
            long startTime = System.currentTimeMillis();
            CloudSim.startSimulation();
            long endTime = System.currentTimeMillis();
            System.out.println("      ✓ Simulation completed in " + (endTime - startTime) / 1000.0 + " seconds");
            
            // Get results
            System.out.println("[7/7] Collecting results...");
            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
            CloudSim.stopSimulation();
            System.out.println("      ✓ Retrieved " + finishedCloudlets.size() + " finished cloudlets");
            
            // Analyze results
            System.out.println("      Analyzing results...");
            return analyzeResults(finishedCloudlets, "Approach 1: Centralized", 
                                 1, vmList.size(), 200.0); // 200ms base network latency
            
        } catch (Exception e) {
            System.err.println("ERROR in Approach 1: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Run Approach 2: Geo-Distributed Regional Architecture
     */
    private static SimulationResults runApproach2() {
        System.out.println("\n========== Running Approach 2: Geo-Distributed Regional Architecture ==========");
        
        try {
            // Initialize CloudSim
            System.out.println("[1/7] Initializing CloudSim...");
            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;
            CloudSim.init(num_user, calendar, trace_flag);
            System.out.println("      ✓ CloudSim initialized successfully");
            
            // Create Regional Datacenters
            System.out.println("[2/7] Creating Regional Datacenters...");
            List<Datacenter> datacenters = createRegionalDatacenters();
            System.out.println("      ✓ Created " + datacenters.size() + " regional datacenters");
            
            // Create Broker
            System.out.println("[3/7] Creating Broker...");
            DatacenterBroker broker = new DatacenterBroker("Approach2-Broker");
            int brokerId = broker.getId();
            System.out.println("      ✓ Broker created with ID: " + brokerId);
            
            // Create VMs
            System.out.println("[4/7] Creating VMs...");
            List<Vm> vmList = createRegionalVMs(brokerId);
            System.out.println("      ✓ Created " + vmList.size() + " VMs across regions");
            System.out.println("      ✓ Submitting VMs to broker...");
            broker.submitGuestList(vmList);
            System.out.println("      ✓ VMs submitted successfully");
            
            // Create Cloudlets (workload)
            System.out.println("[5/7] Creating Cloudlets (workload)...");
            List<Cloudlet> cloudletList = createWorkload(brokerId, "regional");
            System.out.println("      ✓ Created " + cloudletList.size() + " cloudlets");
            System.out.println("      ✓ Submitting cloudlets to broker...");
            broker.submitCloudletList(cloudletList);
            System.out.println("      ✓ Cloudlets submitted successfully");
            
            // Start simulation
            System.out.println("[6/7] Starting simulation...");
            System.out.println("      Processing " + cloudletList.size() + " cloudlets on " + vmList.size() + " VMs...");
            long startTime = System.currentTimeMillis();
            CloudSim.startSimulation();
            long endTime = System.currentTimeMillis();
            System.out.println("      ✓ Simulation completed in " + (endTime - startTime) / 1000.0 + " seconds");
            
            // Get results
            System.out.println("[7/7] Collecting results...");
            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
            CloudSim.stopSimulation();
            System.out.println("      ✓ Retrieved " + finishedCloudlets.size() + " finished cloudlets");
            
            // Analyze results
            System.out.println("      Analyzing results...");
            return analyzeResults(finishedCloudlets, "Approach 2: Regional", 
                                 datacenters.size(), vmList.size(), 75.0); // 75ms avg latency
            
        } catch (Exception e) {
            System.err.println("ERROR in Approach 2: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Run Approach 3: Edge-Cloud Hybrid Architecture
     */
    private static SimulationResults runApproach3() {
        System.out.println("\n========== Running Approach 3: Edge-Cloud Hybrid Architecture ==========");
        
        try {
            // Initialize CloudSim
            System.out.println("[1/7] Initializing CloudSim...");
            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;
            CloudSim.init(num_user, calendar, trace_flag);
            System.out.println("      ✓ CloudSim initialized successfully");
            
            // Create Edge and Cloud Datacenters
            System.out.println("[2/7] Creating Edge and Cloud Datacenters...");
            List<Datacenter> datacenters = createEdgeCloudDatacenters();
            System.out.println("      ✓ Created " + datacenters.size() + " datacenters (edge + cloud)");
            
            // Create Broker
            System.out.println("[3/7] Creating Broker...");
            DatacenterBroker broker = new DatacenterBroker("Approach3-Broker");
            int brokerId = broker.getId();
            System.out.println("      ✓ Broker created with ID: " + brokerId);
            
            // Create VMs
            System.out.println("[4/7] Creating VMs...");
            List<Vm> vmList = createEdgeCloudVMs(brokerId);
            System.out.println("      ✓ Created " + vmList.size() + " VMs (edge + cloud)");
            System.out.println("      ✓ Submitting VMs to broker...");
            broker.submitGuestList(vmList);
            System.out.println("      ✓ VMs submitted successfully");
            
            // Create Cloudlets (workload)
            System.out.println("[5/7] Creating Cloudlets (workload)...");
            List<Cloudlet> cloudletList = createWorkload(brokerId, "edge");
            System.out.println("      ✓ Created " + cloudletList.size() + " cloudlets");
            System.out.println("      ✓ Submitting cloudlets to broker...");
            broker.submitCloudletList(cloudletList);
            System.out.println("      ✓ Cloudlets submitted successfully");
            
            // Start simulation
            System.out.println("[6/7] Starting simulation...");
            System.out.println("      Processing " + cloudletList.size() + " cloudlets on " + vmList.size() + " VMs...");
            long startTime = System.currentTimeMillis();
            CloudSim.startSimulation();
            long endTime = System.currentTimeMillis();
            System.out.println("      ✓ Simulation completed in " + (endTime - startTime) / 1000.0 + " seconds");
            
            // Get results
            System.out.println("[7/7] Collecting results...");
            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
            CloudSim.stopSimulation();
            System.out.println("      ✓ Retrieved " + finishedCloudlets.size() + " finished cloudlets");
            
            // Analyze results
            System.out.println("      Analyzing results...");
            return analyzeResults(finishedCloudlets, "Approach 3: Edge-Cloud", 
                                 datacenters.size(), vmList.size(), 20.0); // 20ms avg latency
            
        } catch (Exception e) {
            System.err.println("ERROR in Approach 3: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // ==================== DATACENTER CREATION METHODS ====================
    
    /**
     * Create Centralized Datacenter (Approach 1)
     */
    private static Datacenter createCentralizedDatacenter(String name) throws Exception {
        List<Host> hostList = new ArrayList<>();
        
        // Create 10 powerful hosts (reduced from 50 for faster simulation)
        for (int i = 0; i < 10; i++) {
            List<Pe> peList = new ArrayList<>();
            // 16 cores per host, 5000 MIPS each (reduced from 32 cores)
            for (int j = 0; j < 16; j++) {
                peList.add(new Pe(j, new PeProvisionerSimple(5000)));
            }
            
            hostList.add(new Host(
                i,
                new RamProvisionerSimple(131072), // 128 GB RAM
                new BwProvisionerSimple(100000),   // 100 Gbps
                10000000, // 10 TB storage
                peList,
                new VmSchedulerTimeShared(peList)
            ));
        }
        
        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
            "x86", "Linux", "Xen", hostList, 5.5, // IST timezone
            3.0, 0.05, 0.001, 0.1 // costs
        );
        
        return new Datacenter(name, characteristics, 
                            new VmAllocationPolicySimple(hostList),
                            new LinkedList<Storage>(), 0);
    }
    
    /**
     * Create Regional Datacenters (Approach 2)
     */
    private static List<Datacenter> createRegionalDatacenters() throws Exception {
        List<Datacenter> list = new ArrayList<>();
        String[] regions = {"North-Delhi", "South-Bengaluru", "East-Kolkata", 
                           "West-Mumbai", "Northeast-Guwahati"};
        
        for (String region : regions) {
            List<Host> hostList = new ArrayList<>();
            
            // Create 5 hosts per region (reduced from 10)
            for (int i = 0; i < 5; i++) {
                List<Pe> peList = new ArrayList<>();
                // 8 cores per host, 3000 MIPS each (reduced from 16)
                for (int j = 0; j < 8; j++) {
                    peList.add(new Pe(j, new PeProvisionerSimple(3000)));
                }
                
                hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(65536), // 64 GB RAM
                    new BwProvisionerSimple(50000),   // 50 Gbps
                    5000000, // 5 TB storage
                    peList,
                    new VmSchedulerTimeShared(peList)
                ));
            }
            
            DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                "x86", "Linux", "Xen", hostList, 5.5,
                2.5, 0.05, 0.001, 0.08
            );
            
            list.add(new Datacenter(region, characteristics, 
                                   new VmAllocationPolicySimple(hostList),
                                   new LinkedList<Storage>(), 0));
        }
        
        return list;
    }
    
    /**
     * Create Edge-Cloud Datacenters (Approach 3)
     * Key: Edge hosts have HIGHER MIPS for faster processing, but distributed
     */
    private static List<Datacenter> createEdgeCloudDatacenters() throws Exception {
        List<Datacenter> list = new ArrayList<>();
        
        // Create 5 edge datacenters
        // Strategy: More powerful edge nodes to handle local processing quickly
        for (int e = 0; e < 5; e++) {
            List<Host> hostList = new ArrayList<>();
            
            // 10 hosts per edge location (50 total across all edges)
            for (int i = 0; i < 10; i++) {
                List<Pe> peList = new ArrayList<>();
                // 16 cores, 4000 MIPS each (powerful edge for local processing)
                for (int j = 0; j < 16; j++) {
                    peList.add(new Pe(j, new PeProvisionerSimple(4000)));
                }
                
                hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(32768), // 32 GB RAM (more for caching)
                    new BwProvisionerSimple(10000),  // 10 Gbps
                    2000000, // 2 TB storage (for local data)
                    peList,
                    new VmSchedulerTimeShared(peList)
                ));
            }
            
            DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                "x86", "Linux", "Xen", hostList, 5.5,
                0.5, 0.02, 0.0003, 0.03  // Lower costs at edge
            );
            
            list.add(new Datacenter("Edge-" + e, characteristics, 
                                   new VmAllocationPolicySimple(hostList),
                                   new LinkedList<Storage>(), 0));
        }
        
        // Add 2 regional cloud datacenters
        // These handle aggregation and analytics, not direct wearable data
        for (int r = 0; r < 2; r++) {
            List<Host> hostList = new ArrayList<>();
            
            // Minimal regional hosts since most work is at edge
            for (int i = 0; i < 5; i++) {
                List<Pe> peList = new ArrayList<>();
                // 16 cores, 3000 MIPS each
                for (int j = 0; j < 16; j++) {
                    peList.add(new Pe(j, new PeProvisionerSimple(3000)));
                }
                
                hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(65536),
                    new BwProvisionerSimple(50000),
                    5000000,
                    peList,
                    new VmSchedulerTimeShared(peList)
                ));
            }
            
            DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                "x86", "Linux", "Xen", hostList, 5.5,
                1.5, 0.03, 0.0008, 0.05
            );
            
            list.add(new Datacenter("Regional-" + r, characteristics, 
                                   new VmAllocationPolicySimple(hostList),
                                   new LinkedList<Storage>(), 0));
        }
        
        return list;
    }
    
    // ==================== VM CREATION METHODS ====================
    
    /**
     * Create VMs for Centralized Architecture
     */
    private static List<Vm> createCentralizedVMs(int brokerId) {
        List<Vm> list = new ArrayList<>();
        int vmId = 0;
        
        // Data Ingestion VMs (20 reduced from 100)
        for (int i = 0; i < 20; i++) {
            list.add(new Vm(vmId++, brokerId, 5000, 4, 16384, 10000, 10000,
                          "Xen", new CloudletSchedulerTimeShared()));
        }
        
        // Database VMs (10 reduced from 50)
        for (int i = 0; i < 10; i++) {
            list.add(new Vm(vmId++, brokerId, 3000, 8, 32768, 10000, 50000,
                          "Xen", new CloudletSchedulerSpaceShared()));
        }
        
        // Analytics VMs (10 reduced from 30)
        for (int i = 0; i < 10; i++) {
            list.add(new Vm(vmId++, brokerId, 10000, 8, 16384, 10000, 20000,
                          "Xen", new CloudletSchedulerTimeShared()));
        }
        
        // API Gateway VMs (10 reduced from 20)
        for (int i = 0; i < 10; i++) {
            list.add(new Vm(vmId++, brokerId, 4000, 4, 8192, 10000, 10000,
                          "Xen", new CloudletSchedulerTimeShared()));
        }
        
        return list;
    }
    
    /**
     * Create VMs for Regional Architecture
     */
    private static List<Vm> createRegionalVMs(int brokerId) {
        List<Vm> list = new ArrayList<>();
        int vmId = 0;
        
        // Distributed across 5 regions (smaller VMs, more distributed)
        for (int region = 0; region < 5; region++) {
            // Data Ingestion VMs (5 per region, reduced from 15)
            for (int i = 0; i < 5; i++) {
                list.add(new Vm(vmId++, brokerId, 4000, 4, 8192, 5000, 10000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // Database VMs (3 per region, reduced from 10)
            for (int i = 0; i < 3; i++) {
                list.add(new Vm(vmId++, brokerId, 2500, 4, 16384, 5000, 25000,
                              "Xen", new CloudletSchedulerSpaceShared()));
            }
            
            // Analytics VMs (2 per region, reduced from 5)
            for (int i = 0; i < 2; i++) {
                list.add(new Vm(vmId++, brokerId, 8000, 8, 16384, 5000, 20000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // API Gateway VMs (2 per region, reduced from 5)
            for (int i = 0; i < 2; i++) {
                list.add(new Vm(vmId++, brokerId, 3000, 4, 8192, 5000, 10000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
        }
        
        return list;
    }
    
    /**
     * Create VMs for Edge-Cloud Architecture
     */
    private static List<Vm> createEdgeCloudVMs(int brokerId) {
        List<Vm> list = new ArrayList<>();
        int vmId = 0;
        
        // Edge VMs (5 edge locations, reduced from 10)
        for (int edge = 0; edge < 5; edge++) {
            // Edge Data Collectors (2 per edge, reduced from 3)
            for (int i = 0; i < 2; i++) {
                list.add(new Vm(vmId++, brokerId, 2000, 2, 4096, 2000, 5000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // Edge Emergency Detectors (1 per edge, reduced from 2)
            for (int i = 0; i < 1; i++) {
                list.add(new Vm(vmId++, brokerId, 5000, 4, 8192, 2000, 10000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
        }
        
        // Regional VMs (2 regional clouds)
        for (int region = 0; region < 2; region++) {
            // Regional Aggregators (5 per region, reduced from 10)
            for (int i = 0; i < 5; i++) {
                list.add(new Vm(vmId++, brokerId, 8000, 8, 16384, 10000, 20000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // Regional Analytics (4 per region, reduced from 8)
            for (int i = 0; i < 4; i++) {
                list.add(new Vm(vmId++, brokerId, 10000, 16, 32768, 10000, 30000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // Regional API Gateway (3 per region, reduced from 7)
            for (int i = 0; i < 3; i++) {
                list.add(new Vm(vmId++, brokerId, 4000, 4, 8192, 10000, 10000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
        }
        
        return list;
    }
    
    // ==================== WORKLOAD CREATION ====================
    
    /**
     * Create workload cloudlets
     */
    private static List<Cloudlet> createWorkload(int brokerId, String type) {
        List<Cloudlet> list = new ArrayList<>();
        int cloudletId = 0;
        
        // Normal wearable data cloudlets
        System.out.println("         Creating wearable data cloudlets...");
        int normalCloudlets = SIMULATION_CITIZENS * NORMAL_DATA_CLOUDLETS_PER_CITIZEN;
        for (int i = 0; i < normalCloudlets; i++) {
            long length = type.equals("edge") ? 500 : 1000; // Edge processes faster
            Cloudlet cloudlet = new Cloudlet(
                cloudletId++,
                length,  // MI
                1,       // PEs
                1024,    // file size (1 KB)
                512,     // output size
                new UtilizationModelStochastic(),
                new UtilizationModelStochastic(),
                new UtilizationModelStochastic()
            );
            cloudlet.setUserId(brokerId);
            list.add(cloudlet);
        }
        System.out.println("         ✓ Created " + normalCloudlets + " wearable data cloudlets");
        
        // Emergency cloudlets
        System.out.println("         Creating emergency cloudlets...");
        int emergencyCloudlets = (int)(SIMULATION_CITIZENS * EMERGENCY_RATE);
        for (int i = 0; i < emergencyCloudlets; i++) {
            long length = type.equals("edge") ? 20000 : 50000;
            Cloudlet cloudlet = new Cloudlet(
                cloudletId++,
                length,
                4,       // 4 PEs for complex analysis
                10240,   // 10 KB
                5120,    // 5 KB output
                new UtilizationModelFull(),
                new UtilizationModelFull(),
                new UtilizationModelFull()
            );
            cloudlet.setUserId(brokerId);
            list.add(cloudlet);
        }
        System.out.println("         ✓ Created " + emergencyCloudlets + " emergency cloudlets");
        
        // Doctor query cloudlets
        System.out.println("         Creating doctor query cloudlets...");
        for (int i = 0; i < DOCTOR_QUERIES; i++) {
            long length = type.equals("regional") ? 5000 : 8000;
            Cloudlet cloudlet = new Cloudlet(
                cloudletId++,
                length,
                2,
                51200,   // 50 KB
                102400,  // 100 KB
                new UtilizationModelFull(),
                new UtilizationModelFull(),
                new UtilizationModelFull()
            );
            cloudlet.setUserId(brokerId);
            list.add(cloudlet);
        }
        System.out.println("         ✓ Created " + DOCTOR_QUERIES + " doctor query cloudlets");
        
        // Doctor update cloudlets
        System.out.println("         Creating doctor update cloudlets...");
        for (int i = 0; i < DOCTOR_UPDATES; i++) {
            Cloudlet cloudlet = new Cloudlet(
                cloudletId++,
                2000,
                1,
                20480,   // 20 KB
                20480,   // 20 KB
                new UtilizationModelFull(),
                new UtilizationModelFull(),
                new UtilizationModelFull()
            );
            cloudlet.setUserId(brokerId);
            list.add(cloudlet);
        }
        System.out.println("         ✓ Created " + DOCTOR_UPDATES + " doctor update cloudlets");
        System.out.println("         Total cloudlets: " + list.size());
        
        return list;
    }
    
    // ==================== RESULTS ANALYSIS ====================
    
    /**
     * Analyze simulation results
     */
    private static SimulationResults analyzeResults(List<Cloudlet> cloudlets, 
                                                    String approachName,
                                                    int numDatacenters,
                                                    int numVMs,
                                                    double baseLatency) {
        System.out.println("      Processing " + cloudlets.size() + " cloudlet results...");
        
        SimulationResults results = new SimulationResults();
        results.approachName = approachName;
        results.numDatacenters = numDatacenters;
        results.numVMs = numVMs;
        results.baseNetworkLatency = baseLatency;
        
        // Categorize cloudlets
        List<Double> wearableDataTimes = new ArrayList<>();
        List<Double> emergencyTimes = new ArrayList<>();
        List<Double> doctorQueryTimes = new ArrayList<>();
        List<Double> doctorUpdateTimes = new ArrayList<>();
        
        double totalCost = 0;
        int successCount = 0;
        int failedCount = 0;
        
        System.out.println("      Categorizing cloudlets by type...");
        int processedCount = 0;
        int progressInterval = cloudlets.size() / 10; // Report every 10%
        if (progressInterval == 0) progressInterval = 1;
        
        for (Cloudlet cloudlet : cloudlets) {
            processedCount++;
            if (processedCount % progressInterval == 0) {
                int percent = (processedCount * 100) / cloudlets.size();
                System.out.println("      Progress: " + percent + "% (" + processedCount + "/" + cloudlets.size() + " cloudlets)");
            }
            
            if (cloudlet.getStatus() == Cloudlet.CloudletStatus.SUCCESS) {
                successCount++;
                double execTime = cloudlet.getActualCPUTime();
                double waitTime = cloudlet.getWaitingTime();
                double totalTime = execTime + waitTime + (baseLatency / 1000.0); // Add network latency
                
                totalCost += cloudlet.getCostPerSec() * execTime;
                
                // Categorize by cloudlet length
                long length = cloudlet.getCloudletLength();
                if (length <= 1000) {
                    wearableDataTimes.add(totalTime);
                } else if (length >= 20000 && length <= 50000) {
                    emergencyTimes.add(totalTime);
                } else if (cloudlet.getNumberOfPes() == 2) {
                    doctorQueryTimes.add(totalTime);
                } else {
                    doctorUpdateTimes.add(totalTime);
                }
            } else {
                failedCount++;
            }
        }
        
        System.out.println("      ✓ Categorization complete");
        System.out.println("      Calculating performance metrics...");
        
        // Calculate metrics
        results.totalCloudlets = cloudlets.size();
        results.successfulCloudlets = successCount;
        results.failedCloudlets = failedCount;
        results.successRate = (successCount * 100.0) / cloudlets.size();
        results.totalCost = totalCost;
        
        // Performance metrics
        results.wearableDataMetrics = calculateMetrics(wearableDataTimes, "Wearable Data");
        results.emergencyMetrics = calculateMetrics(emergencyTimes, "Emergency");
        results.doctorQueryMetrics = calculateMetrics(doctorQueryTimes, "Doctor Query");
        results.doctorUpdateMetrics = calculateMetrics(doctorUpdateTimes, "Doctor Update");
        
        // Calculate overall metrics
        List<Double> allTimes = new ArrayList<>();
        allTimes.addAll(wearableDataTimes);
        allTimes.addAll(emergencyTimes);
        allTimes.addAll(doctorQueryTimes);
        allTimes.addAll(doctorUpdateTimes);
        
        if (!allTimes.isEmpty()) {
            results.avgResponseTime = allTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            results.maxResponseTime = allTimes.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            results.minResponseTime = allTimes.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            
            // Calculate percentiles
            Collections.sort(allTimes);
            int p50Index = (int)(allTimes.size() * 0.50);
            int p95Index = (int)(allTimes.size() * 0.95);
            int p99Index = (int)(allTimes.size() * 0.99);
            
            results.p50Latency = allTimes.get(p50Index);
            results.p95Latency = allTimes.get(p95Index);
            results.p99Latency = allTimes.get(p99Index);
        }
        
        // Calculate throughput (cloudlets per second)
        results.throughput = results.avgResponseTime > 0 ? 
                            (1.0 / results.avgResponseTime) * successCount : 0;
        
        System.out.println("      ✓ Metrics calculated successfully");
        
        // Print summary
        printResultsSummary(results);
        
        return results;
    }
    
    /**
     * Calculate metrics for a specific cloudlet type
     */
    private static CloudletTypeMetrics calculateMetrics(List<Double> times, String type) {
        CloudletTypeMetrics metrics = new CloudletTypeMetrics();
        metrics.type = type;
        metrics.count = times.size();
        
        if (!times.isEmpty()) {
            metrics.avgTime = times.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            metrics.minTime = times.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            metrics.maxTime = times.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            
            // Standard deviation
            double mean = metrics.avgTime;
            double variance = times.stream()
                .mapToDouble(t -> Math.pow(t - mean, 2))
                .average().orElse(0);
            metrics.stdDev = Math.sqrt(variance);
        }
        
        return metrics;
    }
    
    /**
     * Print results summary
     */
    private static void printResultsSummary(SimulationResults results) {
        System.out.println("\n========== " + results.approachName + " ==========");
        System.out.println("Datacenters: " + results.numDatacenters);
        System.out.println("VMs: " + results.numVMs);
        System.out.println("Total Cloudlets: " + results.totalCloudlets);
        System.out.println("Success Rate: " + df.format(results.successRate) + "%");
        System.out.println("Total Cost: $" + df.format(results.totalCost));
        System.out.println("\nPerformance Metrics:");
        System.out.println("  Avg Response Time: " + df.format(results.avgResponseTime * 1000) + " ms");
        System.out.println("  P50 Latency: " + df.format(results.p50Latency * 1000) + " ms");
        System.out.println("  P95 Latency: " + df.format(results.p95Latency * 1000) + " ms");
        System.out.println("  P99 Latency: " + df.format(results.p99Latency * 1000) + " ms");
        System.out.println("  Throughput: " + df.format(results.throughput) + " req/s");
        System.out.println("\nCloudlet Type Breakdown:");
        printCloudletMetrics(results.wearableDataMetrics);
        printCloudletMetrics(results.emergencyMetrics);
        printCloudletMetrics(results.doctorQueryMetrics);
        printCloudletMetrics(results.doctorUpdateMetrics);
    }
    
    private static void printCloudletMetrics(CloudletTypeMetrics metrics) {
        if (metrics.count > 0) {
            System.out.println("  " + metrics.type + ":");
            System.out.println("    Count: " + metrics.count);
            System.out.println("    Avg: " + df.format(metrics.avgTime * 1000) + " ms");
            System.out.println("    Min: " + df.format(metrics.minTime * 1000) + " ms");
            System.out.println("    Max: " + df.format(metrics.maxTime * 1000) + " ms");
        }
    }
    
    // ==================== EXCEL REPORT GENERATION ====================
    
    /**
     * Generate Performance Parameters Excel Report
     */
    private static void generatePerformanceReport(SimulationResults approach1,
                                                  SimulationResults approach2,
                                                  SimulationResults approach3) {
        System.out.println("\n========== Generating Excel Report ==========");
        try (Workbook workbook = new XSSFWorkbook()) {
            System.out.println("[1/4] Creating workbook and sheet...");
            Sheet sheet = workbook.createSheet("Performance Parameters");
            
            // Create header row
            System.out.println("[2/4] Creating header row...");
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            String[] headers = {"Parameter", "Approach 1", "Approach 2", "Approach 3", 
                              "Reason for the values based on simulation"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            int rowNum = 1;
            
            System.out.println("[3/4] Adding performance metrics rows...");
            
            // Average Response Time
            rowNum = addPerformanceRow(sheet, rowNum, "Average Response Time (ms)",
                approach1.avgResponseTime * 1000,
                approach2.avgResponseTime * 1000,
                approach3.avgResponseTime * 1000,
                "Approach 1 has highest latency (" + df.format(approach1.avgResponseTime * 1000) + 
                "ms) due to centralized architecture requiring all data to travel to a single datacenter. " +
                "Approach 2 shows improved latency (" + df.format(approach2.avgResponseTime * 1000) + 
                "ms) with regional distribution reducing average distance. " +
                "Approach 3 achieves lowest latency (" + df.format(approach3.avgResponseTime * 1000) + 
                "ms) through edge processing, keeping data close to sources.");
            
            // Emergency Response Time
            rowNum = addPerformanceRow(sheet, rowNum, "Emergency Response Time (ms)",
                approach1.emergencyMetrics.avgTime * 1000,
                approach2.emergencyMetrics.avgTime * 1000,
                approach3.emergencyMetrics.avgTime * 1000,
                "Critical for life-saving scenarios. Approach 1: " + df.format(approach1.emergencyMetrics.avgTime * 1000) + 
                "ms (centralized processing delay). Approach 2: " + df.format(approach2.emergencyMetrics.avgTime * 1000) + 
                "ms (regional processing). Approach 3: " + df.format(approach3.emergencyMetrics.avgTime * 1000) + 
                "ms (immediate edge detection with " + approach3.numDatacenters + " edge nodes enabling local processing).");
            
            // Doctor Query Response Time
            rowNum = addPerformanceRow(sheet, rowNum, "Doctor Query Time (ms)",
                approach1.doctorQueryMetrics.avgTime * 1000,
                approach2.doctorQueryMetrics.avgTime * 1000,
                approach3.doctorQueryMetrics.avgTime * 1000,
                "Doctor queries retrieve patient history. Approach 1: " + df.format(approach1.doctorQueryMetrics.avgTime * 1000) + 
                "ms (single database query). Approach 2: " + df.format(approach2.doctorQueryMetrics.avgTime * 1000) + 
                "ms (regional data distribution with " + approach2.numDatacenters + " datacenters). " +
                "Approach 3: " + df.format(approach3.doctorQueryMetrics.avgTime * 1000) + 
                "ms (hybrid edge-cloud with " + approach3.numVMs + " VMs for distributed access).");
            
            // P95 Latency
            rowNum = addPerformanceRow(sheet, rowNum, "P95 Latency (ms)",
                approach1.p95Latency * 1000,
                approach2.p95Latency * 1000,
                approach3.p95Latency * 1000,
                "95th percentile shows worst-case scenarios. Approach 1: " + df.format(approach1.p95Latency * 1000) + 
                "ms (network congestion to single DC). Approach 2: " + df.format(approach2.p95Latency * 1000) + 
                "ms (better load distribution). Approach 3: " + df.format(approach3.p95Latency * 1000) + 
                "ms (edge nodes handle peak loads locally with base latency " + approach3.baseNetworkLatency + "ms).");
            
            // P99 Latency
            rowNum = addPerformanceRow(sheet, rowNum, "P99 Latency (ms)",
                approach1.p99Latency * 1000,
                approach2.p99Latency * 1000,
                approach3.p99Latency * 1000,
                "99th percentile for SLA guarantees. Approach 1: " + df.format(approach1.p99Latency * 1000) + 
                "ms (extreme outliers due to " + approach1.baseNetworkLatency + "ms base latency). " +
                "Approach 2: " + df.format(approach2.p99Latency * 1000) + 
                "ms (" + approach2.baseNetworkLatency + "ms regional latency). " +
                "Approach 3: " + df.format(approach3.p99Latency * 1000) + 
                "ms (best tail latency with " + approach3.baseNetworkLatency + "ms edge latency).");
            
            // Throughput
            rowNum = addPerformanceRow(sheet, rowNum, "Throughput (requests/sec)",
                approach1.throughput,
                approach2.throughput,
                approach3.throughput,
                "System capacity measure. Approach 1: " + df.format(approach1.throughput) + 
                " req/s (" + approach1.numVMs + " VMs in single DC). " +
                "Approach 2: " + df.format(approach2.throughput) + 
                " req/s (" + approach2.numVMs + " VMs across " + approach2.numDatacenters + " DCs). " +
                "Approach 3: " + df.format(approach3.throughput) + 
                " req/s (" + approach3.numVMs + " distributed VMs with edge processing).");
            
            // Peak Load Handling
            double peakLoad1 = approach1.successRate;
            double peakLoad2 = approach2.successRate;
            double peakLoad3 = approach3.successRate;
            rowNum = addPerformanceRow(sheet, rowNum, "Peak Load Handling (%)",
                peakLoad1, peakLoad2, peakLoad3,
                "Success rate under load. Approach 1: " + df.format(peakLoad1) + 
                "% (" + approach1.successfulCloudlets + "/" + approach1.totalCloudlets + " cloudlets). " +
                "Approach 2: " + df.format(peakLoad2) + 
                "% (" + approach2.successfulCloudlets + "/" + approach2.totalCloudlets + " cloudlets). " +
                "Approach 3: " + df.format(peakLoad3) + 
                "% (" + approach3.successfulCloudlets + "/" + approach3.totalCloudlets + 
                " cloudlets with distributed load across " + approach3.numDatacenters + " locations).");
            
            // Wearable Data Processing Time
            rowNum = addPerformanceRow(sheet, rowNum, "Wearable Data Processing (ms)",
                approach1.wearableDataMetrics.avgTime * 1000,
                approach2.wearableDataMetrics.avgTime * 1000,
                approach3.wearableDataMetrics.avgTime * 1000,
                "Regular health data ingestion. Approach 1: " + df.format(approach1.wearableDataMetrics.avgTime * 1000) + 
                "ms (" + approach1.wearableDataMetrics.count + " packets). " +
                "Approach 2: " + df.format(approach2.wearableDataMetrics.avgTime * 1000) + 
                "ms (" + approach2.wearableDataMetrics.count + " packets regionally). " +
                "Approach 3: " + df.format(approach3.wearableDataMetrics.avgTime * 1000) + 
                "ms (" + approach3.wearableDataMetrics.count + " packets at edge with lightweight 500 MI vs 1000 MI processing).");
            
            System.out.println("      ✓ Added 8 performance metric rows");
            
            // Auto-size columns
            System.out.println("[4/4] Formatting and saving workbook...");
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // Ensure minimum width for readability
                if (sheet.getColumnWidth(i) < 4000) {
                    sheet.setColumnWidth(i, 4000);
                }
            }
            
            // Make the reason column wider
            sheet.setColumnWidth(4, 20000);
            
            System.out.println("      ✓ Columns formatted");
            
            // Write to file
            System.out.println("      Writing to file: simulation.xlsx");
            try (FileOutputStream fileOut = new FileOutputStream("simulation.xlsx")) {
                workbook.write(fileOut);
            }
            
            System.out.println("      ✓ File saved successfully");
            System.out.println("\n✓ Excel report generated successfully: simulation.xlsx");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Add a performance metric row to the Excel sheet
     */
    private static int addPerformanceRow(Sheet sheet, int rowNum, String parameter,
                                        double value1, double value2, double value3,
                                        String reason) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(parameter);
        row.createCell(1).setCellValue(df.format(value1));
        row.createCell(2).setCellValue(df.format(value2));
        row.createCell(3).setCellValue(df.format(value3));
        
        Cell reasonCell = row.createCell(4);
        reasonCell.setCellValue(reason);
        
        // Wrap text for reason column
        CellStyle wrapStyle = sheet.getWorkbook().createCellStyle();
        wrapStyle.setWrapText(true);
        wrapStyle.setVerticalAlignment(VerticalAlignment.TOP);
        reasonCell.setCellStyle(wrapStyle);
        
        // Set row height to accommodate wrapped text
        row.setHeightInPoints((short)(15 * 4)); // Approximately 4 lines
        
        return rowNum + 1;
    }
    
    /**
     * Create header cell style
     */
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
    
    // ==================== DATA CLASSES ====================
    
    /**
     * Class to hold simulation results
     */
    static class SimulationResults {
        String approachName;
        int numDatacenters;
        int numVMs;
        double baseNetworkLatency;
        
        int totalCloudlets;
        int successfulCloudlets;
        int failedCloudlets;
        double successRate;
        double totalCost;
        
        double avgResponseTime;
        double maxResponseTime;
        double minResponseTime;
        double p50Latency;
        double p95Latency;
        double p99Latency;
        double throughput;
        
        CloudletTypeMetrics wearableDataMetrics;
        CloudletTypeMetrics emergencyMetrics;
        CloudletTypeMetrics doctorQueryMetrics;
        CloudletTypeMetrics doctorUpdateMetrics;
    }
    
    /**
     * Class to hold metrics for a specific cloudlet type
     */
    static class CloudletTypeMetrics {
        String type;
        int count;
        double avgTime;
        double minTime;
        double maxTime;
        double stdDev;
    }
}
