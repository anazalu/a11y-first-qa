package io.github.anazalu.qa.buyer.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

/** A delivery slot. "free" is the number of orders that still fit in. Times are UTC, like "2026-12-28T07:00:00Z". */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Slot(long id, String start, String end, int capacity, int free) {

    public boolean isFree() {
        return free > 0;
    }

    public boolean startsAfter(Instant time) {
        return Instant.parse(start).isAfter(time);
    }
}
