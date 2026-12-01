package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * champion-v3 {@code /lol/platform/v3/champion-rotations}.
 *
 * <p>Riot now answers {@code {"sr":[...],"newplayer":[...]}} without {@code maxNewPlayerLevel}; the
 * documented names ({@code freeChampionIds}, {@code freeChampionIdsForNewPlayers}) are still accepted.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotChampionRotation(
        @JsonAlias("sr") List<Integer> freeChampionIds,
        @JsonAlias("newplayer") List<Integer> freeChampionIdsForNewPlayers,
        Integer maxNewPlayerLevel) {}
