package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Element of league-v4 {@code /lol/league/v4/entries/by-puuid/{encryptedPUUID}} and
 * {@code /lol/league/v4/entries/{queue}/{tier}/{division}}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotLeagueEntry(
        String puuid,
        String queueType,
        String tier,
        String rank,
        Integer leaguePoints,
        Integer wins,
        Integer losses,
        Boolean hotStreak) {}
