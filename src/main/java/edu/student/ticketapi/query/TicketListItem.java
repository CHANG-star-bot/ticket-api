package edu.student.ticketapi.query;

import edu.student.ticketapi.domain.TicketStatus;

public record TicketListItem(
        long id,
        String title,
        String description,
        TicketStatus status,
        Long reporterId,
        String reporterName,
        Long assigneeId,
        String assigneeName
) {
}
