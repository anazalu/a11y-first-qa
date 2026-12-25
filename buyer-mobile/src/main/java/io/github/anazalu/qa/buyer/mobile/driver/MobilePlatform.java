package io.github.anazalu.qa.buyer.mobile.driver;

import java.util.Locale;

public enum MobilePlatform {
    ANDROID,
    IOS;

    public static MobilePlatform fromName(String name) {
        return valueOf(name.trim().toUpperCase(Locale.ROOT));
    }
}
