package com.priceradar.platform.api;

import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Settings shared by all modules. */
@Validated
@ConfigurationProperties("priceradar")
public record PlatformProperties(@NotNull URI publicBaseUrl) {}
