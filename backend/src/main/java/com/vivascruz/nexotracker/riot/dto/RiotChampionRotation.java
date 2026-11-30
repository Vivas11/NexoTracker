package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** champion-v3 {@code /lol/platform/v3/champion-rotations}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotChampionRotation(
        List<Integer> freeChampionIds, List<Integer> freeChampionIdsForNewPlayers, Integer maxNewPlayerLevel) {}
