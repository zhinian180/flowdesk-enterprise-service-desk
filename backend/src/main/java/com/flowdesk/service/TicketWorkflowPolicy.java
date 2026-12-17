package com.flowdesk.service;

import java.util.Map;
import java.util.Set;

/** Explicit state-machine policy: every transition must be intentionally permitted. */
public final class TicketWorkflowPolicy {
    private TicketWorkflowPolicy() { }
    private static final Map<String, Set<String>> STAFF_TRANSITIONS = Map.of(
            "NEW", Set.of("ASSIGNED", "IN_PROGRESS"),
            "ASSIGNED", Set.of("IN_PROGRESS"),
            "IN_PROGRESS", Set.of("PENDING_CUSTOMER", "RESOLVED"),
            "PENDING_CUSTOMER", Set.of("IN_PROGRESS", "RESOLVED"),
            "RESOLVED", Set.of("IN_PROGRESS", "CLOSED"),
            "CLOSED", Set.of("IN_PROGRESS"));

    public static boolean allows(String from, String to, String role) {
        if (from == null || to == null || role == null) return false;
        if ("REQUESTER".equals(role)) return "RESOLVED".equals(from) && "CLOSED".equals(to);
        if (!Set.of("ADMIN", "AGENT").contains(role)) return false;
        return STAFF_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }
}
