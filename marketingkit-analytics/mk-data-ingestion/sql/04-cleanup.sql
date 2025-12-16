-- =============================================
-- Cleanup scripts
-- Used to stop jobs, clean data and other operations
-- =============================================

-- 1. Stop Routine Load job
STOP ROUTINE LOAD FOR mk_indicator_load;

-- 2. Drop Routine Load job (use with caution)
-- DROP ROUTINE LOAD mk_indicator_load;

-- 3. Check job status to confirm if it has been stopped
SHOW ROUTINE LOAD;

-- 4. Clean data before specified date (use with caution, usually not needed with permanent retention policy)
-- DELETE FROM mk_indicator WHERE execution_time < '2024-01-01 00:00:00';

-- 5. Clean specified partition (use with caution)
-- ALTER TABLE mk_indicator DROP PARTITION p202510;

-- 6. Check table size and partition information
SELECT 
    TABLE_NAME,
    TABLE_ROWS,
    DATA_LENGTH,
    INDEX_LENGTH,
    (DATA_LENGTH + INDEX_LENGTH) as TOTAL_SIZE
FROM information_schema.TABLES 
WHERE TABLE_NAME = 'mk_indicator';

-- 7. Check partition size
SELECT 
    PARTITION_NAME,
    TABLE_ROWS,
    DATA_LENGTH,
    INDEX_LENGTH
FROM information_schema.PARTITIONS 
WHERE TABLE_NAME = 'mk_indicator' 
  AND PARTITION_NAME IS NOT NULL
ORDER BY PARTITION_NAME DESC;

-- 8. Rebuild indexes (if needed)
-- ALTER TABLE mk_indicator REBUILD INDEX idx_trace_id;
-- ALTER TABLE mk_indicator REBUILD INDEX idx_batch_id;
-- ALTER TABLE mk_indicator REBUILD INDEX idx_execution_time;

-- 9. Analyze table statistics
ANALYZE TABLE mk_indicator;

-- 10. Check table structure
DESC mk_indicator;
