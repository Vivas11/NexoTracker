package com.vivascruz.nexotracker.summoner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Ranked standing of a summoner in one queue (RANKED_SOLO_5x5, RANKED_FLEX_SR...). */
@Entity
@Table(name = "league_entry")
public class LeagueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "puuid", nullable = false)
    private String puuid;

    @Column(name = "queue_type", nullable = false)
    private String queueType;

    @Column(name = "tier")
    private String tier;

    /** Riot's {@code rank} (I, II, III, IV); renamed because RANK is a reserved word in MySQL. */
    @Column(name = "division")
    private String division;

    @Column(name = "league_points")
    private Integer leaguePoints;

    @Column(name = "wins")
    private Integer wins;

    @Column(name = "losses")
    private Integer losses;

    @Column(name = "hot_streak")
    private Boolean hotStreak;

    protected LeagueEntry() {
        // required by JPA
    }

    public LeagueEntry(
            String puuid,
            String queueType,
            String tier,
            String division,
            Integer leaguePoints,
            Integer wins,
            Integer losses,
            Boolean hotStreak) {
        this.puuid = puuid;
        this.queueType = queueType;
        this.tier = tier;
        this.division = division;
        this.leaguePoints = leaguePoints;
        this.wins = wins;
        this.losses = losses;
        this.hotStreak = hotStreak;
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

    public Integer getWins() {
        return wins;
    }

    public Integer getLosses() {
        return losses;
    }

    public Boolean getHotStreak() {
        return hotStreak;
    }
}
