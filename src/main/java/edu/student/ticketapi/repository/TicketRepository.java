package edu.student.ticketapi.repository;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

import java.util.List;

public interface TicketRepository {
    void save(Ticket ticket);

    Ticket findById(long id);

    List<Ticket> findAll();

    Ticket create(String title,String description);

    void updateStatus(long id, TicketStatus status);

    void updateTitle(long id,String title);

    List<Ticket> searchTicket(TicketStatus status,String keywprd);
}

