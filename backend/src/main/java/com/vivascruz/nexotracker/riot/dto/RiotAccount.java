package com.vivascruz.nexotracker.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response of account-v1 {@code /riot/account/v1/accounts/by-riot-id/{gameName}/{tagLine}}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotAccount(String puuid, String gameName, String tagLine) {}
