package com.vivascruz.nexotracker.match;

import com.vivascruz.nexotracker.riot.dto.RiotMatch;
import java.util.List;

/** Small Riot matches for tests: one player per team (participants 1 and 6). */
final class RiotMatchFixtures {

    static final String PLAYER = "p-1";
    static final String OPPONENT = "p-2";

    private RiotMatchFixtures() {}

    static RiotMatch riotMatch(String matchId) {
        return new RiotMatch(
                new RiotMatch.Metadata(matchId),
                new RiotMatch.Info(
                        "LA1",
                        420,
                        "CLASSIC",
                        "15.23.1.1234",
                        1_764_500_000_000L,
                        1_800L,
                        11,
                        List.of(
                                participant(6, OPPONENT, 200, "Zed", 238, false),
                                participant(1, PLAYER, 100, "Ahri", 103, true)),
                        List.of(team(200, false, 0), team(100, true, 1))));
    }

    private static RiotMatch.Participant participant(
            int participantId, String puuid, int teamId, String championName, int championId, boolean win) {
        return new RiotMatch.Participant(
                participantId,
                puuid,
                "Player" + participantId,
                "LAN",
                teamId,
                championId,
                championName,
                16,
                "MIDDLE",
                win,
                false,
                7,
                2,
                9,
                180,
                12,
                12_500,
                25_000,
                18_000,
                21,
                3089,
                3020,
                0,
                0,
                0,
                0,
                3340,
                4,
                14,
                new RiotMatch.Perks(List.of(
                        new RiotMatch.PerkStyle(8100, List.of(new RiotMatch.PerkSelection(8112))),
                        new RiotMatch.PerkStyle(8300, List.of(new RiotMatch.PerkSelection(8304))))));
    }

    private static RiotMatch.Team team(int teamId, boolean win, int barons) {
        return new RiotMatch.Team(
                teamId,
                win,
                new RiotMatch.Objectives(
                        new RiotMatch.Objective(barons > 0, barons),
                        new RiotMatch.Objective(false, 20),
                        new RiotMatch.Objective(false, 3),
                        new RiotMatch.Objective(false, 1),
                        new RiotMatch.Objective(false, 8)));
    }
}
