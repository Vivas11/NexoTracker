package com.vivascruz.nexotracker.champion.dto;

/**
 * A champion in one position.
 *
 * @param position TOP, JUNGLE, MIDDLE, BOTTOM, UTILITY, or empty when Riot assigns none (ARAM...)
 * @param games    games in the position
 * @param wins     wins in the position
 * @param winRate  win percentage (0-100, one decimal)
 * @param playRate share of the champion's games played in this position (0-100, one decimal)
 */
public record PositionStatsResponse(String position, long games, long wins, double winRate, double playRate) {}
