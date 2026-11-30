CREATE TABLE summoner (
    puuid           VARCHAR(255) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    tag             VARCHAR(255) NOT NULL,
    server          VARCHAR(255) NOT NULL,
    profile_icon_id INT,
    revision_date   BIGINT,
    summoner_level  BIGINT,
    CONSTRAINT pk_summoner PRIMARY KEY (puuid)
);
