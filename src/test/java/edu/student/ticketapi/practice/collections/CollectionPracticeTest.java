package edu.student.ticketapi.practice.collections;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

import java.util.List;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CollectionPracticeTest {

    @Test
    void testDuplicateTickets() {
        Ticket first = new Ticket(101, "Printer", "");
        Ticket second = new Ticket(101, "Printer", "");

        second.changeStatus(TicketStatus.IN_PROGRESS);

        List<Ticket> tickets = List.of(first, second);

        List<Ticket> result =
                CollectionPractice.deduplicate(tickets);

    }

    @Test
    void testNormalTickets(){
        Ticket first = new Ticket(101, "Printer", "");
        Ticket second = new Ticket(102, "Printer", "");
        Ticket third = new Ticket(103, "Printer", "");
        third.changeStatus(TicketStatus.IN_PROGRESS);

        List<Ticket> tickets = List.of(first, second, third);
        List<Ticket> result = CollectionPractice.deduplicate(tickets);

        Map<TicketStatus, Integer> counts =
                CollectionPractice.countByStatus(result);

        assertEquals(2, counts.get(TicketStatus.OPEN));
        assertEquals(1, counts.get(TicketStatus.IN_PROGRESS));
        assertEquals(3, result.size());
        assertEquals(tickets, result);
    }

    @Test
    void testEmptyTickets(){
        List<Ticket> tickets = List.of();
        List<Ticket> result1 = CollectionPractice.deduplicate(tickets);
        Map<TicketStatus, Integer> result2 =
                CollectionPractice.countByStatus(tickets);
        assertTrue(result1.isEmpty());
        assertTrue(result2.isEmpty());
    }
}
