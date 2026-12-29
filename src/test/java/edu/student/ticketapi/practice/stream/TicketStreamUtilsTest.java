package edu.student.ticketapi.practice.stream;

import edu.student.ticketapi.practice.generics.PageResult;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TicketStreamUtilsTest {

    private List<Ticket> createTickets() {
        List<Ticket> tickets = List.of(
                new Ticket(103, "Computer", ""),
                new Ticket(101, "Printer", ""),
                new Ticket(102, "Network", "")
        );

        tickets.get(2).changeStatus(TicketStatus.IN_PROGRESS);

        return tickets;
    }

    @Test
    void testFindOpenTickets() {
        List<Ticket> tickets = createTickets();

        List<Ticket> result =
                TicketStreamUtils.findOpenTickets(tickets);

        assertEquals(2, result.size());
        assertEquals(103L, result.get(0).getId());
        assertEquals(101L, result.get(1).getId());

        assertTrue(result.stream().allMatch(
                ticket -> ticket.getStatus() == TicketStatus.OPEN
        ));
    }

    @Test
    void testGetSortedTitles() {
        List<Ticket> tickets = createTickets();

        List<String> result =
                TicketStreamUtils.getSortedTitles(tickets);

        assertEquals(
                List.of("Computer", "Network", "Printer"),
                result
        );
    }

    @Test
    void testCountByStatus() {
        List<Ticket> tickets = createTickets();

        Map<TicketStatus, Long> result =
                TicketStreamUtils.countByStatus(tickets);

        assertEquals(2, result.size());
        assertEquals(2L, result.get(TicketStatus.OPEN));
        assertEquals(1L, result.get(TicketStatus.IN_PROGRESS));
    }

    @Test
    void testPaginate() {
        List<Ticket> tickets = createTickets();

        PageResult<Ticket> result =
                TicketStreamUtils.paginate(tickets, 2, 2);

        assertEquals(2, result.getPage());
        assertEquals(2, result.getSize());
        assertEquals(3L, result.getTotal());
        assertEquals(2L, result.getTotalPages());

        assertEquals(1, result.getItems().size());
        assertEquals(103L, result.getItems().getFirst().getId());

        // 验证原始列表没有被改变
        assertEquals(3, tickets.size());
        assertEquals(103L, tickets.getFirst().getId());
    }

    @Test
    void testInvalidPagination() {
        List<Ticket> tickets = createTickets();

        assertThrows(IllegalArgumentException.class,
                () -> TicketStreamUtils.paginate(tickets, 0, 2));

        assertThrows(IllegalArgumentException.class,
                () -> TicketStreamUtils.paginate(tickets, 1, 0));
    }
}