package edu.student.ticketapi.practice.report;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TicketReportServiceTest {

    private List<Ticket> tickets;

    @BeforeEach
    void setUp() {
        tickets = List.of(
                new Ticket(105L, "Database", ""),
                new Ticket(101L, "Printer", ""),
                new Ticket(103L, "Network", ""),
                new Ticket(102L, "Computer", ""),
                new Ticket(104L, "Server", "")
        );

        tickets.get(0).changeStatus(TicketStatus.IN_PROGRESS);
        tickets.get(0).changeStatus(TicketStatus.CLOSED);
        tickets.get(2).changeStatus(TicketStatus.IN_PROGRESS);
    }

    @Test
    void testGenerateReport() {
        TicketReport report =
                TicketReportService.generateReport(tickets);

        assertEquals(5L, report.getTotal());
        assertEquals(3L, report.getStatusCounts().get(TicketStatus.OPEN));
        assertEquals(1L, report.getStatusCounts().get(TicketStatus.IN_PROGRESS));
        assertEquals(1L, report.getStatusCounts().get(TicketStatus.CLOSED));
        assertEquals(0.2, report.getCompletionRate(), 0.000001);
        assertEquals(
                List.of("Printer", "Computer", "Server"),
                report.getOpenTitles()
        );
    }

    @Test
    void testEmptyTickets() {
        TicketReport report =
                TicketReportService.generateReport(List.of());

        assertEquals(0L, report.getTotal());
        assertEquals(Map.of(
                TicketStatus.OPEN, 0L,
                TicketStatus.IN_PROGRESS, 0L,
                TicketStatus.CLOSED, 0L
        ), report.getStatusCounts());

        assertEquals(0.0, report.getCompletionRate());
        assertTrue(report.getOpenTitles().isEmpty());
    }

    @Test
    void testAllOpenTickets() {
        List<Ticket> openTickets = List.of(
                new Ticket(105L, "Database", ""),
                new Ticket(101L, "Printer", ""),
                new Ticket(103L, "Network", ""),
                new Ticket(102L, "Computer", ""),
                new Ticket(104L, "Server", "")
        );

        TicketReport report =
                TicketReportService.generateReport(openTickets);

        assertEquals(5L, report.getTotal());
        assertEquals(5L, report.getStatusCounts().get(TicketStatus.OPEN));
        assertEquals(0L, report.getStatusCounts().get(TicketStatus.IN_PROGRESS));
        assertEquals(0L, report.getStatusCounts().get(TicketStatus.CLOSED));
        assertEquals(0.0, report.getCompletionRate());

        assertEquals(List.of(
                "Printer", "Computer", "Network",
                "Server", "Database"
        ), report.getOpenTitles());
    }

    @Test
    void testAllClosedTickets() {
        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.OPEN) {
                ticket.changeStatus(TicketStatus.IN_PROGRESS);
            }

            if (ticket.getStatus() == TicketStatus.IN_PROGRESS) {
                ticket.changeStatus(TicketStatus.CLOSED);
            }
        }

        TicketReport report =
                TicketReportService.generateReport(tickets);

        assertEquals(5L, report.getTotal());
        assertEquals(0L, report.getStatusCounts().get(TicketStatus.OPEN));
        assertEquals(0L, report.getStatusCounts().get(TicketStatus.IN_PROGRESS));
        assertEquals(5L, report.getStatusCounts().get(TicketStatus.CLOSED));
        assertEquals(1.0, report.getCompletionRate());
        assertTrue(report.getOpenTitles().isEmpty());
    }

    @Test
    void testNullTickets() {
        assertThrows(
                IllegalArgumentException.class,
                () -> TicketReportService.generateReport(null)
        );
    }

    @Test
    void testOriginalTicketsUnchanged() {
        List<Long> originalIds = tickets.stream()
                .map(Ticket::getId)
                .toList();

        List<String> originalTitles = tickets.stream()
                .map(Ticket::getTitle)
                .toList();

        List<TicketStatus> originalStatuses = tickets.stream()
                .map(Ticket::getStatus)
                .toList();

        List<String> originalDescriptions = tickets.stream()
                .map(Ticket::getDescription)
                .toList();

        TicketReportService.generateReport(tickets);

        assertEquals(originalIds, tickets.stream()
                .map(Ticket::getId).toList());

        assertEquals(originalTitles, tickets.stream()
                .map(Ticket::getTitle).toList());

        assertEquals(originalStatuses, tickets.stream()
                .map(Ticket::getStatus).toList());

        assertEquals(originalDescriptions, tickets.stream()
                .map(Ticket::getDescription).toList());
    }
}