package io.github.anazalu.qa.core.data;

import java.util.UUID;

/**
 * Generates unique test data so parallel runs and reruns never collide.
 * Never use real personal data or real payment details in tests or reports.
 */
public final class TestData {

    private TestData() {
    }

    public static String uniqueId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public static String uniqueEmail() {
        return "qa+" + uniqueId() + "@example.test";
    }

    /** Meets common password rules: upper case, lower case, digit and symbol. */
    public static String password() {
        return "Qa!" + uniqueId() + "x7";
    }
}
