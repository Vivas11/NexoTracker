package com.vivascruz.nexotracker.riot;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * League of Legends servers supported by NexoTracker.
 *
 * <p>Each server knows its platform host (summoner-v4, league-v4...) and the regional host used by
 * account-v1. account-v1 only exposes AMERICAS, ASIA and EUROPE, so the SEA servers (OC, SG, TW, VN)
 * resolve Riot IDs through ASIA.
 */
public enum RiotServer {
    BR("br1", Region.AMERICAS),
    EUN("eun1", Region.EUROPE),
    EUW("euw1", Region.EUROPE),
    JP("jp1", Region.ASIA),
    KR("kr", Region.ASIA),
    LAN("la1", Region.AMERICAS),
    LAS("la2", Region.AMERICAS),
    ME("me1", Region.EUROPE),
    NA("na1", Region.AMERICAS),
    OC("oc1", Region.ASIA),
    RU("ru", Region.EUROPE),
    SG("sg2", Region.ASIA),
    TR("tr1", Region.EUROPE),
    TW("tw2", Region.ASIA),
    VN("vn2", Region.ASIA);

    private static final String HOST_TEMPLATE = "https://%s.api.riotgames.com";

    private final String platform;
    private final Region accountRegion;

    RiotServer(String platform, Region accountRegion) {
        this.platform = platform;
        this.accountRegion = accountRegion;
    }

    /** Base URL of the platform routing value, e.g. {@code https://la1.api.riotgames.com}. */
    public String platformHost() {
        return HOST_TEMPLATE.formatted(platform);
    }

    /** Base URL of the regional routing value used by account-v1, e.g. {@code https://americas.api.riotgames.com}. */
    public String accountHost() {
        return HOST_TEMPLATE.formatted(accountRegion.name().toLowerCase(Locale.ROOT));
    }

    /** Resolves a server code such as {@code "LAN"} or {@code "lan"}. */
    public static RiotServer fromCode(String code) {
        String normalized = code == null ? "" : code.trim();
        return Arrays.stream(values())
                .filter(server -> server.name().equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unsupported server '%s'. Supported: %s"
                        .formatted(normalized, supportedCodes())));
    }

    private static String supportedCodes() {
        return Arrays.stream(values()).map(Enum::name).collect(Collectors.joining(", "));
    }

    enum Region {
        AMERICAS,
        ASIA,
        EUROPE
    }
}
