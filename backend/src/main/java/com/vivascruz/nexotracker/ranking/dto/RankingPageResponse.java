package com.vivascruz.nexotracker.ranking.dto;

import java.util.List;

/**
 * A page of a ranked ladder, highest LP first.
 *
 * @param server       server code
 * @param queue        RANKED_SOLO_5x5 or RANKED_FLEX_SR
 * @param tier         tier
 * @param division     division; {@code null} for apex tiers
 * @param page         page number (1-based)
 * @param totalEntries players in the whole apex ladder; {@code null} below MASTER (Riot does not tell)
 * @param entries      players of this page; empty past the last page
 */
public record RankingPageResponse(
        String server,
        String queue,
        String tier,
        String division,
        int page,
        Integer totalEntries,
        List<RankingEntryResponse> entries) {}
