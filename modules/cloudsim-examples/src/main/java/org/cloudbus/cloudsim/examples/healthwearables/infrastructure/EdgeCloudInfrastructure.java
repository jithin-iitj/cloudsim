package org.cloudbus.cloudsim.examples.healthwearables.infrastructure;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.provisioners.*;

import java.util.*;

/**
 * Factory for creating Approach 3: Edge-Cloud Hybrid infrastructure
 */
public class EdgeCloudInfrastructure {
    
    /**
     * Create Edge and Regional Datacenters
     */
    public static List<Datacenter> createDatacenters() throws Exception {
        List<Datacenter> list = new ArrayList<>();
        
        // 5 Edge Datacenters (close to users)
        String[] edgeLocations = {"Edge-Tier1", "Edge-Tier2", "Edge-Metro", 
                                 "Edge-Rural", "Edge-Remote"};
        
        for (String location : edgeLocations) {
            List<Host> hostList = new ArrayList<>();
            
            // 200 hosts per edge location (massive scale for 1.38M simulated users)
            for (int i = 0; i < 200; i++) {
                List<Pe> peList = new ArrayList<>();
                // 128 cores, 10000 MIPS each (ultra high performance)
                for (int j = 0; j < 128; j++) {
                    peList.add(new Pe(j, new PeProvisionerSimple(10000)));
                }
                
                hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(524288), // 512 GB RAM
                    new BwProvisionerSimple(200000),   // 200 Gbps
                    20000000, // 20 TB storage
                    peList,
                    new VmSchedulerTimeShared(peList)
                ));
            }
            
            DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                "x86", "Linux", "Xen", hostList, 4.0,
                3.0, 0.048, 0.012, 0.087 // Azure pricing
            );
            
            list.add(new Datacenter(location, characteristics,
                                   new VmAllocationPolicySimple(hostList),
                                   new LinkedList<Storage>(), 0));
        }
        
        // 2 Regional Datacenters (backup/heavy processing)
        String[] regionalLocations = {"Regional-Primary", "Regional-Secondary"};
        
        for (String region : regionalLocations) {
            List<Host> hostList = new ArrayList<>();
            
            // 150 hosts per regional datacenter (massive scale)
            for (int i = 0; i < 150; i++) {
                List<Pe> peList = new ArrayList<>();
                // 128 cores, 8000 MIPS each
                for (int j = 0; j < 128; j++) {
                    peList.add(new Pe(j, new PeProvisionerSimple(8000)));
                }
                
                hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(1048576), // 1 TB RAM (massive for DB operations)
                    new BwProvisionerSimple(200000),   // 200 Gbps
                    50000000, // 50 TB storage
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
     * Create VMs for Edge-Cloud Hybrid Architecture
     * Massively scaled for 1.38M simulated users (7M+ cloudlets)
     */
    public static List<Vm> createVMs(int brokerId) {
        List<Vm> list = new ArrayList<>();
        int vmId = 0;
        
        // Edge VMs (5 edge locations) - massively scaled
        for (int edge = 0; edge < 5; edge++) {
            // Lightweight Data Ingestion (50 per edge - handle high volume)
            for (int i = 0; i < 50; i++) {
                list.add(new Vm(vmId++, brokerId, 8000, 16, 32768, 10000, 20000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // Quick Response Cache (40 per edge - fast access)
            for (int i = 0; i < 40; i++) {
                list.add(new Vm(vmId++, brokerId, 7000, 16, 32768, 10000, 20000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // Edge Analytics (30 per edge - real-time processing)
            for (int i = 0; i < 30; i++) {
                list.add(new Vm(vmId++, brokerId, 9000, 24, 65536, 10000, 40000,
                              "Xen", new CloudletSchedulerSpaceShared()));
            }
        }
        
        // Regional VMs (2 regional datacenters) - massive scale
        for (int region = 0; region < 2; region++) {
            // Heavy Database VMs (80 per region - handle massive queries)
            for (int i = 0; i < 80; i++) {
                list.add(new Vm(vmId++, brokerId, 6000, 32, 131072, 20000, 100000,
                              "Xen", new CloudletSchedulerSpaceShared()));
            }
            
            // Advanced Analytics (60 per region - complex computations)
            for (int i = 0; i < 60; i++) {
                list.add(new Vm(vmId++, brokerId, 9000, 24, 98304, 20000, 80000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
            
            // API Gateway (40 per region - high throughput)
            for (int i = 0; i < 40; i++) {
                list.add(new Vm(vmId++, brokerId, 7000, 16, 32768, 20000, 40000,
                              "Xen", new CloudletSchedulerTimeShared()));
            }
        }
        
        return list; // Total: 960 VMs (600 edge + 360 regional)
    }
}
