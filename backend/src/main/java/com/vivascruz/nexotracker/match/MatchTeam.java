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

/** One side of a match (team 100 blue, 200 red) with its objectives. */
@Entity
@Table(name = "match_team")
public class MatchTeam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Column(name = "team_id", nullable = false)
    private Integer teamId;

    @Column(name = "win", nullable = false)
    private boolean win;

    @Column(name = "champion_kills")
    private Integer championKills;

    @Column(name = "baron_kills")
    private Integer baronKills;

    @Column(name = "dragon_kills")
    private Integer dragonKills;

    @Column(name = "tower_kills")
    private Integer towerKills;

    @Column(name = "inhibitor_kills")
    private Integer inhibitorKills;

    protected MatchTeam() {
        // required by JPA
    }

    public MatchTeam(
            Integer teamId,
            boolean win,
            Integer championKills,
            Integer baronKills,
            Integer dragonKills,
            Integer towerKills,
            Integer inhibitorKills) {
        this.teamId = teamId;
        this.win = win;
        this.championKills = championKills;
        this.baronKills = baronKills;
        this.dragonKills = dragonKills;
        this.towerKills = towerKills;
        this.inhibitorKills = inhibitorKills;
    }

    void setMatch(Match match) {
        this.match = match;
    }

    public Long getId() {
        return id;
    }

    public Integer getTeamId() {
        return teamId;
    }

    public boolean isWin() {
        return win;
    }

    public Integer getChampionKills() {
        return championKills;
    }

    public Integer getBaronKills() {
        return baronKills;
    }

    public Integer getDragonKills() {
        return dragonKills;
    }

    public Integer getTowerKills() {
        return towerKills;
    }

    public Integer getInhibitorKills() {
        return inhibitorKills;
    }
}
