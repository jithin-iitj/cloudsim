package org.cloudbus.cloudsim.examples.healthwearables;

import java.util.*;

/**
 * Data class to hold simulation results
 */
public class SimulationResults {
    public String approachName;
    public int numDatacenters;
    public int numVMs;
    public double baseNetworkLatency;
    
    // Cloudlet metrics
    public int totalCloudlets;
    public int successfulCloudlets;
    public int failedCloudlets;
    public double successRate;
    
    // Performance metrics
    public double avgResponseTime;
    public double maxResponseTime;
    public double minResponseTime;
    public double p50Latency;
    public double p95Latency;
    public double p99Latency;
    public double throughput;
    
    // Cost metrics
    public double totalCost;
    public double cpuCost;
    public double memoryCost;
    public double storageCost;
    public double bandwidthCost;
    
    // Cloudlet type metrics map
    public Map<String, CloudletTypeMetrics> cloudletTypeMetrics = new HashMap<>();
    
    /**
     * Nested class for cloudlet type metrics
     */
    public static class CloudletTypeMetrics {
        public String type;
        public int count;
        public double avgTime;
        public double avgResponseTime;
        public double minTime;
        public double maxTime;
        public double stdDev;
        public double successRate;
    }
}
