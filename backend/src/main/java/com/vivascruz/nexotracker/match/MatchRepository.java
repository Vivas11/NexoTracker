package com.vivascruz.nexotracker.match;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchRepository extends JpaRepository<Match, String> {

    /** Which of the given matches are already stored (ids only, no entity loading). */
    @Query("select m.matchId from Match m where m.matchId in :matchIds")
    List<String> findStoredIds(@Param("matchIds") Collection<String> matchIds);

    /** Stored matches that count for statistics (remakes excluded); {@code queue} is optional. */
    @Query("select count(m) from Match m where m.remake = false and (:queue is null or m.queueId = :queue)")
    long countStoredMatches(@Param("queue") Integer queue);
}
