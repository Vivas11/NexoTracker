package com.vivascruz.nexotracker.match;

import com.vivascruz.nexotracker.match.dto.MatchDetailResponse;
import com.vivascruz.nexotracker.match.dto.MatchSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Matches", description = "Match history and match details from match-v5")
public class MatchController {

    /** Each uncached match costs one Riot call: keep pages small with a development key. */
    static final int MAX_PAGE_SIZE = 20;

    private final MatchService service;

    public MatchController(MatchService service) {
        this.service = service;
    }

    @Operation(summary = "Match history of a tracked profile, newest first")
    @ApiResponse(responseCode = "200", description = "Page of matches (empty when there are no more)")
    @ApiResponse(responseCode = "400", description = "Invalid paging or queue")
    @ApiResponse(responseCode = "404", description = "Profile not tracked yet")
    @ApiResponse(responseCode = "503", description = "Riot API rate limit reached")
    @GetMapping("/summoners/{puuid}/matches")
    public List<MatchSummaryResponse> getHistory(
            @PathVariable @Pattern(regexp = "^[A-Za-z0-9_-]{1,100}$") String puuid,
            @Parameter(description = "Index of the first match") @RequestParam(defaultValue = "0") @Min(0)
                    @Max(1000)
                    int start,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") @Min(1) @Max(MAX_PAGE_SIZE)
                    int count,
            @Parameter(description = "Queue id filter, e.g. 420 ranked solo/duo, 440 flex, 450 ARAM")
                    @RequestParam(required = false)
                    @Min(0)
                    Integer queue) {
        return service.getHistory(puuid, start, count, queue);
    }

    @Operation(summary = "Full match: teams, objectives and the ten players")
    @ApiResponse(responseCode = "200", description = "Match found")
    @ApiResponse(responseCode = "400", description = "Invalid match id")
    @ApiResponse(responseCode = "404", description = "Match not found")
    @GetMapping("/matches/{matchId}")
    public MatchDetailResponse getMatch(
            @Parameter(example = "LA1_1584213563") @PathVariable @NotBlank @Size(max = 32) String matchId) {
        return service.getMatch(matchId);
    }
}
