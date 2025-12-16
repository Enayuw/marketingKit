# Deployment Guide

This document provides detailed instructions on deploying the MK Data Ingestion project, including environment preparation, table structure creation, Kafka consumption job configuration, and more.

## Environment Requirements

### 1. Doris Environment
- Doris cluster deployed and running normally
- Permission to create tables and Routine Load jobs
- Network access to Kafka cluster

### 2. Kafka Environment
- Kafka cluster address: 10.100.123.40/41/42:9092
- Topic: marketing-sys-track already created
- Data format is JSON

### 3. Network Requirements
- Doris cluster can access Kafka cluster
- Firewall allows relevant port communication

## Deployment Steps

### Step 1: Environment Check

1. **Check Doris Connection**
```sql
-- Connect to Doris database
-- Check current database
SELECT DATABASE();

-- Check user permissions
SHOW GRANTS;
```

2. **Check Kafka Connection**
```bash
# Test connection using kafka-console-consumer
kafka-console-consumer.sh --bootstrap-server 10.100.123.40:9092,10.100.123.41:9092,10.100.123.42:9092 --topic marketing-sys-track --from-beginning
```

### Step 2: Create Table Structure

1. **Execute Table Creation Script**
```sql
-- Execute in Doris database
SOURCE sql/01-create-table.sql;
```

2. **Verify Table Creation**
```sql
-- Check if table was created successfully
SHOW TABLES LIKE 'mk_indicator';

-- View table structure
DESC mk_indicator;

-- View partition information
SHOW PARTITIONS FROM mk_indicator;
```

### Step 3: Create Kafka Consumption Job

1. **Check Kafka Topic Partition Count**
```bash
# Use kafka-topics command to check partition count
kafka-topics.sh --bootstrap-server 10.100.123.40:9092 --describe --topic marketing-sys-track
```

2. **Execute Routine Load Creation Script**
```sql
-- Execute in Doris database
SOURCE sql/02-create-routine-load.sql;
```

3. **If Partition Count Error Occurs, Use Alternative Configuration**
```sql
-- If main script fails, use alternative configuration
SOURCE sql/02-create-routine-load-alternative.sql;
```

4. **Verify Job Creation**
```sql
-- View all Routine Load jobs
SHOW ROUTINE LOAD;

-- View specific job details
SHOW ROUTINE LOAD FOR mk_indicator_load;
```

### Step 4: Verify Data Consumption

1. **Check Job Status**
```sql
-- View job status, ensure status is RUNNING
SHOW ROUTINE LOAD FOR mk_indicator_load;
```

2. **Check Data Write**
```sql
-- Wait a few minutes and check if data has been written
SELECT COUNT(*) FROM mk_indicator;

-- View recent data
SELECT * FROM mk_indicator ORDER BY execution_time DESC LIMIT 10;
```

## Configuration Details

### 1. Table Structure Configuration

**Partitioning Strategy**:
- Monthly partitions for easy data management and query optimization
- Automatically calculate partition date based on execution_time

**Index Configuration**:
- Indexes created for main query fields
- Includes trace_id, batch_id, execution_time, etc.

**Storage Configuration**:
- Uses LZ4 compression to save storage space
- 10 buckets to improve query performance

### 2. Routine Load Configuration

**Concurrency Configuration**:
- `desired_concurrent_number`: 3 concurrent tasks
- Can be adjusted based on data volume

**Batch Configuration**:
- `max_batch_rows`: 300,000 rows
- `max_batch_size`: 200MB
- `max_batch_interval`: 20 seconds

**Data Format**:
- JSON format, supports nested arrays
- Automatically parses JSON fields to database fields

## Troubleshooting

### 1. Job Startup Failure

**Check Kafka Connection**:
```sql
-- View job error information
SHOW ROUTINE LOAD TASK WHERE JobName = 'mk_indicator_load';
```

**Common Issues**:
- Incorrect Kafka address
- Network unreachable
- Topic does not exist
- Insufficient permissions
- **Partition count mismatch**: `Partitions number should be equals to offsets number`

**Partition Count Issue Solutions**:
```bash
# 1. Check actual partition count of Kafka topic
kafka-topics.sh --bootstrap-server 10.100.123.40:9092 --describe --topic marketing-sys-track

# 2. Adjust configuration based on actual partition count
# If topic has 8 partitions, use:
# "kafka_partitions" = "0,1,2,3,4,5,6,7"
# "kafka_offsets" = "0,0,0,0,0,0,0,0"

# 3. Or use auto-discovery partition configuration (recommended)
# Remove kafka_partitions and kafka_offsets configuration
```

### 2. Data Write Failure

**Check Data Format**:
```sql
-- View error data statistics
SELECT COUNT(*) FROM mk_indicator WHERE execution_time IS NULL;
```

**Common Issues**:
- Incorrect JSON format
- Field mapping errors
- Data type mismatch

### 3. Performance Issues

**Adjust Concurrency**:
```sql
-- Stop job
STOP ROUTINE LOAD FOR mk_indicator_load;

-- Recreate after modifying configuration
-- Adjust desired_concurrent_number parameter
```

## Maintenance Operations

### 1. Add New Partition

```sql
-- Add partition for next month
ALTER TABLE mk_indicator ADD PARTITION p202501 VALUES [('2025-01-01'), ('2025-02-01'));
```

### 2. Restart Job

```sql
-- Stop job
STOP ROUTINE LOAD FOR mk_indicator_load;

-- Recreate job
SOURCE sql/02-create-routine-load.sql;
```

### 3. Clean Data

```sql
-- Clean data before specified date (use with caution)
DELETE FROM mk_indicator WHERE execution_time < '2024-01-01 00:00:00';
```

## Monitoring Recommendations

1. **Setup Alerts**:
   - Job status anomaly alerts
   - Data latency alerts
   - Error rate alerts

2. **Regular Checks**:
   - Daily check job status
   - Weekly check data quality
   - Monthly check storage usage

3. **Performance Monitoring**:
   - Monitor consumption latency
   - Monitor write performance
   - Monitor storage growth

## Important Notes

1. **Data Consistency**: Ensure data format in Kafka matches configuration
2. **Partition Management**: Regularly add new partitions to avoid data write failures
3. **Performance Tuning**: Adjust concurrency and batch size based on actual data volume
4. **Backup Strategy**: Although data is permanently retained, regular backups are recommended
5. **Monitoring Alerts**: Setup comprehensive monitoring and alert mechanisms
