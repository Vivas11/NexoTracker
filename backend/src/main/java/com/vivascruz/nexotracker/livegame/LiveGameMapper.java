package com.vivascruz.nexotracker.livegame;

import com.vivascruz.nexotracker.livegame.dto.LiveBanResponse;
import com.vivascruz.nexotracker.livegame.dto.LiveGameResponse;
import com.vivascruz.nexotracker.livegame.dto.LiveParticipantResponse;
import com.vivascruz.nexotracker.riot.dto.RiotActiveGame;
import java.util.List;
import org.springframework.stereotype.Component;

/** Hand-written: splits Riot IDs, picks the keystone and narrows Riot's longs to ints. */
@Component
class LiveGameMapper {

    LiveGameResponse toResponse(RiotActiveGame game) {
        return new LiveGameResponse(
                game.gameId(),
                game.platformId(),
                toInt(game.gameQueueConfigId()),
                game.gameMode(),
                toInt(game.mapId()),
                game.gameStartTime(),
                game.gameLength(),
                nullSafe(game.participants()).stream().map(LiveGameMapper::toParticipant).toList(),
                nullSafe(game.bannedChampions()).stream()
                        .map(ban -> new LiveBanResponse(toInt(ban.teamId()), toInt(ban.championId()), ban.pickTurn()))
                        .toList());
    }

    private static LiveParticipantResponse toParticipant(RiotActiveGame.Participant participant) {
        String riotId = participant.riotId();
        int separator = riotId == null ? -1 : riotId.lastIndexOf('#');
        String gameName = separator < 0 ? riotId : riotId.substring(0, separator);
        String tagLine = separator < 0 ? null : riotId.substring(separator + 1);

        RiotActiveGame.Perks perks = participant.perks();
        List<Long> perkIds = perks == null ? List.of() : nullSafe(perks.perkIds());
        return new LiveParticipantResponse(
                participant.puuid(),
                gameName,
                tagLine,
                toInt(participant.teamId()),
                toInt(participant.championId()),
                toInt(participant.spell1Id()),
                toInt(participant.spell2Id()),
                perkIds.isEmpty() ? null : toInt(perkIds.getFirst()),
                perks == null ? null : toInt(perks.perkStyle()),
                perks == null ? null : toInt(perks.perkSubStyle()),
                Boolean.TRUE.equals(participant.bot()));
    }

    private static Integer toInt(Long value) {
        return value == null ? null : Math.toIntExact(value);
    }

    private static <T> List<T> nullSafe(List<T> list) {
        return list == null ? List.of() : list;
    }
}
