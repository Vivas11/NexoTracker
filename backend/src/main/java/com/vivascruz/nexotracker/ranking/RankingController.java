package com.vivascruz.nexotracker.ranking;

import com.vivascruz.nexotracker.ranking.dto.RankingPageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rankings")
@Tag(name = "Rankings", description = "Ranked ladders per server and queue (league-v4)")
public class RankingController {

    private final RankingService service;

    public RankingController(RankingService service) {
        this.service = service;
    }

    @Operation(
            summary = "A page of a ranked ladder, highest LP first",
            description = "MASTER, GRANDMASTER and CHALLENGER are paged by 50 with their ladder position; lower "
                    + "tiers use Riot's pages of one division.")
    @ApiResponse(responseCode = "200", description = "Ranking page (empty past the last page)")
    @ApiResponse(responseCode = "400", description = "Unsupported server, queue, tier or division")
    @ApiResponse(responseCode = "503", description = "Riot API rate limit reached")
    @GetMapping("/{server}/{queue}")
    public RankingPageResponse getRanking(
            @Parameter(description = "Server code", example = "LAN") @PathVariable @NotBlank String server,
            @Parameter(description = "solo, flex, RANKED_SOLO_5x5 or RANKED_FLEX_SR", example = "solo")
                    @PathVariable
                    @NotBlank
                    String queue,
            @Parameter(description = "IRON ... CHALLENGER") @RequestParam(defaultValue = "CHALLENGER") @Size(max = 16)
                    String tier,
            @Parameter(description = "I-IV, below MASTER only") @RequestParam(defaultValue = "I") @Size(max = 4)
                    String division,
            @Parameter(description = "Page number (1-based)") @RequestParam(defaultValue = "1") @Min(1) @Max(1000)
                    int page) {
        return service.getRanking(server, queue, tier, division, page);
    }
}
