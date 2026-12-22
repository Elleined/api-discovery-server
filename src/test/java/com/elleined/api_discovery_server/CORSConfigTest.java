package com.elleined.api_discovery_server;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CORSConfigTest {

    private static class CapturingCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> getCapturedConfigurations() {
            return getCorsConfigurations();
        }
    }

    @Test
    void addCorsMappingsRegistersConfiguredOriginsAndMethods() {
        String[] origins = {"http://localhost:3000", "http://localhost:5173"};
        CORSConfig config = new CORSConfig(origins);
        CapturingCorsRegistry registry = new CapturingCorsRegistry();

        config.addCorsMappings(registry);

        Map<String, CorsConfiguration> configurations = registry.getCapturedConfigurations();
        assertThat(configurations).containsKey("/**");

        CorsConfiguration cors = configurations.get("/**");
        assertThat(cors.getAllowedOrigins()).containsExactly("http://localhost:3000", "http://localhost:5173");
        assertThat(cors.getAllowedMethods()).containsExactly(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.OPTIONS.name()
        );
        assertThat(cors.getAllowedHeaders()).containsExactly("*");
        assertThat(cors.getAllowCredentials()).isTrue();
        assertThat(cors.getMaxAge()).isEqualTo(3600L);
    }
}
