package com.vivascruz.nexotracker.match;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A finished match, stored once and never modified: Riot match data is immutable, so every later read
 * is served from the database. Table {@code lol_match} because MATCH is a reserved word in MySQL.
 */
@Entity
@Table(name = "lol_match")
public class Match {

    @Id
    @Column(name = "match_id", nullable = false, updatable = false)
    private String matchId;

    @Column(name = "platform_id", nullable = false)
    private String platformId;

    @Column(name = "queue_id")
    private Integer queueId;

    @Column(name = "game_mode")
    private String gameMode;

    @Column(name = "game_version")
    private String gameVersion;

    /** Epoch milliseconds. */
    @Column(name = "game_creation")
    private Long gameCreation;

    /** Seconds. */
    @Column(name = "game_duration")
    private Integer gameDuration;

    @Column(name = "map_id")
    private Integer mapId;

    /** Ended by an early surrender (remake): usually hidden from statistics. */
    @Column(name = "remake", nullable = false)
    private boolean remake;

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("participantId")
    private List<MatchParticipant> participants = new ArrayList<>();

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("teamId")
    private List<MatchTeam> teams = new ArrayList<>();

    protected Match() {
        // required by JPA
    }

    public Match(
            String matchId,
            String platformId,
            Integer queueId,
            String gameMode,
            String gameVersion,
            Long gameCreation,
            Integer gameDuration,
            Integer mapId,
            boolean remake) {
        this.matchId = matchId;
        this.platformId = platformId;
        this.queueId = queueId;
        this.gameMode = gameMode;
        this.gameVersion = gameVersion;
        this.gameCreation = gameCreation;
        this.gameDuration = gameDuration;
        this.mapId = mapId;
        this.remake = remake;
    }

    void addParticipant(MatchParticipant participant) {
        participant.setMatch(this);
        participants.add(participant);
    }

    void addTeam(MatchTeam team) {
        team.setMatch(this);
        teams.add(team);
    }

    public String getMatchId() {
        return matchId;
    }

    public String getPlatformId() {
        return platformId;
    }

    public Integer getQueueId() {
        return queueId;
    }

    public String getGameMode() {
        return gameMode;
    }

    public String getGameVersion() {
        return gameVersion;
    }

    public Long getGameCreation() {
        return gameCreation;
    }

    public Integer getGameDuration() {
        return gameDuration;
    }

    public Integer getMapId() {
        return mapId;
    }

    public boolean isRemake() {
        return remake;
    }

    public List<MatchParticipant> getParticipants() {
        return participants;
    }

    public List<MatchTeam> getTeams() {
        return teams;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Match match && Objects.equals(matchId, match.matchId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(matchId);
    }
}
