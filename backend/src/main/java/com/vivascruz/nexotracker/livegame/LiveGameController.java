package com.vivascruz.nexotracker.livegame;

import com.vivascruz.nexotracker.livegame.dto.LiveGameResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Live game", description = "Game in progress (spectator-v5)")
public class LiveGameController {

    private final LiveGameService service;

    public LiveGameController(LiveGameService service) {
        this.service = service;
    }

    @Operation(summary = "Game a tracked profile is playing right now")
    @ApiResponse(responseCode = "200", description = "The player is in a game")
    @ApiResponse(responseCode = "204", description = "The player is not in a game")
    @ApiResponse(responseCode = "404", description = "Profile not tracked yet")
    @GetMapping("/summoners/{puuid}/live-game")
    public ResponseEntity<LiveGameResponse> getLiveGame(@PathVariable @Pattern(regexp = "^[A-Za-z0-9_-]{1,100}$") String puuid) {
        return service.getLiveGame(puuid)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
