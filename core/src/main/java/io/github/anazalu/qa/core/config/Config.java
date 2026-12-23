package io.github.anazalu.qa.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Reads test settings. For every key the first non-blank value wins:
 * <ol>
 *   <li>JVM system property, e.g. {@code -Dbase.url=https://...}</li>
 *   <li>Environment variable, e.g. {@code BASE_URL} (dots and dashes become underscores)</li>
 *   <li>{@code config/<env>.properties} on the classpath, where env comes from
 *       {@code -Denv} or the {@code TEST_ENV} variable (default: {@code test})</li>
 * </ol>
 * Keep secrets (passwords, tokens) out of the properties files; pass them as CI secrets.
 */
public final class Config {

    public static final String BASE_URL = "base.url";
    public static final String API_BASE_URL = "api.base.url";
    public static final String BROWSER = "browser";
    public static final String HEADLESS = "headless";
    public static final String DEVICE = "device";
    public static final String LOCALE = "locale";
    public static final String TIMEOUT_MS = "timeout.ms";
    public static final String APPIUM_URL = "appium.url";
    /** true: the tests start and stop their own Appium server instead of using appium.url. */
    public static final String APPIUM_START = "appium.start";
    /** Optional path to Appium's index.js, for a server the tests start. */
    public static final String APPIUM_JS = "appium.js";
    /** Optional APPIUM_HOME (where Appium keeps its drivers), for a server the tests start. */
    public static final String APPIUM_HOME = "appium.home";
    /** Android SDK folder (also read from the ANDROID_HOME variable), for a server the tests start. */
    public static final String ANDROID_HOME = "android.home";
    public static final String PLATFORM = "platform";
    public static final String UDID = "udid";

    private static final String DEFAULT_ENV = "test";
    private static final Properties FILE_VALUES = load(env());

    private Config() {
    }

    public static String env() {
        String fromProperty = System.getProperty("env");
        if (notBlank(fromProperty)) {
            return fromProperty.trim();
        }
        String fromVariable = System.getenv("TEST_ENV");
        return notBlank(fromVariable) ? fromVariable.trim() : DEFAULT_ENV;
    }

    public static Optional<String> find(String key) {
        String value = System.getProperty(key);
        if (notBlank(value)) {
            return Optional.of(value.trim());
        }
        value = System.getenv(toEnvName(key));
        if (notBlank(value)) {
            return Optional.of(value.trim());
        }
        value = FILE_VALUES.getProperty(key);
        if (notBlank(value)) {
            return Optional.of(value.trim());
        }
        return Optional.empty();
    }

    public static boolean isSet(String key) {
        return find(key).isPresent();
    }

    public static String get(String key) {
        return find(key).orElseThrow(() -> new IllegalStateException(
                "Missing setting '" + key + "'. Set -D" + key + ", the " + toEnvName(key)
                        + " variable, or add it to config/" + env() + ".properties"));
    }

    public static String get(String key, String defaultValue) {
        return find(key).orElse(defaultValue);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return find(key).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        return find(key).map(Integer::parseInt).orElse(defaultValue);
    }

    static String toEnvName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    private static Properties load(String env) {
        String path = "config/" + env + ".properties";
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Config file not found on the classpath: " + path);
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
        return properties;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}
