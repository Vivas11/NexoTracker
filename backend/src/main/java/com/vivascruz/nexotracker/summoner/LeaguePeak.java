package com.vivascruz.nexotracker.summoner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Locale;

/**
 * Highest ranked standing seen for a summoner in one queue. Riot only exposes the current standing, so
 * the peak is the best one recorded by NexoTracker since the profile was first tracked.
 */
@Entity
@Table(name = "league_peak")
public class LeaguePeak {

    /** Lowest to highest. Unknown tiers rank below IRON. */
    private static final List<String> TIERS = List.of(
            "IRON",
            "BRONZE",
            "SILVER",
            "GOLD",
            "PLATINUM",
            "EMERALD",
            "DIAMOND",
            "MASTER",
            "GRANDMASTER",
            "CHALLENGER");
    /** Lowest to highest. Apex tiers always report I. */
    private static final List<String> DIVISIONS = List.of("IV", "III", "II", "I");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "puuid", nullable = false)
    private String puuid;

    @Column(name = "queue_type", nullable = false)
    private String queueType;

    @Column(name = "tier", nullable = false)
    private String tier;

    @Column(name = "division")
    private String division;

    @Column(name = "league_points", nullable = false)
    private Integer leaguePoints;

    /** When the peak was recorded (epoch milliseconds). */
    @Column(name = "reached_at", nullable = false)
    private Long reachedAt;

    protected LeaguePeak() {
        // required by JPA
    }

    public LeaguePeak(String puuid, String queueType, String tier, String division, int leaguePoints, long reachedAt) {
        this.puuid = puuid;
        this.queueType = queueType;
        this.tier = tier;
        this.division = division;
        this.leaguePoints = leaguePoints;
        this.reachedAt = reachedAt;
    }

    /**
     * Replaces the peak with the given standing when it is higher: tier first, then division, then LP.
     *
     * @return whether the peak changed
     */
    public boolean raiseTo(String newTier, String newDivision, Integer newLeaguePoints, long now) {
        int lp = newLeaguePoints == null ? 0 : newLeaguePoints;
        if (compare(newTier, newDivision, lp, tier, division, leaguePoints) <= 0) {
            return false;
        }
        tier = newTier;
        division = newDivision;
        leaguePoints = lp;
        reachedAt = now;
        return true;
    }

    /** Orders two standings: negative when the first is lower, positive when it is higher. */
    static int compare(String tierA, String divisionA, int lpA, String tierB, String divisionB, int lpB) {
        int byTier = Integer.compare(index(TIERS, tierA), index(TIERS, tierB));
        if (byTier != 0) {
            return byTier;
        }
        int byDivision = Integer.compare(index(DIVISIONS, divisionA), index(DIVISIONS, divisionB));
        return byDivision != 0 ? byDivision : Integer.compare(lpA, lpB);
    }

    private static int index(List<String> order, String value) {
        return value == null ? -1 : order.indexOf(value.toUpperCase(Locale.ROOT));
    }

    public Long getId() {
        return id;
    }

    public String getPuuid() {
        return puuid;
    }

    public String getQueueType() {
        return queueType;
    }

    public String getTier() {
        return tier;
    }

    public String getDivision() {
        return division;
    }

    public Integer getLeaguePoints() {
        return leaguePoints;
    }

    public Long getReachedAt() {
        return reachedAt;
    }
}
