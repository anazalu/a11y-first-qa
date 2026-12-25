package io.github.anazalu.qa.buyer.mobile.driver;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.github.anazalu.qa.core.config.Config;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The Appium server of a test run.
 * <ul>
 *   <li>{@code appium.start=true}: the tests start their own Appium on a free port before the first scenario
 *       and stop it after the last one (MobileHooks). It never clashes with a server you run yourself,
 *       for example for Appium Inspector.</li>
 *   <li>Otherwise the tests use the server at {@code appium.url}, for example a device lab.</li>
 * </ul>
 * Optional, for a started server: {@code appium.js} (Appium's index.js; default: found through "npm root -g")
 * {@code appium.home} (APPIUM_HOME, where Appium keeps its drivers; default: ~/.appium) and
 * {@code android.home} (the Android SDK; also read from the ANDROID_HOME variable, which Appium needs for adb).
 * Appium's log is written to build/appium/appium.log. Android Chrome needs a Chromedriver that matches
 * the device's Chrome; the server may download one (chromedriver_autodownload).
 */
public final class AppiumServer {

    private static final Logger LOG = LoggerFactory.getLogger(AppiumServer.class);
    private static final Path LOG_FILE = Path.of("build", "appium", "appium.log");

    private static AppiumDriverLocalService service;

    private AppiumServer() {
    }

    public static boolean startedByTests() {
        return Config.getBoolean(Config.APPIUM_START, false);
    }

    /** Starts the server if appium.start=true. Does nothing if it is already running or not wanted. */
    public static synchronized void start() {
        if (!startedByTests() || service != null) {
            return;
        }
        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "uiautomator2:chromedriver_autodownload")
                .withLogFile(logFile())
                .withTimeout(Duration.ofSeconds(60));
        Config.find(Config.APPIUM_JS).ifPresent(js -> builder.withAppiumJS(new File(js)));
        Map<String, String> environment = new HashMap<>();
        Config.find(Config.APPIUM_HOME).ifPresent(home -> environment.put("APPIUM_HOME", home));
        Config.find(Config.ANDROID_HOME).ifPresent(sdk -> environment.put("ANDROID_HOME", sdk));
        builder.withEnvironment(environment);

        AppiumDriverLocalService started = AppiumDriverLocalService.buildService(builder);
        started.start();
        service = started;
        LOG.info("Appium started at {}, log: {}", service.getUrl(), LOG_FILE.toAbsolutePath());
    }

    /** The URL of the server the tests started, or appium.url. */
    public static synchronized URL url() {
        if (service != null) {
            return service.getUrl();
        }
        if (startedByTests()) {
            throw new IllegalStateException("appium.start=true, but the Appium server is not running. See "
                    + LOG_FILE.toAbsolutePath());
        }
        String url = Config.get(Config.APPIUM_URL);
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("Invalid appium.url: " + url, e);
        }
    }

    public static synchronized void stop() {
        if (service == null) {
            return;
        }
        try {
            service.stop();
            LOG.info("Appium stopped");
        } finally {
            service = null;
        }
    }

    private static File logFile() {
        try {
            Files.createDirectories(LOG_FILE.getParent());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create " + LOG_FILE.getParent(), e);
        }
        return LOG_FILE.toFile();
    }
}
