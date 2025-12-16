# Monitoring Guide

This document provides detailed instructions on monitoring the operational status of the MK Data Ingestion project, including job monitoring, data quality monitoring, performance monitoring, and more.

## Monitoring Overview

### Monitoring Dimensions
1. **Job Status Monitoring**: Routine Load job operational status
2. **Data Quality Monitoring**: Data completeness and accuracy
3. **Performance Monitoring**: Consumption latency and write performance
4. **Resource Monitoring**: Storage usage and network traffic

### Monitoring Frequency
- **Real-time Monitoring**: Job status, error rate
- **Hourly Monitoring**: Data latency, write volume
- **Daily Monitoring**: Data quality, storage growth
- **Weekly Monitoring**: Performance trends, anomaly analysis

## Job Status Monitoring

### 1. View Job Status

```sql
-- View all Routine Load jobs
SHOW ROUTINE LOAD;

-- View specific job details
SHOW ROUTINE LOAD FOR mk_indicator_load;
```

**Key Metrics**:
- `State`: Job status (RUNNING, PAUSED, STOPPED)
- `Progress`: Consumption progress
- `Lag`: Consumption lag
- `ErrorLogUrls`: Error log links

### 2. View Job Task Details

```sql
-- View job task details
SHOW ROUTINE LOAD TASK WHERE JobName = 'mk_indicator_load';
```

**Key Metrics**:
- `TaskId`: Task ID
- `DataSourceProperties`: Data source properties
- `State`: Task status
- `ErrorLogUrls`: Error logs

### 3. Job Status Alerts

**Normal Status**: `State = RUNNING`
**Abnormal Status**: `State = PAUSED` or `State = STOPPED`

**Alert Rules**:
```sql
-- Check if job is abnormal
SELECT 
    JobName,
    State,
    ErrorLogUrls
FROM information_schema.routine_load_jobs 
WHERE JobName = 'mk_indicator_load' 
  AND State != 'RUNNING';
```

## Data Quality Monitoring

### 1. Data Volume Monitoring

```sql
-- Daily data volume statistics
SELECT 
    DATE(execution_time) as date,
    COUNT(*) as total_records,
    COUNT(DISTINCT trace_id) as unique_traces,
    COUNT(DISTINCT api_code) as unique_apis
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
GROUP BY DATE(execution_time)
ORDER BY date DESC;
```

### 2. Data Completeness Monitoring

```sql
-- Check required field completeness
SELECT 
    COUNT(*) as total_records,
    COUNT(trace_id) as trace_id_count,
    COUNT(execution_time) as execution_time_count,
    COUNT(indicator_type) as indicator_type_count,
    COUNT(*) - COUNT(trace_id) as missing_trace_id,
    COUNT(*) - COUNT(execution_time) as missing_execution_time,
    COUNT(*) - COUNT(indicator_type) as missing_indicator_type
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), INTERVAL 1 DAY);
```

### 3. Data Latency Monitoring

```sql
-- Check data latency
SELECT 
    pod_name,
    cluster_env,
    MAX(execution_time) as latest_execution_time,
    TIMESTAMPDIFF(MINUTE, MAX(execution_time), NOW()) as delay_minutes
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
GROUP BY pod_name, cluster_env
ORDER BY delay_minutes DESC;
```

### 4. Error Data Monitoring

```sql
-- Check error data
SELECT 
    DATE(create_time) as date,
    COUNT(*) as error_count
FROM mk_indicator 
WHERE execution_time IS NULL 
   OR execution_time = '0000-00-00 00:00:00'
   OR trace_id IS NULL
GROUP BY DATE(create_time)
ORDER BY date DESC;
```

## Performance Monitoring

### 1. Consumption Performance Monitoring

```sql
-- View consumption performance statistics
SELECT 
    DATE(execution_time) as date,
    HOUR(execution_time) as hour,
    COUNT(*) as records_per_hour,
    COUNT(*) / 3600 as records_per_second
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
GROUP BY DATE(execution_time), HOUR(execution_time)
ORDER BY date DESC, hour DESC;
```

### 2. Write Performance Monitoring

```sql
-- View write performance trends
SELECT 
    DATE(create_time) as date,
    COUNT(*) as daily_records,
    MIN(create_time) as first_record,
    MAX(create_time) as last_record,
    TIMESTAMPDIFF(SECOND, MIN(create_time), MAX(create_time)) as duration_seconds
FROM mk_indicator 
WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
GROUP BY DATE(create_time)
ORDER BY date DESC;
```

### 3. Partition Performance Monitoring

```sql
-- View partition data distribution
SELECT 
    partition_date,
    COUNT(*) as record_count,
    MIN(execution_time) as min_time,
    MAX(execution_time) as max_time,
    COUNT(*) / DATEDIFF(MAX(execution_time), MIN(execution_time)) as records_per_day
FROM mk_indicator 
WHERE partition_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
GROUP BY partition_date
ORDER BY partition_date DESC;
```

## Resource Monitoring

### 1. Storage Usage Monitoring

```sql
-- View table size
SELECT 
    TABLE_NAME,
    TABLE_ROWS,
    DATA_LENGTH,
    INDEX_LENGTH,
    (DATA_LENGTH + INDEX_LENGTH) as TOTAL_SIZE,
    ROUND((DATA_LENGTH + INDEX_LENGTH) / 1024 / 1024 / 1024, 2) as SIZE_GB
FROM information_schema.TABLES 
WHERE TABLE_NAME = 'mk_indicator';
```

