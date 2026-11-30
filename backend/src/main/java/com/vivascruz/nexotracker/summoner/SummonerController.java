package com.vivascruz.nexotracker.summoner;

import com.vivascruz.nexotracker.summoner.dto.SummonerResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/summoner")
@Tag(name = "Summoners", description = "Summoner profiles resolved through the Riot Games API")
public class SummonerController {

    private final SummonerService service;

    public SummonerController(SummonerService service) {
        this.service = service;
    }

    @Operation(summary = "Get a summoner by Riot ID (gameName#tagLine) on a server")
    @ApiResponse(responseCode = "200", description = "Summoner found")
    @ApiResponse(responseCode = "400", description = "Missing or invalid parameters, or unsupported server")
    @ApiResponse(responseCode = "404", description = "Riot ID or summoner not found")
    @ApiResponse(responseCode = "502", description = "The Riot API failed")
    @ApiResponse(responseCode = "503", description = "Riot API rate limit reached")
    @GetMapping("/getSummonerByTag")
    public SummonerResponse getByRiotId(
            @Parameter(description = "Riot ID game name", example = "Faker") @RequestParam @NotBlank @Size(max = 64)
                    String name,
            @Parameter(description = "Riot ID tag line, without '#'", example = "KR1") @RequestParam @NotBlank
                    @Size(max = 16)
                    String tag,
            @Parameter(description = "Server code", example = "LAN") @RequestParam @NotBlank String server) {
        return service.getByRiotId(name, tag, server);
    }
}
