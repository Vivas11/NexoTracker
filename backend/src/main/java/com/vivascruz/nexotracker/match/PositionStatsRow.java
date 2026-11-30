package com.vivascruz.nexotracker.match;

/** Games and wins of a champion in one position over stored matches (JPQL projection). */
public record PositionStatsRow(String position, Long games, Long wins) {}
