package fr.stageflow.config;

import fr.stageflow.security.ActeurArgumentResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;
import java.util.List;

/**
 * Configuration générale de l'application web.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ActeurArgumentResolver acteurArgumentResolver;

    public WebConfig(ActeurArgumentResolver acteurArgumentResolver) {
        this.acteurArgumentResolver = acteurArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(acteurArgumentResolver);
    }

    @Bean
    public Clock horloge() {
        return Clock.systemDefaultZone();
    }
}
