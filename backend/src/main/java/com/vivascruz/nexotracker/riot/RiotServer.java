package com.vivascruz.nexotracker.riot;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * League of Legends servers supported by NexoTracker.
 *
 * <p>Each server knows its platform host (summoner-v4, league-v4, champion-mastery-v4) and the regional
 * hosts used by account-v1 and match-v5. account-v1 only exposes AMERICAS, ASIA and EUROPE, so the SEA
 * servers (OC, SG, TW, VN) resolve Riot IDs through ASIA while their matches live in SEA.
 */
public enum RiotServer {
    BR("br1", Region.AMERICAS, Region.AMERICAS),
    EUN("eun1", Region.EUROPE, Region.EUROPE),
    EUW("euw1", Region.EUROPE, Region.EUROPE),
    JP("jp1", Region.ASIA, Region.ASIA),
    KR("kr", Region.ASIA, Region.ASIA),
    LAN("la1", Region.AMERICAS, Region.AMERICAS),
    LAS("la2", Region.AMERICAS, Region.AMERICAS),
    ME("me1", Region.EUROPE, Region.EUROPE),
    NA("na1", Region.AMERICAS, Region.AMERICAS),
    OC("oc1", Region.ASIA, Region.SEA),
    RU("ru", Region.EUROPE, Region.EUROPE),
    SG("sg2", Region.ASIA, Region.SEA),
    TR("tr1", Region.EUROPE, Region.EUROPE),
    TW("tw2", Region.ASIA, Region.SEA),
    VN("vn2", Region.ASIA, Region.SEA);

    private static final String HOST_TEMPLATE = "https://%s.api.riotgames.com";

    private final String platform;
    private final Region accountRegion;
    private final Region matchRegion;

    RiotServer(String platform, Region accountRegion, Region matchRegion) {
        this.platform = platform;
        this.accountRegion = accountRegion;
        this.matchRegion = matchRegion;
    }

    /** Base URL of the platform routing value, e.g. {@code https://la1.api.riotgames.com}. */
    public String platformHost() {
        return HOST_TEMPLATE.formatted(platform);
    }

    /** Base URL of the regional routing value used by account-v1, e.g. {@code https://americas.api.riotgames.com}. */
    public String accountHost() {
        return HOST_TEMPLATE.formatted(accountRegion.host());
    }

    /** Base URL of the regional routing value used by match-v5, e.g. {@code https://sea.api.riotgames.com}. */
    public String matchHost() {
        return HOST_TEMPLATE.formatted(matchRegion.host());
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

    /** Resolves a platform id such as {@code "LA1"}, the prefix of every match id ({@code LA1_1234567890}). */
    public static RiotServer fromPlatform(String platformId) {
        String normalized = platformId == null ? "" : platformId.trim();
        return Arrays.stream(values())
                .filter(server -> server.platform.equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unsupported platform '%s'.".formatted(normalized)));
    }

    private static String supportedCodes() {
        return Arrays.stream(values()).map(Enum::name).collect(Collectors.joining(", "));
    }

    enum Region {
        AMERICAS,
        ASIA,
        EUROPE,
        SEA;

        String host() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
