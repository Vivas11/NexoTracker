package com.vivascruz.nexotracker.livegame.dto;

/**
 * A ban of the draft.
 *
 * @param teamId     team that banned
 * @param championId banned champion; -1 when the turn had no ban
 * @param pickTurn   draft turn
 */
public record LiveBanResponse(Integer teamId, Integer championId, Integer pickTurn) {}
