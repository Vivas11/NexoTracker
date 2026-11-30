-- Profile: last synchronization with the Riot API and lookup by Riot ID.
ALTER TABLE summoner ADD COLUMN last_updated_at BIGINT;
CREATE INDEX idx_summoner_riot_id ON summoner (server, name, tag);

-- Ranked standing per queue (league-v4).
CREATE TABLE league_entry (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    puuid         VARCHAR(255) NOT NULL,
    queue_type    VARCHAR(32)  NOT NULL,
    tier          VARCHAR(16),
    division      VARCHAR(4),
    league_points INT,
    wins          INT,
    losses        INT,
    hot_streak    BOOLEAN,
    CONSTRAINT pk_league_entry PRIMARY KEY (id),
    CONSTRAINT uk_league_entry_puuid_queue UNIQUE (puuid, queue_type),
    CONSTRAINT fk_league_entry_summoner FOREIGN KEY (puuid) REFERENCES summoner (puuid) ON DELETE CASCADE
);

-- Champion masteries (champion-mastery-v4).
CREATE TABLE champion_mastery (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    puuid           VARCHAR(255) NOT NULL,
    champion_id     INT          NOT NULL,
    champion_level  INT,
    champion_points INT,
    last_play_time  BIGINT,
    CONSTRAINT pk_champion_mastery PRIMARY KEY (id),
    CONSTRAINT uk_champion_mastery_puuid_champion UNIQUE (puuid, champion_id),
    CONSTRAINT fk_champion_mastery_summoner FOREIGN KEY (puuid) REFERENCES summoner (puuid) ON DELETE CASCADE
);

-- Matches (match-v5). Stored once: finished matches never change.
CREATE TABLE lol_match (
    match_id      VARCHAR(32) NOT NULL,
    platform_id   VARCHAR(8)  NOT NULL,
    queue_id      INT,
    game_mode     VARCHAR(32),
    game_version  VARCHAR(32),
    game_creation BIGINT,
    game_duration INT,
    map_id        INT,
    remake        BOOLEAN     NOT NULL,
    CONSTRAINT pk_lol_match PRIMARY KEY (match_id)
);

CREATE TABLE match_team (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    match_id        VARCHAR(32) NOT NULL,
    team_id         INT         NOT NULL,
    win             BOOLEAN     NOT NULL,
    champion_kills  INT,
    baron_kills     INT,
    dragon_kills    INT,
    tower_kills     INT,
    inhibitor_kills INT,
    CONSTRAINT pk_match_team PRIMARY KEY (id),
    CONSTRAINT uk_match_team UNIQUE (match_id, team_id),
    CONSTRAINT fk_match_team_match FOREIGN KEY (match_id) REFERENCES lol_match (match_id) ON DELETE CASCADE
);

-- One row per player. puuid has no foreign key: most participants are not tracked summoners.
CREATE TABLE match_participant (
    id                     BIGINT       NOT NULL AUTO_INCREMENT,
    match_id               VARCHAR(32)  NOT NULL,
    participant_id         INT          NOT NULL,
    puuid                  VARCHAR(255) NOT NULL,
    riot_id_game_name      VARCHAR(64),
    riot_id_tagline        VARCHAR(32),
    team_id                INT          NOT NULL,
    champion_id            INT,
    champion_name          VARCHAR(64),
    champ_level            INT,
    team_position          VARCHAR(16),
    win                    BOOLEAN      NOT NULL,
    kills                  INT,
    deaths                 INT,
    assists                INT,
    total_minions_killed   INT,
    neutral_minions_killed INT,
    gold_earned            INT,
    damage_to_champions    INT,
    damage_taken           INT,
    vision_score           INT,
    item0                  INT,
    item1                  INT,
    item2                  INT,
    item3                  INT,
    item4                  INT,
    item5                  INT,
    item6                  INT,
    summoner1_id           INT,
    summoner2_id           INT,
    keystone               INT,
    primary_style          INT,
    sub_style              INT,
    CONSTRAINT pk_match_participant PRIMARY KEY (id),
    CONSTRAINT uk_match_participant UNIQUE (match_id, participant_id),
    CONSTRAINT fk_match_participant_match FOREIGN KEY (match_id) REFERENCES lol_match (match_id) ON DELETE CASCADE
);

CREATE INDEX idx_match_participant_puuid ON match_participant (puuid);