### 2. Partition Storage Monitoring

```sql
-- View partition sizes
SELECT 
    PARTITION_NAME,
    TABLE_ROWS,
    DATA_LENGTH,
    INDEX_LENGTH,
    ROUND((DATA_LENGTH + INDEX_LENGTH) / 1024 / 1024, 2) as SIZE_MB
FROM information_schema.PARTITIONS 
WHERE TABLE_NAME = 'mk_indicator' 
  AND PARTITION_NAME IS NOT NULL
ORDER BY PARTITION_NAME DESC;
```

## Business Monitoring

### 1. API Call Statistics

```sql
-- Top API call statistics
SELECT 
    api_code,
    COUNT(*) as call_count,
    COUNT(DISTINCT trace_id) as unique_traces,
    AVG(CASE WHEN magnitude IS NOT NULL THEN magnitude ELSE 0 END) as avg_magnitude
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), INTERVAL 1 DAY)
  AND api_code IS NOT NULL
GROUP BY api_code
ORDER BY call_count DESC
LIMIT 20;
```

### 2. Indicator Type Distribution

```sql
-- Indicator type distribution statistics
SELECT 
    indicator_type,
    COUNT(*) as count,
    COUNT(DISTINCT trace_id) as unique_traces,
    MIN(execution_time) as earliest_time,
    MAX(execution_time) as latest_time
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), INTERVAL 1 DAY)
GROUP BY indicator_type
ORDER BY count DESC;
```

### 3. Environment Distribution Statistics

```sql
-- Environment distribution statistics
SELECT 
    cluster_env,
    datacenter,
    COUNT(*) as count,
    COUNT(DISTINCT pod_name) as unique_pods,
    COUNT(DISTINCT api_code) as unique_apis
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), INTERVAL 1 DAY)
GROUP BY cluster_env, datacenter
ORDER BY count DESC;
```

## Alert Configuration

### 1. Job Status Alerts

**Alert Condition**: Job status is not RUNNING
**Alert Level**: Critical
**Check Frequency**: Every 5 minutes

### 2. Data Latency Alerts

**Alert Condition**: Data latency exceeds 30 minutes
**Alert Level**: Warning
**Check Frequency**: Every 10 minutes

### 3. Error Rate Alerts

**Alert Condition**: Error rate exceeds 5%
**Alert Level**: Warning
**Check Frequency**: Every 15 minutes

### 4. Storage Usage Alerts

**Alert Condition**: Storage usage exceeds 80%
**Alert Level**: Warning
**Check Frequency**: Hourly

## Monitoring Scripts

### 1. Daily Monitoring Script

```bash
#!/bin/bash
# Daily monitoring script

echo "=== MK Data Ingestion Monitoring Report ==="
echo "Time: $(date)"
echo ""

# Check job status
echo "1. Job Status Check:"
mysql -h doris_host -u username -p -e "SHOW ROUTINE LOAD FOR mk_indicator_load;"

# Check data volume
echo "2. Data Volume Check:"
mysql -h doris_host -u username -p -e "SELECT COUNT(*) as total_records FROM mk_indicator WHERE execution_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR);"

# Check error data
echo "3. Error Data Check:"
mysql -h doris_host -u username -p -e "SELECT COUNT(*) as error_count FROM mk_indicator WHERE execution_time IS NULL AND create_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR);"
```

### 2. Performance Monitoring Script

```bash
#!/bin/bash
# Performance monitoring script

echo "=== Performance Monitoring Report ==="
echo "Time: $(date)"
echo ""

# Consumption performance
echo "1. Consumption Performance:"
mysql -h doris_host -u username -p -e "SELECT COUNT(*) as records_last_hour FROM mk_indicator WHERE execution_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR);"

# Storage usage
echo "2. Storage Usage:"
mysql -h doris_host -u username -p -e "SELECT ROUND((DATA_LENGTH + INDEX_LENGTH) / 1024 / 1024 / 1024, 2) as SIZE_GB FROM information_schema.TABLES WHERE TABLE_NAME = 'mk_indicator';"
```

## Troubleshooting

### 1. Job Exception Handling

```sql
-- View error logs
SHOW ROUTINE LOAD TASK WHERE JobName = 'mk_indicator_load';

-- Restart job
STOP ROUTINE LOAD FOR mk_indicator_load;
-- Recreate job
SOURCE sql/02-create-routine-load.sql;
```

### 2. Data Quality Issue Handling

```sql
-- View error data details
SELECT * FROM mk_indicator 
WHERE execution_time IS NULL 
   OR trace_id IS NULL 
   OR indicator_type IS NULL
LIMIT 100;

-- Clean error data
DELETE FROM mk_indicator 
WHERE execution_time IS NULL 
   OR trace_id IS NULL 
   OR indicator_type IS NULL;
```

### 3. Performance Issue Handling

```sql
-- Adjust concurrency
STOP ROUTINE LOAD FOR mk_indicator_load;
-- Recreate after modifying configuration
-- Increase desired_concurrent_number parameter
```

## Monitoring Best Practices

1. **Set Reasonable Alert Thresholds**: Avoid alerts being too frequent or missing important issues
2. **Regularly Analyze Monitoring Data**: Identify performance trends and potential problems
3. **Build Monitoring Dashboard**: Visualize monitoring data for quick issue discovery
4. **Regularly Backup Monitoring Data**: Save historical monitoring data for analysis
5. **Establish Troubleshooting Procedures**: Standardize troubleshooting steps to improve efficiency
