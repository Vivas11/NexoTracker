package com.vivascruz.nexotracker.riot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import org.junit.jupiter.api.Test;

class RiotServerTest {

    @Test
    void resolvesCodesIgnoringCaseAndSpaces() {
        assertThat(RiotServer.fromCode("LAN")).isEqualTo(RiotServer.LAN);
        assertThat(RiotServer.fromCode(" euw ")).isEqualTo(RiotServer.EUW);
    }

    @Test
    void rejectsUnknownOrMissingCodes() {
        assertThatThrownBy(() -> RiotServer.fromCode("PBE"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("PBE")
                .hasMessageContaining("LAN");
        assertThatThrownBy(() -> RiotServer.fromCode(null)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void resolvesPlatformIdsOfMatchIds() {
        assertThat(RiotServer.fromPlatform("LA1")).isEqualTo(RiotServer.LAN);
        assertThat(RiotServer.fromPlatform("KR")).isEqualTo(RiotServer.KR);
        assertThat(RiotServer.fromPlatform("eun1")).isEqualTo(RiotServer.EUN);
        assertThatThrownBy(() -> RiotServer.fromPlatform("XX9")).isInstanceOf(BadRequestException.class);
    }

    @Test
    void buildsPlatformAccountAndMatchHosts() {
        assertThat(RiotServer.LAN.platformHost()).isEqualTo("https://la1.api.riotgames.com");
        assertThat(RiotServer.LAN.accountHost()).isEqualTo("https://americas.api.riotgames.com");
        assertThat(RiotServer.LAN.matchHost()).isEqualTo("https://americas.api.riotgames.com");
        assertThat(RiotServer.EUW.accountHost()).isEqualTo("https://europe.api.riotgames.com");
        assertThat(RiotServer.KR.platformHost()).isEqualTo("https://kr.api.riotgames.com");
        assertThat(RiotServer.KR.matchHost()).isEqualTo("https://asia.api.riotgames.com");
    }

    @Test
    void seaServersResolveRiotIdsThroughAsiaAndMatchesThroughSea() {
        for (RiotServer server : new RiotServer[] {RiotServer.OC, RiotServer.SG, RiotServer.TW, RiotServer.VN}) {
            assertThat(server.accountHost()).isEqualTo("https://asia.api.riotgames.com");
            assertThat(server.matchHost()).isEqualTo("https://sea.api.riotgames.com");
        }
    }
}
