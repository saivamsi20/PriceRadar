package com.priceradar.platform.adapter.in.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.priceradar.testsupport.Covers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

@Covers("US-T001")
class TypedConfigTest {

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withUserConfiguration(PlatformConfiguration.class);

    @Test
    void missingKeyFailsAndIsNamed() {
        runner.run(context -> assertThat(description(context.getStartupFailure()))
                .contains("priceradar.public-base-url"));
    }

    @Test
    void badValueIsNotEchoed() {
        runner.withPropertyValues("priceradar.public-base-url=ht tp://do-not-print")
                .run(context -> assertThat(description(context.getStartupFailure()))
                        .contains("priceradar.public-base-url")
                        .doesNotContain("do-not-print"));
    }

    private static String description(Throwable failure) {
        return new ConfigFailureAnalyzer().analyze(failure).getDescription();
    }
}
