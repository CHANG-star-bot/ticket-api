package edu.student.ticketapi.repository;

import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.query.TicketListItem;

import java.util.List;

public interface TicketQueryRepository {

    List<TicketListItem> searchTicketList(
            TicketStatus status,
            String keyword
    );
}