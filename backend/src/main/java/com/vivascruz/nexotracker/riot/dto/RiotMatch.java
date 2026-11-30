package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * Subset of match-v5 {@code /lol/match/v5/matches/{matchId}} used by NexoTracker. Unknown fields are ignored,
 * so new Riot fields never break deserialization.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotMatch(Metadata metadata, Info info) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Metadata(String matchId) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Info(
            String platformId,
            Integer queueId,
            String gameMode,
            String gameVersion,
            Long gameCreation,
            Long gameDuration,
            Integer mapId,
            List<Participant> participants,
            List<Team> teams) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Participant(
            Integer participantId,
            String puuid,
            String riotIdGameName,
            String riotIdTagline,
            Integer teamId,
            Integer championId,
            String championName,
            Integer champLevel,
            String teamPosition,
            Boolean win,
            Boolean gameEndedInEarlySurrender,
            Integer kills,
            Integer deaths,
            Integer assists,
            Integer totalMinionsKilled,
            Integer neutralMinionsKilled,
            Integer goldEarned,
            Integer totalDamageDealtToChampions,
            Integer totalDamageTaken,
            Integer visionScore,
            Integer item0,
            Integer item1,
            Integer item2,
            Integer item3,
            Integer item4,
            Integer item5,
            Integer item6,
            Integer summoner1Id,
            Integer summoner2Id,
            Perks perks) {}

    /** Rune pages: {@code styles[0]} is the primary tree (its first selection is the keystone), {@code styles[1]} the secondary. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Perks(List<PerkStyle> styles) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PerkStyle(Integer style, List<PerkSelection> selections) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PerkSelection(Integer perk) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Team(Integer teamId, Boolean win, Objectives objectives) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Objectives(
            Objective baron, Objective champion, Objective dragon, Objective inhibitor, Objective tower) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Objective(Boolean first, Integer kills) {}
}
