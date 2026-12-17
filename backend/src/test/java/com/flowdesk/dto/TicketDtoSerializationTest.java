package com.flowdesk.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketDtoSerializationTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void serializesBigIntIdentifiersAsStrings() throws Exception {
        long ticketId = 2133572894656213000L;
        long requesterId = 2133570308465143810L;

        TicketDtos.TicketView ticket = new TicketDtos.TicketView(
                ticketId, "FD-20261217-ABC123", "Cannot open detail", "Description", "IT",
                "HIGH", "NEW", requesterId, "Requester", null, null,
                null, null, null, null, null, null, false, false);

        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsBytes(ticket));
        assertTrue(json.get("id").isTextual());
        assertEquals(Long.toString(ticketId), json.get("id").asText());
        assertTrue(json.get("requesterId").isTextual());
        assertEquals(Long.toString(requesterId), json.get("requesterId").asText());
    }

    @Test
    void serializesOtherDatabaseIdsAsStrings() throws Exception {
        long userId = 2133570308465143810L;
        OtherDtos.UserView user = new OtherDtos.UserView(userId, "agent", "Agent", null, "AGENT", true);

        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsBytes(user));
        assertTrue(json.get("id").isTextual());
        assertEquals(Long.toString(userId), json.get("id").asText());
    }
}
