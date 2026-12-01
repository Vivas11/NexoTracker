package com.vivascruz.nexotracker.common.config;

import com.vivascruz.nexotracker.NexotrackerApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Prefixes every application {@link RestController} with {@code app.api.base-path} ({@code /api}).
 *
 * <p>Controllers declare only their resource path ({@code @RequestMapping("/summoners")}), while
 * infrastructure endpoints (Actuator, Swagger UI, OpenAPI document) keep their default paths. The
 * prefix lets the frontend proxy (nginx, {@code ng serve}) route {@code /api/**} to the backend.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ApiProperties.class)
public class WebConfig implements WebMvcConfigurer {

    private final ApiProperties apiProperties;

    public WebConfig(ApiProperties apiProperties) {
        this.apiProperties = apiProperties;
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix(
                apiProperties.basePath(),
                HandlerTypePredicate.forBasePackageClass(NexotrackerApplication.class)
                        .and(HandlerTypePredicate.forAnnotation(RestController.class)));
    }
}
