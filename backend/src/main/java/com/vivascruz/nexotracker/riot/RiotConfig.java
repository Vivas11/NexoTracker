package com.vivascruz.nexotracker.riot;

import java.net.http.HttpClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** HTTP client used to call the Riot Games API: authentication header and timeouts in one place. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(RiotProperties.class)
public class RiotConfig {

    static final String API_KEY_HEADER = "X-Riot-Token";

    @Bean
    RestClient riotRestClient(RiotProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());
        return RestClient.builder()
                .requestFactory(requestFactory)
                .defaultHeader(API_KEY_HEADER, properties.apiKey())
                .build();
    }
}
