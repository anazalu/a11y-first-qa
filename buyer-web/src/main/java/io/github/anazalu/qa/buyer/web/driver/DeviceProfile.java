package io.github.anazalu.qa.buyer.web.driver;

import com.microsoft.playwright.Browser;
import java.util.Locale;

/**
 * Device emulation profiles. Playwright Java has no built-in device registry like the
 * JavaScript version, so the values (taken from Playwright's device list) live here.
 * Emulation checks responsive layout; it does not replace real devices (see the buyer-mobile module).
 * For the real Safari engine, run iphone-13 with -Dbrowser=webkit.
 */
public enum DeviceProfile {

    DESKTOP(1366, 768, 1.0, false, null),

    IPHONE_13(390, 664, 3.0, true,
            "Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 "
                    + "(KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1"),

    PIXEL_7(412, 839, 2.625, true,
            "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");

    private final int width;
    private final int height;
    private final double scaleFactor;
    private final boolean mobile;
    private final String userAgent;

    DeviceProfile(int width, int height, double scaleFactor, boolean mobile, String userAgent) {
        this.width = width;
        this.height = height;
        this.scaleFactor = scaleFactor;
        this.mobile = mobile;
        this.userAgent = userAgent;
    }

    /** Accepts names like "pixel-7", "iphone_13", "desktop", or "mobile" (Pixel 7). */
    public static DeviceProfile fromName(String name) {
        String normalized = name.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        if (normalized.equals("MOBILE")) {
            return PIXEL_7;
        }
        return valueOf(normalized);
    }

    public boolean isMobile() {
        return mobile;
    }

    Browser.NewContextOptions contextOptions(String browserName) {
        Browser.NewContextOptions options = new Browser.NewContextOptions()
                .setViewportSize(width, height)
                .setDeviceScaleFactor(scaleFactor);
        if (userAgent != null) {
            options.setUserAgent(userAgent);
        }
        // Firefox does not support mobile emulation flags; it still gets the phone viewport.
        if (mobile && !"firefox".equals(browserName)) {
            options.setIsMobile(true).setHasTouch(true);
        }
        return options;
    }
}
