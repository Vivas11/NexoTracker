package com.vivascruz.nexotracker.match;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Arrays;
import java.util.List;

/**
 * Performance of one player in a match. Champions, items, summoner spells and runes are stored as ids
 * and resolved by the frontend with Data Dragon.
 *
 * <p>Values are set by {@link MatchMapper} when the match is imported; the entity is read-only afterwards.
 */
@Entity
@Table(name = "match_participant")
public class MatchParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    /** Position in the match (1-10); also the display order. */
    @Column(name = "participant_id", nullable = false)
    private Integer participantId;

    /** {@code BOT} for bots in co-op games. */
    @Column(name = "puuid", nullable = false)
    private String puuid;

    @Column(name = "riot_id_game_name")
    private String riotIdGameName;

    @Column(name = "riot_id_tagline")
    private String riotIdTagline;

    @Column(name = "team_id", nullable = false)
    private Integer teamId;

    @Column(name = "champion_id")
    private Integer championId;

    @Column(name = "champion_name")
    private String championName;

    @Column(name = "champ_level")
    private Integer champLevel;

    @Column(name = "team_position")
    private String teamPosition;

    @Column(name = "win", nullable = false)
    private boolean win;

    @Column(name = "kills")
    private Integer kills;

    @Column(name = "deaths")
    private Integer deaths;

    @Column(name = "assists")
    private Integer assists;

    @Column(name = "total_minions_killed")
    private Integer totalMinionsKilled;

    @Column(name = "neutral_minions_killed")
    private Integer neutralMinionsKilled;

    @Column(name = "gold_earned")
    private Integer goldEarned;

    @Column(name = "damage_to_champions")
    private Integer damageToChampions;

    @Column(name = "damage_taken")
    private Integer damageTaken;

    @Column(name = "vision_score")
    private Integer visionScore;

    @Column(name = "item0")
    private Integer item0;

    @Column(name = "item1")
    private Integer item1;

    @Column(name = "item2")
    private Integer item2;

    @Column(name = "item3")
    private Integer item3;

    @Column(name = "item4")
    private Integer item4;

    @Column(name = "item5")
    private Integer item5;

    /** Trinket slot. */
    @Column(name = "item6")
    private Integer item6;

    @Column(name = "summoner1_id")
    private Integer summoner1Id;

    @Column(name = "summoner2_id")
    private Integer summoner2Id;

    @Column(name = "keystone")
    private Integer keystone;

    @Column(name = "primary_style")
    private Integer primaryStyle;

    @Column(name = "sub_style")
    private Integer subStyle;

    protected MatchParticipant() {
        // required by JPA
    }

    MatchParticipant(Integer participantId, String puuid, Integer teamId, boolean win) {
        this.participantId = participantId;
        this.puuid = puuid;
        this.teamId = teamId;
        this.win = win;
    }

    void setMatch(Match match) {
        this.match = match;
    }

    void setRiotId(String gameName, String tagline) {
        this.riotIdGameName = gameName;
        this.riotIdTagline = tagline;
    }

    void setChampion(Integer championId, String championName, Integer champLevel, String teamPosition) {
        this.championId = championId;
        this.championName = championName;
        this.champLevel = champLevel;
        this.teamPosition = teamPosition;
    }

    void setScore(Integer kills, Integer deaths, Integer assists) {
        this.kills = kills;
        this.deaths = deaths;
        this.assists = assists;
    }

    void setStats(
            Integer totalMinionsKilled,
            Integer neutralMinionsKilled,
            Integer goldEarned,
            Integer damageToChampions,
            Integer damageTaken,
            Integer visionScore) {
        this.totalMinionsKilled = totalMinionsKilled;
        this.neutralMinionsKilled = neutralMinionsKilled;
        this.goldEarned = goldEarned;
        this.damageToChampions = damageToChampions;
        this.damageTaken = damageTaken;
        this.visionScore = visionScore;
    }

    void setItems(
            Integer item0, Integer item1, Integer item2, Integer item3, Integer item4, Integer item5, Integer item6) {
        this.item0 = item0;
        this.item1 = item1;
        this.item2 = item2;
        this.item3 = item3;
        this.item4 = item4;
        this.item5 = item5;
        this.item6 = item6;
    }

    void setLoadout(
            Integer summoner1Id, Integer summoner2Id, Integer keystone, Integer primaryStyle, Integer subStyle) {
        this.summoner1Id = summoner1Id;
        this.summoner2Id = summoner2Id;
        this.keystone = keystone;
        this.primaryStyle = primaryStyle;
        this.subStyle = subStyle;
    }

    public Long getId() {
        return id;
    }

    public Integer getParticipantId() {
        return participantId;
    }

    public String getPuuid() {
        return puuid;
    }

    public String getRiotIdGameName() {
        return riotIdGameName;
    }

    public String getRiotIdTagline() {
        return riotIdTagline;
    }

    public Integer getTeamId() {
        return teamId;
    }

    public Integer getChampionId() {
        return championId;
    }

    public String getChampionName() {
        return championName;
    }

    public Integer getChampLevel() {
        return champLevel;
    }

    public String getTeamPosition() {
        return teamPosition;
    }

    public boolean isWin() {
        return win;
    }

    public Integer getKills() {
        return kills;
    }

    public Integer getDeaths() {
        return deaths;
    }

    public Integer getAssists() {
        return assists;
    }

    public Integer getTotalMinionsKilled() {
        return totalMinionsKilled;
    }

    public Integer getNeutralMinionsKilled() {
        return neutralMinionsKilled;
    }

    public Integer getGoldEarned() {
        return goldEarned;
    }

    public Integer getDamageToChampions() {
        return damageToChampions;
    }

    public Integer getDamageTaken() {
        return damageTaken;
    }

    public Integer getVisionScore() {
        return visionScore;
    }

    /** Item slots 0-6 in order (0 = empty slot); the last one is the trinket. */
    public List<Integer> getItems() {
        return Arrays.asList(item0, item1, item2, item3, item4, item5, item6);
    }

    public Integer getSummoner1Id() {
        return summoner1Id;
    }

    public Integer getSummoner2Id() {
        return summoner2Id;
    }

    public Integer getKeystone() {
        return keystone;
    }

    public Integer getPrimaryStyle() {
        return primaryStyle;
    }

    public Integer getSubStyle() {
        return subStyle;
    }
}
