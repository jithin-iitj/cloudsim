# Health Wearables Cloud Architecture Simulation

## Overview

This project simulates and compares three cloud architectures for a health monitoring system serving India's senior citizens (60+ age group). The simulation evaluates performance, cost, reliability, and network metrics for:

1. **Approach 1: Centralized Cloud** - Single powerful datacenter
2. **Approach 2: Geo-Distributed Regional** - 5 regional datacenters across India
3. **Approach 3: Edge-Cloud Hybrid** - 5 edge locations + 2 regional datacenters

## Project Structure

```
healthwearables/
├── HealthWearablesSimulation.java    # Main orchestrator with CLI support
├── SimulationConfig.java             # Configuration parameters
├── SimulationResults.java            # Results data class
├── WorkloadFactory.java              # Cloudlet generation factory
├── ResultsAnalyzer.java              # Results analysis & metrics calculation
├── ExcelReportGenerator.java         # Excel report generation with Apache POI
└── infrastructure/
    ├── CentralizedInfrastructure.java   # Approach 1: Centralized datacenter factory
    ├── RegionalInfrastructure.java      # Approach 2: Regional datacenters factory
    └── EdgeCloudInfrastructure.java     # Approach 3: Edge-Cloud hybrid factory
```

## Configuration

### Workload Parameters (SimulationConfig.java)

- **Citizens**: 2,500 senior citizens
- **Cloudlets per Citizen**: 5 normal data uploads
- **Emergency Rate**: 1% (25 emergency cloudlets)
- **Doctor Queries**: 100
- **Doctor Updates**: 100
- **Total Cloudlets**: 12,725

### Network Latency

- **Centralized**: 200ms base latency
- **Regional**: 75ms base latency  
- **Edge**: 20ms base latency

### Infrastructure Specifications

#### Approach 1: Centralized Cloud
- **Datacenters**: 1
- **Hosts**: 50 hosts
- **Cores per Host**: 32 cores @ 5000 MIPS each
- **RAM per Host**: 128 GB
- **Storage per Host**: 10 TB
- **Bandwidth**: 100 Gbps
- **Total MIPS**: 8,000,000
- **VMs**: 50 (20 ingestion, 15 database, 10 analytics, 5 API gateway)

#### Approach 2: Geo-Distributed Regional
- **Datacenters**: 5 (North-Delhi, South-Bengaluru, East-Kolkata, West-Mumbai, Northeast-Guwahati)
- **Hosts per DC**: 10 hosts
- **Cores per Host**: 16 cores @ 3000 MIPS each
- **RAM per Host**: 64 GB
- **Storage per Host**: 5 TB
- **Bandwidth**: 50 Gbps
- **Total MIPS**: 2,400,000
- **VMs per Region**: 10 (3 ingestion, 3 database, 2 analytics, 2 API gateway)

#### Approach 3: Edge-Cloud Hybrid
- **Edge DCs**: 5 (Tier1, Tier2, Metro, Rural, Remote)
  - **Hosts per Edge**: 10 hosts
  - **Cores per Host**: 16 cores @ 4000 MIPS each
  - **RAM per Host**: 32 GB
  - **Storage per Host**: 2 TB
  - **Bandwidth**: 25 Gbps
  - **Edge Total MIPS**: 3,200,000
- **Regional DCs**: 2 (Primary, Secondary)
  - **Hosts per Regional**: 15 hosts
  - **Cores per Host**: 16 cores @ 3000 MIPS each
  - **RAM per Host**: 64 GB
  - **Storage per Host**: 5 TB
  - **Bandwidth**: 50 Gbps
  - **Regional Total MIPS**: 1,440,000
- **Total MIPS**: 4,640,000
- **VMs**: 45 edge VMs + 20 regional VMs = 65 total

## Usage

### Compile

```bash
cd cloudsim
mvn clean compile -pl modules/cloudsim-examples -am
```

### Run Modes

#### 1. Full Simulation (All 3 Approaches)

```bash
mvn exec:java -pl modules/cloudsim-examples \
  -Dexec.mainClass="org.cloudbus.cloudsim.examples.healthwearables.HealthWearablesSimulation" \
  -Dexec.args="full"
```

Generates: `simulation.xlsx`

#### 2. Individual Approach

```bash
# Approach 1: Centralized
mvn exec:java -pl modules/cloudsim-examples \
  -Dexec.mainClass="org.cloudbus.cloudsim.examples.healthwearables.HealthWearablesSimulation" \
  -Dexec.args="approach1"

# Approach 2: Regional
mvn exec:java -pl modules/cloudsim-examples \
  -Dexec.mainClass="org.cloudbus.cloudsim.examples.healthwearables.HealthWearablesSimulation" \
  -Dexec.args="approach2"

# Approach 3: Edge-Cloud
mvn exec:java -pl modules/cloudsim-examples \
  -Dexec.mainClass="org.cloudbus.cloudsim.examples.healthwearables.HealthWearablesSimulation" \
  -Dexec.args="approach3"
```

