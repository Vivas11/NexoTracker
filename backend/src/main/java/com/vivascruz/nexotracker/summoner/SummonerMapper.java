package com.vivascruz.nexotracker.summoner;

import com.vivascruz.nexotracker.summoner.dto.ChampionMasteryResponse;
import com.vivascruz.nexotracker.summoner.dto.LeagueEntryResponse;
import com.vivascruz.nexotracker.summoner.dto.LeaguePeakResponse;
import com.vivascruz.nexotracker.summoner.dto.SummonerProfileResponse;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Compile-time generated mapping. With {@code unmappedTargetPolicy=ERROR} (see pom.xml), adding a
 * field to a DTO without mapping it breaks the build instead of failing silently.
 */
@Mapper
interface SummonerMapper {

    @Mapping(target = "ranked", source = "ranked")
    @Mapping(target = "peaks", source = "peaks")
    SummonerProfileResponse toProfile(Summoner summoner, List<LeagueEntry> ranked, List<LeaguePeak> peaks);

    LeagueEntryResponse toLeagueEntryResponse(LeagueEntry entry);

    LeaguePeakResponse toLeaguePeakResponse(LeaguePeak peak);

    ChampionMasteryResponse toMasteryResponse(ChampionMastery mastery);
}
