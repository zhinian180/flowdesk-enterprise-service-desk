package com.flowdesk.messaging;

public record TicketEvent(String eventType, Long ticketId, String ticketNo, Long actorId,
                          Long targetUserId, String title, String content) { }
