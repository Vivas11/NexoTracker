package com.vivascruz.nexotracker.summoner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Local copy of a League of Legends summoner, identified by its Riot PUUID.
 *
 * <p>Works as a cache of the Riot API: once stored, the profile is served from the database until the
 * player asks for a refresh.
 */
@Entity
@Table(name = "summoner")
public class Summoner {

    @Id
    @Column(name = "puuid", nullable = false, updatable = false)
    private String puuid;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "tag", nullable = false)
    private String tag;

    @Column(name = "server", nullable = false)
    private String server;

    @Column(name = "profile_icon_id")
    private Integer profileIconId;

    @Column(name = "revision_date")
    private Long revisionDate;

    @Column(name = "summoner_level")
    private Long summonerLevel;

    /** Last synchronization with the Riot API (epoch milliseconds); {@code null} for legacy rows. */
    @Column(name = "last_updated_at")
    private Long lastUpdatedAt;

    protected Summoner() {
        // required by JPA
    }

    public Summoner(
            String puuid,
            String name,
            String tag,
            String server,
            Integer profileIconId,
            Long revisionDate,
            Long summonerLevel,
            Long lastUpdatedAt) {
        this.puuid = puuid;
        this.name = name;
        this.tag = tag;
        this.server = server;
        this.profileIconId = profileIconId;
        this.revisionDate = revisionDate;
        this.summonerLevel = summonerLevel;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    /** Applies fresh Riot data; the PUUID never changes. */
    void update(
            String name,
            String tag,
            String server,
            Integer profileIconId,
            Long revisionDate,
            Long summonerLevel,
            Long lastUpdatedAt) {
        this.name = name;
        this.tag = tag;
        this.server = server;
        this.profileIconId = profileIconId;
        this.revisionDate = revisionDate;
        this.summonerLevel = summonerLevel;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public String getPuuid() {
        return puuid;
    }

    public String getName() {
        return name;
    }

    public String getTag() {
        return tag;
    }

    public String getServer() {
        return server;
    }

    public Integer getProfileIconId() {
        return profileIconId;
    }

    public Long getRevisionDate() {
        return revisionDate;
    }

    public Long getSummonerLevel() {
        return summonerLevel;
    }

    public Long getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Summoner summoner && Objects.equals(puuid, summoner.puuid);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(puuid);
    }
}
