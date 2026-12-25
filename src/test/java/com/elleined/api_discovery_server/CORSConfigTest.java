package com.elleined.api_discovery_server;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class CORSConfigTest {

    private static class CapturingCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> getCapturedConfigurations() {
            return getCorsConfigurations();
        }
    }

    @Test
    void addCorsMappingsRegistersConfiguredOriginsAndMethods() {
        // Arrange
        CORSConfig config = new CORSConfig("http://localhost:3000,http://localhost:5173");
        CapturingCorsRegistry registry = new CapturingCorsRegistry();

        // Act
        config.addCorsMappings(registry);

        // Assert
        Map<String, CorsConfiguration> configurations = registry.getCapturedConfigurations();
        assertThat(configurations).containsKey("/**");

        CorsConfiguration cors = configurations.get("/**");
        assertThat(cors.getAllowedOrigins()).containsExactly("http://localhost:3000", "http://localhost:5173");
        assertThat(cors.getAllowedMethods()).containsExactly(
                HttpMethod.GET.name(),
                HttpMethod.OPTIONS.name()
        );
        assertThat(cors.getAllowedHeaders()).containsExactly("*");
        assertThat(cors.getAllowCredentials()).isTrue();
        assertThat(cors.getMaxAge()).isEqualTo(3600L);
    }

    @Test
    void addCorsMappings_trimsWhitespaceAndIgnoresBlankEntries() {
        // Arrange
        CORSConfig config = new CORSConfig(" https://a.example.com , , https://b.example.com , ");
        CapturingCorsRegistry registry = new CapturingCorsRegistry();

        // Act
        config.addCorsMappings(registry);

        // Assert
        CorsConfiguration cors = registry.getCapturedConfigurations().get("/**");
        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).containsExactly("https://a.example.com", "https://b.example.com");
    }

    @Test
    void addCorsMappings_singleOrigin_registersOnlyThatOrigin() {
        // Arrange
        CORSConfig config = new CORSConfig("https://portal.example.com");
        CapturingCorsRegistry registry = new CapturingCorsRegistry();

        // Act
        config.addCorsMappings(registry);

        // Assert
        CorsConfiguration cors = registry.getCapturedConfigurations().get("/**");
        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).containsExactly("https://portal.example.com");
    }

    @Test
    void addCorsMappings_blankOrigins_registersEmptyAllowedOrigins() {
        // Arrange
        CORSConfig config = new CORSConfig("   ,  ");
        CapturingCorsRegistry registry = new CapturingCorsRegistry();

        // Act
        config.addCorsMappings(registry);

        // Assert
        CorsConfiguration cors = registry.getCapturedConfigurations().get("/**");
        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).isEmpty();
    }

    @Test
    void addCorsMappings_nullRegistry_throwsNullPointerException() {
        // Arrange
        CORSConfig config = new CORSConfig("http://localhost:3000");

        // Act
        Throwable thrown = catchThrowable(() -> config.addCorsMappings(null));

        // Assert
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
