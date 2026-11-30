package com.vivascruz.nexotracker.summoner.dto;

/**
 * Riot ID of a tracked summoner.
 *
 * @param puuid    Riot PUUID
 * @param gameName Riot ID game name
 * @param tagLine  Riot ID tag line
 */
public record RiotIdResponse(String puuid, String gameName, String tagLine) {}
