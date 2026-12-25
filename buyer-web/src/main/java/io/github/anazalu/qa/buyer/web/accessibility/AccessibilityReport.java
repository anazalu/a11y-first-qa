package io.github.anazalu.qa.buyer.web.accessibility;

import com.deque.html.axecore.results.Rule;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Result of one accessibility scan. Policy: critical and serious violations fail the test;
 * moderate and minor ones are reported in the summary and tracked, but do not block.
 */
public record AccessibilityReport(String url, List<Rule> violations) {

    private static final Set<String> BLOCKING_IMPACTS = Set.of("critical", "serious");

    public List<Rule> blocking() {
        return violations.stream()
                .filter(rule -> BLOCKING_IMPACTS.contains(rule.getImpact()))
                .collect(Collectors.toList());
    }

    public String summary() {
        if (violations.isEmpty()) {
            return "No accessibility violations on " + url;
        }
        return violations.stream()
                .map(rule -> String.format("[%s] %s: %s (%d element(s)) %s",
                        rule.getImpact(), rule.getId(), rule.getHelp(),
                        rule.getNodes() == null ? 0 : rule.getNodes().size(), rule.getHelpUrl()))
                .collect(Collectors.joining(System.lineSeparator(),
                        "Accessibility violations on " + url + ":" + System.lineSeparator(), ""));
    }

    public void assertNoBlockingViolations() {
        if (!blocking().isEmpty()) {
            throw new AssertionError(summary());
        }
    }
}
