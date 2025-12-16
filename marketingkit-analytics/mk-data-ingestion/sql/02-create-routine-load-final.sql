-- =============================================
-- Create Kafka consumption job (Routine Load)
-- Consume indicator data from Kafka and write to mk_indicator table
-- 
-- Features:
-- - Extracts pod_name from message field using regex
-- - Extracts cluster_env from tags array first element
-- - Extracts hostname from host.name
-- - Parses all indicator JSON fields from TRACKING_INDICATOR
-- - Converts time fields to DATETIME format
-- - Removes quotes from JSON extracted values
-- 
-- Note: This script uses Doris-specific syntax
-- Editor warnings can be ignored as they are based on standard SQL
-- =============================================

-- Stop existing job with the same name (if exists)
STOP ROUTINE LOAD FOR mk_indicator_load;

-- Create Routine Load job
CREATE ROUTINE LOAD mk_indicator_load ON mk_indicator
COLUMNS(
    -- Map JSON fields to temporary column names
    message,
    host_name,
    tags_0,
    -- Extract pod_name from message field using regex
    pod_name = REGEXP_EXTRACT(message, '\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} \\[([^\\]]+)\\]', 1),
    -- Extract cluster_env from tags array first element
    cluster_env = tags_0,
    -- Extract hostname from host.name
    hostname = host_name,
    -- Extract raw indicator JSON from message field
    raw_indicator_json = REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1),
    -- Parse indicator JSON fields (using JSON_UNQUOTE to remove quotes)
    trace_id = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.traceId')),
    batch_id = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.batchId')),
    node_type = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.nodeType')),
    node_code = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.nodeCode')),
    data_flow = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.dataFlow')),
    api_code = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.apiCode')),
    execution_time = STR_TO_DATE(JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.executionTime')), '%Y-%m-%d %H:%i:%s.%f'),
    indicator_type = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.indicatorType')),
    remarks = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.remarks')),
    create_time = STR_TO_DATE(JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.createTime')), '%Y-%m-%d %H:%i:%s.%f'),
    update_time = STR_TO_DATE(JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.updateTime')), '%Y-%m-%d %H:%i:%s.%f'),
    content = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.content')),
    is_collect = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.isCollect')),
    data_source = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.dataSource')),
    data_condition = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.dataCondition')),
    magnitude = JSON_UNQUOTE(JSON_EXTRACT(REGEXP_EXTRACT(message, 'TRACKING_INDICATOR:\\s*(.+)$', 1), '$.magnitude')),
    -- Datacenter field: distinguish data centers by Kafka cluster
    -- Note: This value should be set based on the Kafka cluster location
    -- Create separate Routine Load jobs for different data centers with different datacenter values
    -- Example: "dc_beijing", "dc_shanghai", etc.
    datacenter = "default_dc"
)
PROPERTIES (
    "desired_concurrent_number" = "1",
    "max_batch_interval" = "30",
    "max_batch_rows" = "200000",
    "max_batch_size" = "104857600",
    "strict_mode" = "false",
    "format" = "json",
    "jsonpaths" = "[\"$.message\", \"$.host.name\", \"$.tags[0]\"]",
    "strip_outer_array" = "false",
    "max_error_number" = "1000",
    "max_filter_ratio" = "0.8"
)
FROM KAFKA (
    "kafka_broker_list" = "10.100.123.40:9092,10.100.123.41:9092,10.100.123.42:9092",
    "kafka_topic" = "marketing-sys-track",
    "property.group.id" = "mk_indicator_consumer_group",
    "property.client.id" = "mk_indicator_client",
    "property.security.protocol" = "PLAINTEXT"
);

-- Check job status
SHOW ROUTINE LOAD FOR mk_indicator_load;
