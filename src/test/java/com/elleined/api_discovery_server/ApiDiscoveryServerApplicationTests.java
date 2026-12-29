package com.elleined.api_discovery_server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "logging.level.com.netflix.discovery.shared.transport.jersey3.EurekaJersey3ClientImpl=OFF"
)
class ApiDiscoveryServerApplicationTests {

    @Autowired
    private Environment environment;

    @Test
    void contextLoadsAsStandaloneEurekaServer() {
        assertThat(environment.getProperty("spring.application.name"))
                .isEqualTo("api-discovery-server");
        assertThat(environment.getProperty("eureka.client.register-with-eureka", Boolean.class))
                .isFalse();
        assertThat(environment.getProperty("eureka.client.fetch-registry", Boolean.class))
                .isFalse();
    }
}
