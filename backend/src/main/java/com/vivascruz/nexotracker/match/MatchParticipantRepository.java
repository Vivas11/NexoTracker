package com.vivascruz.nexotracker.match;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Statistics computed from stored matches. Remakes are excluded; {@code queue} is optional
 * ({@code null} for every queue).
 */
public interface MatchParticipantRepository extends JpaRepository<MatchParticipant, Long> {

    /** One row per champion played by the player, most played first. */
    @Query("""
            select new com.vivascruz.nexotracker.match.ChampionStatsRow(
                p.championId, p.championName, count(p), sum(case when p.win = true then 1 else 0 end),
                avg(p.kills), avg(p.deaths), avg(p.assists), avg(p.totalMinionsKilled + p.neutralMinionsKilled),
                avg(p.damageToChampions), avg(p.goldEarned))
            from MatchParticipant p join p.match m
            where p.puuid = :puuid and m.remake = false and (:queue is null or m.queueId = :queue)
            group by p.championId, p.championName
            order by count(p) desc
            """)
    List<ChampionStatsRow> summarizePlayerChampions(@Param("puuid") String puuid, @Param("queue") Integer queue);

    /** Every player's games with one champion (Data Dragon id, case-insensitive): a single row. */
    @Query("""
            select new com.vivascruz.nexotracker.match.ChampionStatsRow(
                min(p.championId), min(p.championName), count(p), sum(case when p.win = true then 1 else 0 end),
                avg(p.kills), avg(p.deaths), avg(p.assists), avg(p.totalMinionsKilled + p.neutralMinionsKilled),
                avg(p.damageToChampions), avg(p.goldEarned))
            from MatchParticipant p join p.match m
            where lower(p.championName) = lower(:championName) and m.remake = false
                and (:queue is null or m.queueId = :queue)
            """)
    ChampionStatsRow summarizeChampion(@Param("championName") String championName, @Param("queue") Integer queue);

    /** Games and wins of one champion per position, most played first. */
    @Query("""
            select new com.vivascruz.nexotracker.match.PositionStatsRow(
                p.teamPosition, count(p), sum(case when p.win = true then 1 else 0 end))
            from MatchParticipant p join p.match m
            where lower(p.championName) = lower(:championName) and m.remake = false
                and (:queue is null or m.queueId = :queue)
            group by p.teamPosition
            order by count(p) desc
            """)
    List<PositionStatsRow> summarizeChampionPositions(
            @Param("championName") String championName, @Param("queue") Integer queue);
}
