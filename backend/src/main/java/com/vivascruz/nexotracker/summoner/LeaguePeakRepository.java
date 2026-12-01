package com.vivascruz.nexotracker.summoner;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaguePeakRepository extends JpaRepository<LeaguePeak, Long> {

    List<LeaguePeak> findByPuuid(String puuid);
}
