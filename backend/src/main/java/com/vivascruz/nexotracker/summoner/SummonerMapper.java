package com.vivascruz.nexotracker.summoner;

import com.vivascruz.nexotracker.summoner.dto.SummonerResponse;
import org.mapstruct.Mapper;

/**
 * Compile-time generated mapping. With {@code unmappedTargetPolicy=ERROR} (see pom.xml), adding a
 * field to the DTO without mapping it breaks the build instead of failing silently.
 */
@Mapper
interface SummonerMapper {

    SummonerResponse toResponse(Summoner summoner);
}
