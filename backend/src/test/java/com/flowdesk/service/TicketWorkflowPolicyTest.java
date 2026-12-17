package com.flowdesk.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TicketWorkflowPolicyTest {
    @Test void staffCanAdvanceHappyPath() {
        assertTrue(TicketWorkflowPolicy.allows("NEW", "ASSIGNED", "AGENT"));
        assertTrue(TicketWorkflowPolicy.allows("ASSIGNED", "IN_PROGRESS", "AGENT"));
        assertTrue(TicketWorkflowPolicy.allows("IN_PROGRESS", "RESOLVED", "AGENT"));
        assertTrue(TicketWorkflowPolicy.allows("RESOLVED", "CLOSED", "ADMIN"));
    }
    @Test void requesterCanOnlyCloseResolvedTicket() {
        assertTrue(TicketWorkflowPolicy.allows("RESOLVED", "CLOSED", "REQUESTER"));
        assertFalse(TicketWorkflowPolicy.allows("NEW", "IN_PROGRESS", "REQUESTER"));
        assertFalse(TicketWorkflowPolicy.allows("CLOSED", "IN_PROGRESS", "REQUESTER"));
    }
    @Test void invalidTransitionsAreRejected() {
        assertFalse(TicketWorkflowPolicy.allows("NEW", "CLOSED", "AGENT"));
        assertFalse(TicketWorkflowPolicy.allows("IN_PROGRESS", "NEW", "ADMIN"));
        assertFalse(TicketWorkflowPolicy.allows("NEW", "ASSIGNED", "UNKNOWN"));
    }
}
