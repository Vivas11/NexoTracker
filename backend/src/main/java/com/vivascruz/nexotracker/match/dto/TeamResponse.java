package com.vivascruz.nexotracker.match.dto;

import java.util.List;

/**
 * One side of a match.
 *
 * @param teamId         100 (blue) or 200 (red)
 * @param win            whether the team won
 * @param championKills  total kills
 * @param baronKills     barons
 * @param dragonKills    dragons
 * @param towerKills     towers
 * @param inhibitorKills inhibitors
 * @param participants   the five players of the team
 */
public record TeamResponse(
        Integer teamId,
        boolean win,
        Integer championKills,
        Integer baronKills,
        Integer dragonKills,
        Integer towerKills,
        Integer inhibitorKills,
        List<ParticipantResponse> participants) {}
