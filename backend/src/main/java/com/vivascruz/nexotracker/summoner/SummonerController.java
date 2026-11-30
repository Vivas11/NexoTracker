package com.vivascruz.nexotracker.summoner;

import com.vivascruz.nexotracker.summoner.dto.ChampionMasteryResponse;
import com.vivascruz.nexotracker.summoner.dto.SummonerProfileResponse;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Summoner profiles. A profile is first looked up by Riot ID; afterwards it is addressed by its PUUID,
 * which never changes.
 */
@RestController
@RequestMapping("/summoners")
@Tag(name = "Summoners", description = "Profiles, ranked standing and champion masteries")
public class SummonerController {

    /** Riot PUUIDs: 78 URL-safe characters. */
    static final String PUUID_PATTERN = "^[A-Za-z0-9_-]{1,100}$";

    private final SummonerService service;

    public SummonerController(SummonerService service) {
        this.service = service;
    }

    @Operation(summary = "Get a profile by Riot ID (gameName#tagLine) on a server")
    @ApiResponse(responseCode = "200", description = "Profile found (from the database or the Riot API)")
    @ApiResponse(responseCode = "400", description = "Invalid parameters or unsupported server")
    @ApiResponse(responseCode = "404", description = "Riot ID or summoner not found")
    @ApiResponse(responseCode = "502", description = "The Riot API failed")
    @ApiResponse(responseCode = "503", description = "Riot API rate limit reached")
    @GetMapping("/{server}/{gameName}/{tagLine}")
    public SummonerProfileResponse getProfile(
            @Parameter(description = "Server code", example = "LAN") @PathVariable @NotBlank String server,
            @Parameter(description = "Riot ID game name", example = "Faker") @PathVariable @NotBlank @Size(max = 64)
                    String gameName,
            @Parameter(description = "Riot ID tag line, without '#'", example = "KR1") @PathVariable @NotBlank
                    @Size(max = 16)
                    String tagLine) {
        return service.getProfile(gameName, tagLine, server);
    }

    @Operation(
            summary = "Get a profile by PUUID",
            description = "Used to open players listed in rankings. The server is required only for players "
                    + "that are not tracked yet.")
    @ApiResponse(responseCode = "200", description = "Profile found or imported")
    @ApiResponse(responseCode = "400", description = "Missing server for an untracked player")
    @ApiResponse(responseCode = "404", description = "Account or summoner not found")
    @GetMapping("/{puuid}")
    public SummonerProfileResponse getProfileByPuuid(
            @PathVariable @Pattern(regexp = PUUID_PATTERN) String puuid,
            @Parameter(description = "Server code, e.g. LAN") @RequestParam(required = false) @Size(max = 8)
                    String server) {
        return service.getProfileByPuuid(puuid, server);
    }

    @Operation(
            summary = "Refresh a profile from the Riot API",
            description = "Returns the stored profile unchanged when it was refreshed within the cooldown.")
    @ApiResponse(responseCode = "200", description = "Profile refreshed (or still within the cooldown)")
    @ApiResponse(responseCode = "404", description = "Profile not tracked yet")
    @PostMapping("/{puuid}/refresh")
    public SummonerProfileResponse refresh(@PathVariable @Pattern(regexp = PUUID_PATTERN) String puuid) {
        return service.refresh(puuid);
    }

    @Operation(summary = "Champion masteries of a profile, highest points first")
    @ApiResponse(responseCode = "200", description = "Masteries (empty when none)")
    @ApiResponse(responseCode = "404", description = "Profile not tracked yet")
    @GetMapping("/{puuid}/masteries")
    public List<ChampionMasteryResponse> getMasteries(
            @PathVariable @Pattern(regexp = PUUID_PATTERN) String puuid,
            @Parameter(description = "Maximum number of champions") @RequestParam(defaultValue = "10") @Min(1)
                    @Max(200)
                    int limit) {
        return service.getMasteries(puuid, limit);
    }
}