Generates: `simulation_approach{1|2|3}.xlsx`

#### 3. Stress Test

```bash
mvn exec:java -pl modules/cloudsim-examples \
  -Dexec.mainClass="org.cloudbus.cloudsim.examples.healthwearables.HealthWearablesSimulation" \
  -Dexec.args="stress"
```

Tests Approach 1 with increasing load: 500, 1000, 2500, 5000, 7500, 10000 citizens

Generates: `stress_test.xlsx`

## Output Metrics

### Performance Metrics
- Average Response Time (ms)
- Min/Max Response Time (ms)
- P50/P95/P99 Latency (ms)
- Throughput (cloudlets/sec)
- Success Rate (%)

### Cost Analysis
- CPU Cost ($)
- Memory Cost ($)
- Storage Cost ($)
- Bandwidth Cost ($)
- **Total Cost ($)**

### Cloudlet Type Breakdown
- Normal Data (wearable uploads)
- Emergency (critical alerts)
- Doctor Query (read operations)
- Doctor Update (write operations)

### Excel Report Structure

The generated Excel file contains 4 sheets:

1. **Performance Metrics** - Latency, throughput, success rate comparison
2. **Cost Analysis** - Cost breakdown by component (CPU, RAM, storage, bandwidth)
3. **Cloudlet Type Breakdown** - Per-approach metrics for each cloudlet type
4. **Summary** - Configuration details and recommendations

## Modular Architecture Benefits

### 1. **Separation of Concerns**
- Configuration (SimulationConfig)
- Infrastructure (infrastructure/* factories)
- Workload (WorkloadFactory)
- Analysis (ResultsAnalyzer)
- Reporting (ExcelReportGenerator)

### 2. **Easy Maintenance**
- Each class has a single responsibility
- Changes to one component don't affect others
- Easy to unit test individual components

### 3. **Extensibility**
- Add new approaches by creating new infrastructure factories
- Add new metrics in ResultsAnalyzer
- Add new report types in ExcelReportGenerator
- Modify workload patterns in WorkloadFactory

### 4. **Reusability**
- Infrastructure factories can be used in other simulations
- WorkloadFactory can generate workloads for different scenarios
- ResultsAnalyzer can analyze any cloudlet list

## Example Output

```
========================================
Health Wearables Cloud Simulation
========================================
Mode: approach1
Citizens: 2500
Total Cloudlets: 12725
========================================

========================================
Running: Approach 1: Centralized Cloud
========================================
1/7 Initializing CloudSim...
2/7 Creating datacenters...
3/7 Creating broker...
4/7 Creating VMs...
5/7 Creating workload...
6/7 Running simulation...
7/7 Analyzing results...
✓ Completed - 12725/12725 cloudlets successful (100.00%)

========================================
        Approach 1: Centralized Cloud
========================================

--- Performance Metrics ---
Average Response Time: 10.74 ms
Min Response Time: 0.33 ms
Max Response Time: 34.93 ms
P50 Latency: 16.04 ms
P95 Latency: 20.18 ms
P99 Latency: 20.18 ms
Throughput: 0.00 cloudlets/sec
Success Rate: 100.00%

--- Cost Analysis ---
CPU Cost: $1.90
Memory Cost: $0.00
Storage Cost: $0.00
Bandwidth Cost: $0.00
Total Cost: $1.91
========================================

✓ Excel report generated: simulation_approach1.xlsx
```

## Customization

### Modify Workload

Edit `SimulationConfig.java`:

```java
public static int SIMULATION_CITIZENS = 5000;  // Increase citizens
public static int NORMAL_DATA_CLOUDLETS_PER_CITIZEN = 10;  // More uploads per citizen
public static double EMERGENCY_RATE = 0.02;  // 2% emergency rate
```

### Add New Infrastructure Approach

1. Create new factory in `infrastructure/` package
2. Implement `createDatacenters()` and `createVMs()` methods
3. Add case in `HealthWearablesSimulation.runApproach()`

### Modify Cost Model

Edit `ResultsAnalyzer.calculateCostMetrics()`:

```java
// CPU cost: $0.10 per hour per core (increased from $0.05)
cpuCost += (executionTime / 3600.0) * 0.10;
```

## Dependencies

- CloudSim 7.0.1
- Apache POI 5.2.5 (Excel generation)
- Java 21

## License

Part of CloudSim project. See parent README for licensing details.

## Author

IIT Jodhpur - Cloud Architecture Simulation Project

## Version History

- **v2.0** - Modularized architecture (current)
  - Split into 9 separate files
  - Added CLI support
  - Cost tracking
  - Comprehensive Excel reporting
  
- **v1.0** - Monolithic implementation
  - Single 1200+ line file
  - Basic functionality
