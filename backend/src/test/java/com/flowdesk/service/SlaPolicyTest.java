package com.flowdesk.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SlaPolicyTest {
    @Test void urgentHasShortestServiceTargets() {
        assertEquals(15, SlaPolicy.firstResponse("URGENT").toMinutes());
        assertEquals(240, SlaPolicy.resolution("URGENT").toMinutes());
    }
    @Test void lowPriorityHasLongestServiceTargets() {
        assertEquals(480, SlaPolicy.firstResponse("LOW").toMinutes());
        assertEquals(4320, SlaPolicy.resolution("LOW").toMinutes());
    }
    @Test void defaultsToMediumTargets() {
        assertEquals(240, SlaPolicy.firstResponse("MEDIUM").toMinutes());
        assertEquals(1440, SlaPolicy.resolution("MEDIUM").toMinutes());
    }
}
