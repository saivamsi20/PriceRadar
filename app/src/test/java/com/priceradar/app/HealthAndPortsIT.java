package com.priceradar.app;

import static org.assertj.core.api.Assertions.assertThat;

import com.priceradar.testsupport.Covers;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Covers("US-T001")
class HealthAndPortsIT {

    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16.16-alpine3.25");
    private static ConfigurableApplicationContext app;
    private static long startedAt;

    @BeforeAll
    static void start() {
        POSTGRES.start();
        startedAt = System.nanoTime();
        app = new SpringApplicationBuilder(PriceRadarApplication.class)
                .profiles("test")
                .run(
                        "--server.port=0",
                        "--management.server.port=0",
                        "--spring.datasource.url=" + POSTGRES.getJdbcUrl(),
                        "--spring.datasource.username=" + POSTGRES.getUsername(),
                        "--spring.datasource.password=" + POSTGRES.getPassword());
    }

    @AfterAll
    static void stop() {
        if (app != null) {
            app.close();
        }
        POSTGRES.stop();
    }

    @Test
    void healthIsUpOnManagementPortWithin60Seconds() throws Exception {
        var response = get("local.management.port", "/actuator/health");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"").doesNotContain("components");
        assertThat(Duration.ofNanos(System.nanoTime() - startedAt)).isLessThan(Duration.ofSeconds(60));
    }

    @Test
    void healthIsNotOnApplicationPort() throws Exception {
        assertThat(get("local.server.port", "/actuator/health").statusCode()).isEqualTo(404);
    }

    @Test
    void onlyAllowedEndpointsAreExposed() throws Exception {
        assertThat(get("local.management.port", "/actuator/prometheus").statusCode()).isEqualTo(200);
        assertThat(get("local.management.port", "/actuator/env").statusCode()).isEqualTo(404);
    }

    private static HttpResponse<String> get(String portProperty, String path) throws IOException, InterruptedException {
        var port = app.getEnvironment().getRequiredProperty(portProperty);
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .build();
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }
}
