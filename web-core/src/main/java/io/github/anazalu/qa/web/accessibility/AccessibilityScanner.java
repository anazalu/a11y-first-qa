package io.github.anazalu.qa.buyer.web.accessibility;

import com.deque.html.axecore.playwright.AxeBuilder;
import com.deque.html.axecore.results.AxeResults;
import com.microsoft.playwright.Page;
import java.util.List;

/**
 * Runs axe-core against the current page with WCAG 2.0, 2.1 and 2.2 level A and AA rules.
 * Automated scans catch only part of WCAG issues; keyboard, screen-reader (TalkBack, VoiceOver),
 * zoom and reflow checks still need the manual accessibility test plan.
 */
public final class AccessibilityScanner {

    public static final List<String> WCAG_AA_TAGS =
            List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa");

    private AccessibilityScanner() {
    }

    public static AccessibilityReport scan(Page page) {
        AxeResults results = new AxeBuilder(page)
                .withTags(WCAG_AA_TAGS)
                .analyze();
        return new AccessibilityReport(page.url(), results.getViolations());
    }
}
