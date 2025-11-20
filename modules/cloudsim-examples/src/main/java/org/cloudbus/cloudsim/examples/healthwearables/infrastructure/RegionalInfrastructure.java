package org.cloudbus.cloudsim.examples.healthwearables.infrastructure;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.provisioners.*;

import java.util.*;

/**
 * Factory for creating Approach 2: Regional Distributed infrastructure
 */
public class RegionalInfrastructure {
    
    /**
     * Create Regional Datacenters
     */
    public static List<Datacenter> createDatacenters() throws Exception {
        List<Datacenter> list = new ArrayList<>();
        String[] regions = {"North-Delhi", "South-Bengaluru", "East-Kolkata", 
                           "West-Mumbai", "Northeast-Guwahati"};
        
        for (String region : regions) {
            List<Host> hostList = new ArrayList<>();
            
            // Create 30 hosts per region (3x increase for 138M users)
            for (int i = 0; i < 30; i++) {
                List<Pe> peList = new ArrayList<>();
                // 48 cores per host, 4000 MIPS each (increased capacity)
                for (int j = 0; j < 48; j++) {
                    peList.add(new Pe(j, new PeProvisionerSimple(4000)));
                }
                
                hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(262144), // 256 GB RAM (4x increase)
                    new BwProvisionerSimple(100000),   // 100 Gbps (2x increase)
                    10000000, // 10 TB storage
                    peList,
                    new VmSchedulerTimeShared(peList)
                ));
            }
            
            DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                "x86", "Linux", "Xen", hostList, 5.5,
                2.5, 0.048, 0.012, 0.087 // Azure pricing
            );
            
            list.add(new Datacenter(region, characteristics, 
                                   new VmAllocationPolicySimple(hostList),
                                   new LinkedList<Storage>(), 0));
        }
        
        return list;
    }
    
    /**
     * Create VMs for Regional Architecture
     * Scaled for 138M users
     */
    public static List<Vm> createVMs(int brokerId) {
        List<Vm> list = new ArrayList<>();
        int vmId = 0;
        
        // Distributed across 5 regions - scaled
        for (int region = 0; region < 5; region++) {
            // Data Ingestion VMs (10 per region) - 3x increase
            for (int i = 0; i < 10; i++) {
                list.add(new Vm(vmId++, brokerId, 4000, 8, 16384, 10000, 20000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // Database VMs (10 per region) - 3x increase
            for (int i = 0; i < 10; i++) {
                list.add(new Vm(vmId++, brokerId, 3500, 16, 65536, 10000, 100000,
                              "Xen", new CloudletSchedulerSpaceShared()));
            }
            
            // Analytics VMs (8 per region) - 4x increase
            for (int i = 0; i < 8; i++) {
                list.add(new Vm(vmId++, brokerId, 8000, 12, 32768, 10000, 40000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // API Gateway VMs (6 per region) - 3x increase
            for (int i = 0; i < 6; i++) {
                list.add(new Vm(vmId++, brokerId, 4000, 8, 16384, 10000, 20000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
        }
        
        return list; // Total: 170 VMs (34 per region × 5 regions)
    }
}