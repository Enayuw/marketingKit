-- =============================================
-- Create mk_indicator table structure
-- Used to store indicator data consumed from Kafka
-- 
-- Features:
-- - Dynamic partitioning by create_time (monthly)
-- - Auto-creates partitions from 2025-10 onwards
-- - Keeps 12 months of historical data
-- - Creates 3 months of future partitions
-- 
-- Note: This script uses Doris-specific syntax
-- Editor warnings can be ignored as they are based on standard SQL
-- =============================================

-- Create database (if not exists)
-- CREATE DATABASE IF NOT EXISTS marketing_analytics;

-- Use database
-- USE marketing_analytics;

-- Create mk_indicator table
CREATE TABLE IF NOT EXISTS mk_indicator (
    -- Base indicator fields (BaseIndicator) - Key columns must be ordered prefix
    trace_id VARCHAR(128) COMMENT 'Trace ID',
    create_time DATETIME COMMENT 'Create time',
    batch_id VARCHAR(128) COMMENT 'Batch ID',
    node_type VARCHAR(64) COMMENT 'Node type (API, JOB, RabbitMQ, RocketMQ)',
    node_code VARCHAR(256) COMMENT 'Node code (class name.method name)',
    data_flow VARCHAR(32) COMMENT 'Data flow direction (IN, OUT)',
    api_code VARCHAR(128) COMMENT 'API code (customer identifier)',
    execution_time DATETIME COMMENT 'Execution time',
    indicator_type VARCHAR(64) COMMENT 'Indicator type (DETAILED_LOG, DETAILED_BUSINESS, TRACKING_POINT)',
    remarks TEXT COMMENT 'Remarks',
    update_time DATETIME COMMENT 'Update time',
    
    -- Detailed log indicator fields (DetailedLogIndicator)
    content TEXT COMMENT 'Log content',
    is_collect BOOLEAN COMMENT 'Is collect (single or batch)',
    
    -- Detailed business indicator fields (DetailedBusinessIndicator)
    data_source VARCHAR(256) COMMENT 'Data source',
    data_condition TEXT COMMENT 'Data condition',
    
    -- Tracking point indicator fields (TrackingPointIndicator)
    magnitude BIGINT COMMENT 'Business data magnitude/quantity',
    
    -- Environment information fields
    pod_name VARCHAR(256) COMMENT 'Pod name',
    cluster_env VARCHAR(64) COMMENT 'Cluster environment (dev/test/prod)',
    datacenter VARCHAR(128) COMMENT 'Datacenter information',
    
    -- Additional fields from Kafka message
    hostname VARCHAR(256) COMMENT 'Host name from host.name',
    raw_indicator_json TEXT COMMENT 'Raw indicator JSON data from TRACKING_INDICATOR'
) 
UNIQUE KEY(trace_id, create_time)
COMMENT 'Marketing toolkit indicator data table'
PARTITION BY RANGE(create_time) (
    PARTITION p202510 VALUES LESS THAN ('2025-11-01')
)
DISTRIBUTED BY HASH(trace_id) BUCKETS 10
PROPERTIES (
    -- pre replication allocation is 1
    -- prod replication allocation is 3
    "replication_allocation" = "tag.location.default: 1",
    "storage_format" = "V2",
    "compression" = "LZ4",
    "dynamic_partition.enable" = "true",
    "dynamic_partition.time_unit" = "MONTH",
    "dynamic_partition.start" = "-12",
    "dynamic_partition.end" = "3",
    "dynamic_partition.prefix" = "p",
    "dynamic_partition.buckets" = "10"
);

-- Note: Doris automatically handles primary key based on UNIQUE KEY
-- Using trace_id + create_time as unique identifier

-- Create indexes (Doris supports bitmap index for better performance)
CREATE INDEX idx_trace_id ON mk_indicator(trace_id) USING BITMAP;
CREATE INDEX idx_batch_id ON mk_indicator(batch_id) USING BITMAP;
CREATE INDEX idx_execution_time ON mk_indicator(execution_time) USING BITMAP;
CREATE INDEX idx_indicator_type ON mk_indicator(indicator_type) USING BITMAP;
CREATE INDEX idx_api_code ON mk_indicator(api_code) USING BITMAP;
CREATE INDEX idx_pod_name ON mk_indicator(pod_name) USING BITMAP;
CREATE INDEX idx_cluster_env ON mk_indicator(cluster_env) USING BITMAP;
