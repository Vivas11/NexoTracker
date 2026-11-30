package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** league-v4 {@code /lol/league/v4/{challenger|grandmaster|master}leagues/by-queue/{queue}}. Entries are unsorted. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotLeagueList(String tier, String queue, List<Item> entries) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            String puuid, Integer leaguePoints, String rank, Integer wins, Integer losses, Boolean hotStreak) {}
}
