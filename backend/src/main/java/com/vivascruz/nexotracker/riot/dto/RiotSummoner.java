package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response of summoner-v4 {@code /lol/summoner/v4/summoners/by-puuid/{puuid}}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotSummoner(String puuid, Integer profileIconId, Long revisionDate, Long summonerLevel) {}
