package io.github.anazalu.qa.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ConfigTest {

    @Test
    void mapsKeysToEnvironmentVariableNames() {
        assertThat(Config.toEnvName("api.base.url")).isEqualTo("API_BASE_URL");
        assertThat(Config.toEnvName("timeout.ms")).isEqualTo("TIMEOUT_MS");
    }

    @Test
    void systemPropertyOverridesFileValue() {
        System.setProperty("browser", "webkit");
        try {
            assertThat(Config.get(Config.BROWSER)).isEqualTo("webkit");
        } finally {
            System.clearProperty("browser");
        }
    }

    @Test
    void blankValuesCountAsNotSet() {
        assertThat(Config.find("setting.that.does.not.exist")).isEmpty();
        assertThat(Config.getInt(Config.TIMEOUT_MS, 1)).isPositive();
    }
}
