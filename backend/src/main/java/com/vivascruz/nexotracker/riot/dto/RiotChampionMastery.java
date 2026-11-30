package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Element of champion-mastery-v4 {@code /lol/champion-mastery/v4/champion-masteries/by-puuid/{encryptedPUUID}}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotChampionMastery(Long championId, Integer championLevel, Integer championPoints, Long lastPlayTime) {}
