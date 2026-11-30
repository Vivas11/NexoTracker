-- Champion statistics filter participants by champion.
CREATE INDEX idx_match_participant_champion ON match_participant (champion_name);
