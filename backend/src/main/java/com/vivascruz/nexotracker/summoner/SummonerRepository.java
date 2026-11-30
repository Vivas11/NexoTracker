package com.vivascruz.nexotracker.summoner;

import org.springframework.data.jpa.repository.JpaRepository;

/** Summoners are looked up by their primary key, the Riot PUUID. */
public interface SummonerRepository extends JpaRepository<Summoner, String> {}
