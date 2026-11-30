package com.vivascruz.nexotracker.status;

import com.vivascruz.nexotracker.status.dto.ServerStatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Server status", description = "Maintenances and incidents (lol-status-v4)")
public class ServerStatusController {

    private final ServerStatusService service;

    public ServerStatusController(ServerStatusService service) {
        this.service = service;
    }

    @Operation(summary = "Maintenances and incidents of a server")
    @ApiResponse(responseCode = "200", description = "Server status")
    @ApiResponse(responseCode = "400", description = "Unsupported server or locale")
    @GetMapping("/servers/{server}/status")
    public ServerStatusResponse getStatus(
            @Parameter(description = "Server code", example = "LAN") @PathVariable @NotBlank String server,
            @Parameter(description = "Riot locale of the texts", example = "es_MX")
                    @RequestParam(defaultValue = ServerStatusService.FALLBACK_LOCALE)
                    @Pattern(regexp = "^[a-z]{2}_[A-Z]{2}$")
                    String locale) {
        return service.getStatus(server, locale);
    }
}
