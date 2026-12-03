-- Supports the scheduled lookup of active campaigns whose end time has elapsed.
CREATE INDEX idx_campaign_status_end_time
    ON campaign (status, end_time, is_deleted);
