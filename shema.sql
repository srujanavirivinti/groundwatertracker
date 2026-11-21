-- Database Initialization Script for MySQL / PostgreSQL

-- 1. Create Base Tables
CREATE TABLE meters (
    meter_id VARCHAR(50) PRIMARY KEY,
    zone_name VARCHAR(100) NOT NULL,
    meter_type VARCHAR(20) NOT NULL CHECK (meter_type IN ('RESIDENTIAL', 'AGRICULTURAL', 'INDUSTRIAL')),
    baseline_limit DOUBLE PRECISION NOT NULL
);

CREATE TABLE meter_readings (
    reading_id SERIAL PRIMARY KEY,
    meter_id VARCHAR(50) REFERENCES meters(meter_id),
    extraction_volume DOUBLE PRECISION NOT NULL,
    reading_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- Temporal Constraint: Prevents duplicate readings for the same meter at the exact same timestamp
    CONSTRAINT uq_meter_timestamp UNIQUE (meter_id, reading_timestamp)
);

CREATE TABLE alert_logs (
    alert_id SERIAL PRIMARY KEY,
    meter_id VARCHAR(50) REFERENCES meters(meter_id),
    extraction_volume DOUBLE PRECISION NOT NULL,
    alert_message VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Aggregate View: Daily Rollup View
CREATE VIEW daily_community_rollup AS
SELECT 
    m.zone_name,
    DATE(mr.reading_timestamp) AS extraction_date,
    SUM(mr.extraction_volume) AS total_daily_extraction_kl,
    AVG(mr.extraction_volume) AS avg_reading_extraction_kl,
    COUNT(mr.reading_id) AS total_readings
FROM meter_readings mr
JOIN meters m ON mr.meter_id = m.meter_id
GROUP BY m.zone_name, DATE(mr.reading_timestamp);

-- 3. Database Trigger: Over-Extraction Alert Trigger (PostgreSQL Syntax)
CREATE OR REPLACE FUNCTION check_extraction_limit()
RETURNS TRIGGER AS $$
BEGIN
    -- Triggers an alert if a single reading exceeds 90.0 kL threshold
    IF NEW.extraction_volume > 90.0 THEN
        INSERT INTO alert_logs (meter_id, extraction_volume, alert_message)
        VALUES (NEW.meter_id, NEW.extraction_volume, 'CRITICAL: Single extraction exceeded safety cap of 90 kL');
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_after_extraction_insert
AFTER INSERT ON meter_readings
FOR EACH ROW
EXECUTE FUNCTION check_extraction_limit();