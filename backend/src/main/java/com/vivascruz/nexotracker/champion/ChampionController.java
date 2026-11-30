package com.vivascruz.nexotracker.champion;

import com.vivascruz.nexotracker.champion.dto.ChampionPerformanceResponse;
import com.vivascruz.nexotracker.champion.dto.ChampionRotationResponse;
import com.vivascruz.nexotracker.champion.dto.ChampionStatsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Champions", description = "Free rotation and statistics from stored matches")
public class ChampionController {

    private final ChampionService service;

    public ChampionController(ChampionService service) {
        this.service = service;
    }

    @Operation(summary = "Free champion rotation of a server")
    @ApiResponse(responseCode = "200", description = "Current rotation")
    @ApiResponse(responseCode = "400", description = "Unsupported server")
    @GetMapping("/champions/rotation/{server}")
    public ChampionRotationResponse getRotation(
            @Parameter(description = "Server code", example = "LAN") @PathVariable @NotBlank String server) {
        return service.getRotation(server);
    }

    @Operation(
            summary = "Statistics of a champion in stored matches",
            description = "Win rate, pick rate, averages and positions computed from the matches stored by "
                    + "NexoTracker. Remakes are excluded.")
    @ApiResponse(responseCode = "200", description = "Statistics")
    @ApiResponse(responseCode = "404", description = "No stored matches with the champion yet")
    @GetMapping("/champions/{championName}/stats")
    public ChampionStatsResponse getChampionStats(
            @Parameter(description = "Champion id in Data Dragon", example = "MonkeyKing")
                    @PathVariable
                    @Pattern(regexp = "^[A-Za-z0-9]{1,32}$")
                    String championName,
            @Parameter(description = "Queue id filter, e.g. 420 ranked solo/duo") @RequestParam(required = false)
                    @Min(0)
                    Integer queue) {
        return service.getChampionStats(championName, queue);
    }

    @Operation(summary = "Champions played by a tracked profile in its stored matches, most played first")
    @ApiResponse(responseCode = "200", description = "One entry per champion (empty when no matches are stored)")
    @ApiResponse(responseCode = "404", description = "Profile not tracked yet")
    @GetMapping("/summoners/{puuid}/champion-stats")
    public List<ChampionPerformanceResponse> getPlayerChampionStats(
            @PathVariable @Pattern(regexp = "^[A-Za-z0-9_-]{1,100}$") String puuid,
            @Parameter(description = "Queue id filter, e.g. 420 ranked solo/duo") @RequestParam(required = false)
                    @Min(0)
                    Integer queue) {
        return service.getPlayerChampionStats(puuid, queue);
    }
}
