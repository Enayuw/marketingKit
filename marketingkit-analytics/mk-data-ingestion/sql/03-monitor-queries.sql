-- =============================================
-- Monitoring query scripts
-- Used to monitor Kafka consumption job status and data quality
-- =============================================

-- 1. Check all Routine Load job status
SHOW ROUTINE LOAD;

-- 2. Check specific job details
SHOW ROUTINE LOAD FOR mk_indicator_load;

-- 3. Check job error information
SHOW ROUTINE LOAD TASK WHERE JobName = 'mk_indicator_load';

-- 4. Check data volume statistics (by day)
SELECT 
    DATE(execution_time) as date,
    COUNT(*) as total_records,
    COUNT(DISTINCT trace_id) as unique_traces,
    COUNT(DISTINCT api_code) as unique_apis,
    COUNT(DISTINCT pod_name) as unique_pods
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), 7)
GROUP BY DATE(execution_time)
ORDER BY date DESC;

-- 5. Check data volume statistics (by indicator type)
SELECT 
    indicator_type,
    COUNT(*) as count,
    COUNT(DISTINCT trace_id) as unique_traces,
    MIN(execution_time) as earliest_time,
    MAX(execution_time) as latest_time
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), 1)
GROUP BY indicator_type
ORDER BY count DESC;

-- 6. Check data volume statistics (by environment)
SELECT 
    cluster_env,
    datacenter,
    COUNT(*) as count,
    COUNT(DISTINCT pod_name) as unique_pods
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), 1)
GROUP BY cluster_env, datacenter
ORDER BY count DESC;

-- 7. Check recent data delay situation
SELECT 
    pod_name,
    cluster_env,
    MAX(execution_time) as latest_execution_time,
    TIMESTAMPDIFF(MINUTE, MAX(execution_time), NOW()) as delay_minutes
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(NOW(), 1/24)
GROUP BY pod_name, cluster_env
ORDER BY delay_minutes DESC;

-- 8. Check error data statistics
SELECT 
    DATE(create_time) as date,
    COUNT(*) as error_count
FROM mk_indicator 
WHERE execution_time IS NULL OR execution_time = '0000-00-00 00:00:00'
GROUP BY DATE(create_time)
ORDER BY date DESC;

-- 9. Check partition data distribution
SELECT 
    DATE_FORMAT(create_time, '%Y-%m') as partition_month,
    COUNT(*) as record_count,
    MIN(execution_time) as min_time,
    MAX(execution_time) as max_time
FROM mk_indicator 
WHERE create_time >= DATE_SUB(CURDATE(), 30)
GROUP BY DATE_FORMAT(create_time, '%Y-%m')
ORDER BY partition_month DESC;

-- 10. Check Top API call statistics
SELECT 
    api_code,
    COUNT(*) as call_count,
    COUNT(DISTINCT trace_id) as unique_traces,
    AVG(CASE WHEN magnitude IS NOT NULL THEN magnitude ELSE 0 END) as avg_magnitude
FROM mk_indicator 
WHERE execution_time >= DATE_SUB(CURDATE(), 1)
  AND api_code IS NOT NULL
GROUP BY api_code
ORDER BY call_count DESC
LIMIT 20;

-- 11. Check Routine Load job status
SHOW ROUTINE LOAD FOR mk_indicator_load;

-- 12. Check recent data ingestion
SELECT 
    COUNT(*) as total_records_last_hour,
    COUNT(hostname) as hostname_count,
    COUNT(pod_name) as pod_name_count,
    COUNT(raw_indicator_json) as raw_json_count,
    MIN(create_time) as earliest_time,
    MAX(create_time) as latest_time
FROM mk_indicator 
WHERE create_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR);

-- 13. Check data parsing quality
SELECT 
    COUNT(*) as total_records,
    COUNT(CASE WHEN trace_id IS NOT NULL THEN 1 END) as parsed_trace_id,
    COUNT(CASE WHEN pod_name IS NOT NULL THEN 1 END) as parsed_pod_name,
    COUNT(CASE WHEN hostname IS NOT NULL THEN 1 END) as parsed_hostname,
    COUNT(CASE WHEN raw_indicator_json IS NOT NULL THEN 1 END) as parsed_raw_json,
    ROUND(COUNT(CASE WHEN trace_id IS NOT NULL THEN 1 END) * 100.0 / COUNT(*), 2) as trace_id_parse_rate,
    ROUND(COUNT(CASE WHEN pod_name IS NOT NULL THEN 1 END) * 100.0 / COUNT(*), 2) as pod_name_parse_rate
FROM mk_indicator 
WHERE create_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR);

-- 14. Check error data
SELECT 
    COUNT(*) as error_count,
    COUNT(CASE WHEN trace_id IS NULL THEN 1 END) as missing_trace_id,
    COUNT(CASE WHEN create_time IS NULL THEN 1 END) as missing_create_time,
    COUNT(CASE WHEN raw_indicator_json IS NULL THEN 1 END) as missing_raw_json
FROM mk_indicator 
WHERE create_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR);
