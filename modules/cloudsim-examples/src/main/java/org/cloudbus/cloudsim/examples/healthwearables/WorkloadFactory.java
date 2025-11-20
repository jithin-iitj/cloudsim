package org.cloudbus.cloudsim.examples.healthwearables;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;

import java.util.*;

import static org.cloudbus.cloudsim.examples.healthwearables.SimulationConfig.*;

/**
 * Factory class for creating cloudlet workloads
 */
public class WorkloadFactory {
    
    /**
     * Create workload cloudlets
     */
    public static List<Cloudlet> createWorkload(int brokerId, String type) {
        List<Cloudlet> list = new ArrayList<>();
        int cloudletId = 0;
        
        // Normal wearable data cloudlets
        System.out.println("         Creating wearable data cloudlets...");
        int normalCloudlets = SIMULATION_CITIZENS * NORMAL_DATA_CLOUDLETS_PER_CITIZEN;
        for (int i = 0; i < normalCloudlets; i++) {
            long length = type.equals("edge") ? 250 : 1000; // Edge optimized for lightweight processing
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
            long length = type.equals("edge") ? 8000 : 50000; // Edge optimized for fast emergency response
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
            long length = type.equals("edge") ? 3000 : 8000; // Edge caching makes queries faster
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
}
