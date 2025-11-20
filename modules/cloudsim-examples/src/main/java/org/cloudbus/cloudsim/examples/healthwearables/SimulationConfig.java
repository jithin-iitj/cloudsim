package org.cloudbus.cloudsim.examples.healthwearables;

/**
 * Configuration parameters for Health Wearables Simulation
 * 
 * Scaled for 138 Million Users (India's 60+ population)
 * Using representative sampling for simulation efficiency
 */
public class SimulationConfig {
    
    // Target Production Scale
    public static final long TOTAL_USERS = 138_000_000L; // 138 million
    public static final int SIMULATION_SAMPLE_RATIO = 100; // Simulate 1 in 100 users (more realistic sample)
    
    // Workload Configuration (Minimal test - 500 cloudlets)
    public static int SIMULATION_CITIZENS = 100; // Minimal test
    public static int NORMAL_DATA_CLOUDLETS_PER_CITIZEN = 5; // 5 uploads per day
    public static double EMERGENCY_RATE = 0.0; // Disabled for simplicity
    public static int DOCTOR_QUERIES = 0; // Disabled for simplicity
    public static int DOCTOR_UPDATES = 0;  // Disabled for simplicity
    
    // Network Latency (milliseconds)
    public static final double CENTRALIZED_LATENCY_MS = 200.0;
    public static final double REGIONAL_LATENCY_MS = 75.0;
    public static final double EDGE_LATENCY_MS = 20.0;
    public static final double CENTRALIZED_BASE_LATENCY = 200.0;
    public static final double REGIONAL_BASE_LATENCY = 75.0;
    public static final double EDGE_BASE_LATENCY = 20.0;
    
    private SimulationConfig() {
        // Utility class
    }
    
    public static void setWorkload(int citizens, int cloudletsPerCitizen, 
                                   double emergencyRate, int queries, int updates) {
        SIMULATION_CITIZENS = citizens;
        NORMAL_DATA_CLOUDLETS_PER_CITIZEN = cloudletsPerCitizen;
        EMERGENCY_RATE = emergencyRate;
        DOCTOR_QUERIES = queries;
        DOCTOR_UPDATES = updates;
    }
    
    public static void setWorkload(int citizens, int cloudletsPerCitizen) {
        SIMULATION_CITIZENS = citizens;
        NORMAL_DATA_CLOUDLETS_PER_CITIZEN = cloudletsPerCitizen;
    }
    
    public static int getTotalCloudlets() {
        return (SIMULATION_CITIZENS * NORMAL_DATA_CLOUDLETS_PER_CITIZEN) +
               (int)(SIMULATION_CITIZENS * EMERGENCY_RATE) +
               DOCTOR_QUERIES + DOCTOR_UPDATES;
    }
    
    /**
     * Get projected metrics for full 138M user scale
     */
    public static long getProjectedTotalCloudlets() {
        return getTotalCloudlets() * SIMULATION_SAMPLE_RATIO;
    }
    
    public static String getScaleInfo() {
        return String.format("Simulating %,d users (1:%,d sample) representing %,d million total users",
                           SIMULATION_CITIZENS, SIMULATION_SAMPLE_RATIO, TOTAL_USERS / 1_000_000);
    }
}