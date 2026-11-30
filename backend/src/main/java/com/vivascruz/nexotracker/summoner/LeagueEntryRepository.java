package com.vivascruz.nexotracker.summoner;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeagueEntryRepository extends JpaRepository<LeagueEntry, Long> {

    List<LeagueEntry> findByPuuidOrderByQueueTypeDesc(String puuid);

    /** Bulk delete: runs immediately, so new entries for the same queues can be inserted in the same transaction. */
    @Modifying
    @Query("delete from LeagueEntry e where e.puuid = :puuid")
    void deleteByPuuid(@Param("puuid") String puuid);
}
