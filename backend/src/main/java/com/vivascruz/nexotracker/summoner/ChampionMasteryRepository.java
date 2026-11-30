package com.vivascruz.nexotracker.summoner;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChampionMasteryRepository extends JpaRepository<ChampionMastery, Long> {

    List<ChampionMastery> findByPuuidOrderByChampionPointsDesc(String puuid, Pageable pageable);

    /** Bulk delete: runs immediately, so the new masteries can be inserted in the same transaction. */
    @Modifying
    @Query("delete from ChampionMastery m where m.puuid = :puuid")
    void deleteByPuuid(@Param("puuid") String puuid);
}
