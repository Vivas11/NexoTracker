package com.vivascruz.nexotracker.champion;

import com.vivascruz.nexotracker.champion.dto.ChampionPerformanceResponse;
import com.vivascruz.nexotracker.champion.dto.PositionStatsResponse;
import com.vivascruz.nexotracker.match.ChampionStatsRow;
import com.vivascruz.nexotracker.match.PositionStatsRow;
import org.springframework.stereotype.Component;

/** Turns aggregated rows into responses: derived rates, KDA and rounding. */
@Component
class ChampionStatsMapper {

    ChampionPerformanceResponse toPerformance(ChampionStatsRow row) {
        long games = orZero(row.games());
        long wins = orZero(row.wins());
        Double kda = row.avgKills() == null || row.avgAssists() == null || row.avgDeaths() == null
                ? null
                : round2((row.avgKills() + row.avgAssists()) / Math.max(row.avgDeaths(), 1.0));
        return new ChampionPerformanceResponse(
                row.championId(),
                row.championName(),
                games,
                wins,
                games - wins,
                percentage(wins, games),
                round2(row.avgKills()),
                round2(row.avgDeaths()),
                round2(row.avgAssists()),
                kda,
                round1(row.avgCreepScore()),
                round0(row.avgDamageToChampions()),
                round0(row.avgGoldEarned()));
    }

    PositionStatsResponse toPosition(PositionStatsRow row, long championGames) {
        long games = orZero(row.games());
        long wins = orZero(row.wins());
        return new PositionStatsResponse(
                row.position() == null ? "" : row.position(),
                games,
                wins,
                percentage(wins, games),
                percentage(games, championGames));
    }

    static double percentage(long part, long total) {
        return total == 0 ? 0.0 : Math.round(part * 1000.0 / total) / 10.0;
    }

    private static long orZero(Long value) {
        return value == null ? 0 : value;
    }

    private static Double round0(Double value) {
        return value == null ? null : (double) Math.round(value);
    }

    private static Double round1(Double value) {
        return value == null ? null : Math.round(value * 10) / 10.0;
    }

    private static Double round2(Double value) {
        return value == null ? null : Math.round(value * 100) / 100.0;
    }
}
