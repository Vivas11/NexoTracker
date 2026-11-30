package com.vivascruz.nexotracker.match;

import static com.vivascruz.nexotracker.match.RiotMatchFixtures.PLAYER;
import static com.vivascruz.nexotracker.match.RiotMatchFixtures.riotMatch;
import static org.assertj.core.api.Assertions.assertThat;

import com.vivascruz.nexotracker.match.dto.MatchDetailResponse;
import com.vivascruz.nexotracker.match.dto.MatchPlayerResponse;
import com.vivascruz.nexotracker.match.dto.MatchSummaryResponse;
import org.junit.jupiter.api.Test;

class MatchMapperTest {

    private final MatchMapper mapper = new MatchMapper();

    @Test
    void importsRiotMatchWithDerivedValues() {
        Match match = mapper.fromRiot(riotMatch("LA1_1"));

        assertThat(match.getMatchId()).isEqualTo("LA1_1");
        assertThat(match.getGameDuration()).isEqualTo(1800);
        assertThat(match.isRemake()).isFalse();
        assertThat(match.getParticipants()).hasSize(2);
        MatchParticipant ahri = match.getParticipants().stream()
                .filter(participant -> PLAYER.equals(participant.getPuuid()))
                .findFirst()
                .orElseThrow();
        assertThat(ahri.getKeystone()).isEqualTo(8112);
        assertThat(ahri.getPrimaryStyle()).isEqualTo(8100);
        assertThat(ahri.getSubStyle()).isEqualTo(8300);
        assertThat(ahri.getItems()).containsExactly(3089, 3020, 0, 0, 0, 0, 3340);
    }

    @Test
    void summaryContainsThePlayerAndEveryChampion() {
        MatchSummaryResponse summary = mapper.toSummary(mapper.fromRiot(riotMatch("LA1_1")), PLAYER);

        assertThat(summary.player().championName()).isEqualTo("Ahri");
        assertThat(summary.player().win()).isTrue();
        assertThat(summary.player().creepScore()).isEqualTo(192);
        assertThat(summary.player().summonerSpells()).containsExactly(4, 14);
        assertThat(summary.players()).extracting(MatchPlayerResponse::championName).containsExactlyInAnyOrder("Ahri", "Zed");
    }

    @Test
    void detailGroupsPlayersByTeam() {
        MatchDetailResponse detail = mapper.toDetail(mapper.fromRiot(riotMatch("LA1_1")));

        assertThat(detail.teams()).hasSize(2);
        assertThat(detail.teams())
                .allSatisfy(team -> assertThat(team.participants())
                        .allSatisfy(player -> assertThat(player.teamId()).isEqualTo(team.teamId())));
        assertThat(detail.teams())
                .filteredOn(team -> team.teamId() == 100)
                .singleElement()
                .satisfies(team -> {
                    assertThat(team.win()).isTrue();
                    assertThat(team.baronKills()).isEqualTo(1);
                });
    }
}
