package com.vivascruz.nexotracker.summoner;

import com.vivascruz.nexotracker.summoner.dto.SummonerProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint used by the current frontend. Returns the same profile as
 * {@code GET /summoners/{server}/{gameName}/{tagLine}} (a superset of its former JSON).
 *
 * @deprecated remove once the frontend calls {@link SummonerController}.
 */
@Deprecated
@RestController
@RequestMapping("/summoner")
@Tag(name = "Summoners")
public class LegacySummonerController {

    private final SummonerService service;

    public LegacySummonerController(SummonerService service) {
        this.service = service;
    }

    @Operation(summary = "Deprecated: use GET /summoners/{server}/{gameName}/{tagLine}", deprecated = true)
    @GetMapping("/getSummonerByTag")
    public SummonerProfileResponse getByRiotId(
            @RequestParam @NotBlank @Size(max = 64) String name,
            @RequestParam @NotBlank @Size(max = 16) String tag,
            @RequestParam @NotBlank String server) {
        return service.getProfile(name, tag, server);
    }
}
