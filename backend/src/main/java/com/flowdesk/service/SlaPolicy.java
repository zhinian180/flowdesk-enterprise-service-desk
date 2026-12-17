package com.flowdesk.service;

import java.time.Duration;

/** Configurable demo SLA policy; business hours/calendar holidays are intentionally not modelled yet. */
public final class SlaPolicy {
    private SlaPolicy() { }
    public static Duration firstResponse(String priority) {
        return switch (priority) { case "URGENT" -> Duration.ofMinutes(15); case "HIGH" -> Duration.ofHours(1); case "LOW" -> Duration.ofHours(8); default -> Duration.ofHours(4); };
    }
    public static Duration resolution(String priority) {
        return switch (priority) { case "URGENT" -> Duration.ofHours(4); case "HIGH" -> Duration.ofHours(8); case "LOW" -> Duration.ofHours(72); default -> Duration.ofHours(24); };
    }
}
