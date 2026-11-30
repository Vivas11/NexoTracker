package com.vivascruz.nexotracker.summoner;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Summoners are identified by their Riot PUUID; Riot IDs are looked up case-insensitively. */
public interface SummonerRepository extends JpaRepository<Summoner, String> {

    Optional<Summoner> findFirstByServerAndNameIgnoreCaseAndTagIgnoreCase(String server, String name, String tag);
}
