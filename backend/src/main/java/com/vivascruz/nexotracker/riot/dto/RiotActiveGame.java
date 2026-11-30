package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** spectator-v5 {@code /lol/spectator/v5/active-games/by-summoner/{encryptedPUUID}} (Riot types: longs). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotActiveGame(
        Long gameId,
        Long mapId,
        String gameMode,
        Long gameQueueConfigId,
        Long gameStartTime,
        Long gameLength,
        String platformId,
        List<Participant> participants,
        List<BannedChampion> bannedChampions) {

    /** {@code riotId} is {@code gameName#tagLine}. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Participant(
            String puuid,
            String riotId,
            Long teamId,
            Long championId,
            Long spell1Id,
            Long spell2Id,
            Boolean bot,
            Perks perks) {}

    /** {@code perkIds[0]} is the keystone. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Perks(List<Long> perkIds, Long perkStyle, Long perkSubStyle) {}

    /** {@code championId} is -1 when the pick turn had no ban. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BannedChampion(Long championId, Long teamId, Integer pickTurn) {}
}
