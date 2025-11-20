package org.cloudbus.cloudsim.examples.healthwearables.infrastructure;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.provisioners.*;

import java.util.*;

/**
 * Factory for creating Approach 1: Centralized Cloud infrastructure
 */
public class CentralizedInfrastructure {
    
    /**
     * Create Centralized Datacenter
     */
    public static Datacenter createDatacenter() throws Exception {
        return createDatacenter("Centralized-DC");
    }
    
    /**
     * Create Centralized Datacenter with custom name
     * Scaled for 138M users support
     */
    public static Datacenter createDatacenter(String name) throws Exception {
        List<Host> hostList = new ArrayList<>();
        
        // Create 100 powerful hosts (scaled for 138M users)
        for (int i = 0; i < 100; i++) {
            List<Pe> peList = new ArrayList<>();
            // 64 cores per host, 5000 MIPS each (Azure D64s_v3 equivalent)
            for (int j = 0; j < 64; j++) {
                peList.add(new Pe(j, new PeProvisionerSimple(5000)));
            }
            
            hostList.add(new Host(
                i,
                new RamProvisionerSimple(262144), // 256 GB RAM
                new BwProvisionerSimple(100000),   // 100 Gbps
                20000000, // 20 TB storage
                peList,
                new VmSchedulerTimeShared(peList)
            ));
        }
        
        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
            "x86", "Linux", "Xen", hostList, 5.5, // IST timezone
            3.0, 0.048, 0.012, 0.087 // Azure costs: CPU/vCPU/hr, RAM/GB/hr, storage, bandwidth/GB
        );
        
        return new Datacenter(name, characteristics, 
                            new VmAllocationPolicySimple(hostList),
                            new LinkedList<Storage>(), 0);
    }
    
    /**
     * Create VMs for Centralized Architecture
     * Scaled for 138M users support
     */
    public static List<Vm> createVMs(int brokerId) {
        List<Vm> list = new ArrayList<>();
        int vmId = 0;
        
        // Data Ingestion VMs (40 - scaled 2x)
        for (int i = 0; i < 40; i++) {
            list.add(new Vm(vmId++, brokerId, 5000, 4, 16384, 10000, 10000,
                          "Xen", new CloudletSchedulerTimeShared()));
        }
        
        // Database VMs (30 - scaled 2x)
        for (int i = 0; i < 30; i++) {
            list.add(new Vm(vmId++, brokerId, 3000, 8, 32768, 10000, 50000,
                          "Xen", new CloudletSchedulerSpaceShared()));
        }
        
        // Analytics VMs (20 - scaled 2x)
        for (int i = 0; i < 20; i++) {
            list.add(new Vm(vmId++, brokerId, 10000, 8, 16384, 10000, 20000,
                          "Xen", new CloudletSchedulerTimeShared()));
        }
        
        // API Gateway VMs (10 - scaled 2x)
        for (int i = 0; i < 10; i++) {
            list.add(new Vm(vmId++, brokerId, 4000, 4, 8192, 10000, 10000,
                          "Xen", new CloudletSchedulerTimeShared()));
        }
        
        return list; // Total: 100 VMs
    }
}
