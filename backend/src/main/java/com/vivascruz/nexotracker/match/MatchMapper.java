package com.vivascruz.nexotracker.match;

import com.vivascruz.nexotracker.match.dto.MatchDetailResponse;
import com.vivascruz.nexotracker.match.dto.MatchPlayerResponse;
import com.vivascruz.nexotracker.match.dto.MatchSummaryResponse;
import com.vivascruz.nexotracker.match.dto.ParticipantResponse;
import com.vivascruz.nexotracker.match.dto.TeamResponse;
import com.vivascruz.nexotracker.riot.dto.RiotMatch;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Converts Riot matches into entities and entities into responses.
 *
 * <p>Hand-written instead of MapStruct: the responses regroup participants by team and derive values
 * (creep score, item and spell lists, keystone) that a field-to-field mapping cannot express clearly.
 */
@Component
class MatchMapper {

    Match fromRiot(RiotMatch riotMatch) {
        RiotMatch.Info info = riotMatch.info();
        List<RiotMatch.Participant> riotParticipants = nullSafe(info.participants());
        boolean remake = riotParticipants.stream()
                .anyMatch(participant -> Boolean.TRUE.equals(participant.gameEndedInEarlySurrender()));

        Match match = new Match(
                riotMatch.metadata().matchId(),
                info.platformId(),
                info.queueId(),
                info.gameMode(),
                info.gameVersion(),
                info.gameCreation(),
                info.gameDuration() == null ? null : Math.toIntExact(info.gameDuration()),
                info.mapId(),
                remake);
        riotParticipants.forEach(participant -> match.addParticipant(toParticipant(participant)));
        nullSafe(info.teams()).forEach(team -> match.addTeam(toTeam(team)));
        return match;
    }

    MatchSummaryResponse toSummary(Match match, String puuid) {
        ParticipantResponse player = match.getParticipants().stream()
                .filter(participant -> puuid.equals(participant.getPuuid()))
                .findFirst()
                .map(this::toResponse)
                .orElse(null);
        List<MatchPlayerResponse> players = match.getParticipants().stream()
                .map(participant -> new MatchPlayerResponse(
                        participant.getPuuid(),
                        participant.getRiotIdGameName(),
                        participant.getRiotIdTagline(),
                        participant.getTeamId(),
                        participant.getChampionId(),
                        participant.getChampionName()))
                .toList();
        return new MatchSummaryResponse(
                match.getMatchId(),
                match.getQueueId(),
                match.getGameMode(),
                match.getGameCreation(),
                match.getGameDuration(),
                match.isRemake(),
                player,
                players);
    }

    MatchDetailResponse toDetail(Match match) {
        List<TeamResponse> teams = match.getTeams().stream()
                .map(team -> new TeamResponse(
                        team.getTeamId(),
                        team.isWin(),
                        team.getChampionKills(),
                        team.getBaronKills(),
                        team.getDragonKills(),
                        team.getTowerKills(),
                        team.getInhibitorKills(),
                        match.getParticipants().stream()
                                .filter(participant -> Objects.equals(participant.getTeamId(), team.getTeamId()))
                                .map(this::toResponse)
                                .toList()))
                .toList();
        return new MatchDetailResponse(
                match.getMatchId(),
                match.getPlatformId(),
                match.getQueueId(),
                match.getGameMode(),
                match.getGameVersion(),
                match.getGameCreation(),
                match.getGameDuration(),
                match.getMapId(),
                match.isRemake(),
                teams);
    }

    ParticipantResponse toResponse(MatchParticipant participant) {
        return new ParticipantResponse(
                participant.getPuuid(),
                participant.getRiotIdGameName(),
                participant.getRiotIdTagline(),
                participant.getTeamId(),
                participant.getChampionId(),
                participant.getChampionName(),
                participant.getChampLevel(),
                participant.getTeamPosition(),
                participant.isWin(),
                participant.getKills(),
                participant.getDeaths(),
                participant.getAssists(),
                sum(participant.getTotalMinionsKilled(), participant.getNeutralMinionsKilled()),
                participant.getGoldEarned(),
                participant.getDamageToChampions(),
                participant.getDamageTaken(),
                participant.getVisionScore(),
                participant.getItems(),
                Arrays.asList(participant.getSummoner1Id(), participant.getSummoner2Id()),
                participant.getKeystone(),
                participant.getPrimaryStyle(),
                participant.getSubStyle());
    }

    private static MatchParticipant toParticipant(RiotMatch.Participant riot) {
        MatchParticipant participant = new MatchParticipant(
                riot.participantId(), riot.puuid(), riot.teamId(), Boolean.TRUE.equals(riot.win()));
        participant.setRiotId(riot.riotIdGameName(), riot.riotIdTagline());
        participant.setChampion(riot.championId(), riot.championName(), riot.champLevel(), riot.teamPosition());
        participant.setScore(riot.kills(), riot.deaths(), riot.assists());
        participant.setStats(
                riot.totalMinionsKilled(),
                riot.neutralMinionsKilled(),
                riot.goldEarned(),
                riot.totalDamageDealtToChampions(),
                riot.totalDamageTaken(),
                riot.visionScore());
        participant.setItems(
                riot.item0(), riot.item1(), riot.item2(), riot.item3(), riot.item4(), riot.item5(), riot.item6());

        List<RiotMatch.PerkStyle> styles =
                riot.perks() == null ? List.of() : nullSafe(riot.perks().styles());
        RiotMatch.PerkStyle primary = styles.isEmpty() ? null : styles.get(0);
        RiotMatch.PerkStyle secondary = styles.size() < 2 ? null : styles.get(1);
        Integer keystone = primary == null || nullSafe(primary.selections()).isEmpty()
                ? null
                : primary.selections().get(0).perk();
        participant.setLoadout(
                riot.summoner1Id(),
                riot.summoner2Id(),
                keystone,
                primary == null ? null : primary.style(),
                secondary == null ? null : secondary.style());
        return participant;
    }

    private static MatchTeam toTeam(RiotMatch.Team riot) {
        RiotMatch.Objectives objectives = riot.objectives();
        return new MatchTeam(
                riot.teamId(),
                Boolean.TRUE.equals(riot.win()),
                objectives == null ? null : kills(objectives.champion()),
                objectives == null ? null : kills(objectives.baron()),
                objectives == null ? null : kills(objectives.dragon()),
                objectives == null ? null : kills(objectives.tower()),
                objectives == null ? null : kills(objectives.inhibitor()));
    }

    private static Integer kills(RiotMatch.Objective objective) {
        return objective == null ? null : objective.kills();
    }

    private static Integer sum(Integer first, Integer second) {
        if (first == null && second == null) {
            return null;
        }
        return (first == null ? 0 : first) + (second == null ? 0 : second);
    }

    private static <T> List<T> nullSafe(List<T> list) {
        return list == null ? List.of() : list;
    }
}
