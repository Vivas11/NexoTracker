package com.vivascruz.nexotracker.summoner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Mastery of a summoner with one champion. Champion data (name, image) comes from Data Dragon by id. */
@Entity
@Table(name = "champion_mastery")
public class ChampionMastery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "puuid", nullable = false)
    private String puuid;

    @Column(name = "champion_id", nullable = false)
    private Integer championId;

    @Column(name = "champion_level")
    private Integer championLevel;

    @Column(name = "champion_points")
    private Integer championPoints;

    /** Epoch milliseconds. */
    @Column(name = "last_play_time")
    private Long lastPlayTime;

    protected ChampionMastery() {
        // required by JPA
    }

    public ChampionMastery(
            String puuid, Integer championId, Integer championLevel, Integer championPoints, Long lastPlayTime) {
        this.puuid = puuid;
        this.championId = championId;
        this.championLevel = championLevel;
        this.championPoints = championPoints;
        this.lastPlayTime = lastPlayTime;
    }

    public Long getId() {
        return id;
    }

    public String getPuuid() {
        return puuid;
    }

    public Integer getChampionId() {
        return championId;
    }

    public Integer getChampionLevel() {
        return championLevel;
    }

    public Integer getChampionPoints() {
        return championPoints;
    }

    public Long getLastPlayTime() {
        return lastPlayTime;
    }
}
