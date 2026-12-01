-- Highest ranked standing NexoTracker has seen for a summoner in each queue. Riot only exposes the current
-- standing, so the peak is recorded at every synchronization; league_entry is rewritten each time, this is not.
CREATE TABLE league_peak (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    puuid         VARCHAR(255) NOT NULL,
    queue_type    VARCHAR(32)  NOT NULL,
    tier          VARCHAR(16)  NOT NULL,
    division      VARCHAR(4),
    league_points INT          NOT NULL,
    reached_at    BIGINT       NOT NULL,
    CONSTRAINT pk_league_peak PRIMARY KEY (id),
    CONSTRAINT uk_league_peak_puuid_queue UNIQUE (puuid, queue_type),
    CONSTRAINT fk_league_peak_summoner FOREIGN KEY (puuid) REFERENCES summoner (puuid) ON DELETE CASCADE
);

-- Profiles tracked before this table existed start with their stored standing as peak.
INSERT INTO league_peak (puuid, queue_type, tier, division, league_points, reached_at)
SELECT e.puuid, e.queue_type, e.tier, e.division, COALESCE(e.league_points, 0), COALESCE(s.last_updated_at, 0)
FROM league_entry e
JOIN summoner s ON s.puuid = e.puuid
WHERE e.tier IS NOT NULL;
