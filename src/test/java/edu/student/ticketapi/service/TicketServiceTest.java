package edu.student.ticketapi.service;

import edu.student.ticketapi.exception.InvalidStatusTransitionException;
import edu.student.ticketapi.exception.TicketNotFoundException;
import org.junit.jupiter.api.Test;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.repository.TicketRepository;
import edu.student.ticketapi.repository.MemoryTicketRepository;
import edu.student.ticketapi.service.TicketService;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

public class TicketServiceTest {
    TicketRepository repository=new MemoryTicketRepository();
    TicketService service=new TicketService(repository);

    @BeforeEach
    void setUp() {
        repository = new MemoryTicketRepository();
        service = new TicketService(repository);

        service.createTicket(new Ticket(3, "Monitor offline", "Room C"));
        service.createTicket(new Ticket(1, "Printer broken", "Room A"));
        service.createTicket(new Ticket(4, "Projector broken", "Room D"));
        service.createTicket(new Ticket(2, "Network down", "Room B"));

        service.getTicket(2L).changeStatus(TicketStatus.IN_PROGRESS);
        service.getTicket(3L).changeStatus(TicketStatus.IN_PROGRESS);
        service.getTicket(3L).changeStatus(TicketStatus.CLOSED);

        service.createTicket(new Ticket(5L, "Printer repaired", "Room E"));
        service.getTicket(5L).changeStatus(TicketStatus.IN_PROGRESS);
        service.getTicket(5L).changeStatus(TicketStatus.CLOSED);
    }


    @Test
    public void createsAndFindsTicket(){
        service.createTicket(new Ticket(1,"11","111"));

        Ticket result=service.getTicket(1);

        assertEquals(1, result.getId());
        assertEquals("11", result.getTitle());
    }

    @Test
    public void rejectsUnknownTicketId(){
        assertThrows(IllegalArgumentException.class,()->service.getTicket(99));
    }

    @Test
    void filtersByStatusAndKeyword() {
        List<Ticket> actual =service.searchTicket(TicketStatus.OPEN, "PRINTER");

        assertEquals(1, actual.size());
        assertEquals(1L, actual.get(0).getId());
    }

    @Test
    void filtersByKeywordWhenStatusIsNull() {
        List<Ticket> actual =service.searchTicket(null, "network");

        assertEquals(1, actual.size());
        assertEquals(2L, actual.get(0).getId());
    }

    @Test
    void filtersByStatusWhenKeywordIsNull() {
        List<Ticket> actual =service.searchTicket(TicketStatus.OPEN, null);

        assertEquals(2, actual.size());
    }

    @Test
    void returnsAllTicketsWhenFiltersAreNull() {
        List<Ticket> actual =service.searchTicket(null, null);

        assertEquals(5, actual.size());
    }

    @Test
    void returnsEmptyListWhenNoTicketsMatch() {
        List<Ticket> actual =service.searchTicket(TicketStatus.OPEN, "xyz");

        assertNotNull(actual);
        assertEquals(0, actual.size());
    }

    @Test
    void returnsTicketsSortedById() {
        List<Ticket> result = service.searchTicket(null, null);

        assertEquals(5, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(3, result.get(2).getId());
        assertEquals(4, result.get(3).getId());
    }

    @Test
    void movesOpenToInProgress() {
        Ticket actual = service.updateStatus(
                1L, TicketStatus.IN_PROGRESS);

        assertEquals(TicketStatus.IN_PROGRESS, actual.getStatus());

        assertEquals(TicketStatus.IN_PROGRESS,
                service.getTicket(1L).getStatus());
    }

    @Test
    void movesInProgressToClosed() {
        Ticket actual = service.updateStatus(
                2L, TicketStatus.CLOSED);

        assertEquals(TicketStatus.CLOSED, actual.getStatus());

        assertEquals(TicketStatus.CLOSED,
                service.getTicket(2L).getStatus());
    }

    @Test
    void acceptsRepeatedStatus() {
        Ticket actual = service.updateStatus(
                1L, TicketStatus.OPEN);

        assertEquals(TicketStatus.OPEN, actual.getStatus());

        assertEquals(TicketStatus.OPEN,
                service.getTicket(1L).getStatus());
    }

    @Test
    void rejectsSkippingStatus() {
        assertThrows(IllegalStateException.class,()->service.updateStatus(
                1L, TicketStatus.CLOSED));

        assertEquals(TicketStatus.OPEN,
                service.getTicket(1L).getStatus());
    }

    @Test
    void rejectsReopeningClosedTicket() {
        assertThrows(IllegalStateException.class,()->service.updateStatus(
                3L, TicketStatus.OPEN));

        assertEquals(TicketStatus.CLOSED,
                service.getTicket(3L).getStatus());
    }

    @Test
    void rejectsUpdatingUnknownTicket() {
        assertThrows(IllegalArgumentException.class,()->service.updateStatus(
                99L, TicketStatus.OPEN));
    }

    @Test
    void rejectsNullStatus() {
        assertThrows(IllegalArgumentException.class,()->service.updateStatus(
                1L, null));

        assertEquals(TicketStatus.OPEN,
                service.getTicket(1L).getStatus());
    }

    @Test
    void rejectsBlankTitle(){
        assertThrows(IllegalArgumentException.class,()->service.createTicket("   ", "Room A"));
    }

    @Test
    void rejectsMovingBackToOpen() {
        assertThrows(IllegalStateException.class,()->service.updateStatus(
                2L, TicketStatus.OPEN));

        assertEquals(TicketStatus.IN_PROGRESS,
                service.getTicket(2L).getStatus());
    }

    @Test
    void rejectsMovingClosedToInProgress() {
        assertThrows(IllegalStateException.class,()->service.updateStatus(
                3L, TicketStatus.IN_PROGRESS));

        assertEquals(TicketStatus.CLOSED,
                service.getTicket(3L).getStatus());
    }

    @Test
    void filtersTicketsByCombinedConditions() {
        List<Ticket> actual1=service.searchTicket(TicketStatus.OPEN,"printer");
        List<Ticket> actual2=service.searchTicket(TicketStatus.CLOSED,"printer");
        List<Ticket> actual3=service.searchTicket(null,"printer");
        List<Ticket> actual4=service.searchTicket(null," PRINTER ");
        List<Ticket> actual5=service.searchTicket(TicketStatus.IN_PROGRESS,"printer");

        assertEquals(1, actual1.size());
        assertEquals(1L, actual1.get(0).getId());
        assertEquals(1, actual2.size());
        assertEquals(5L, actual2.get(0).getId());
        assertEquals(2, actual3.size());
        assertEquals(1L, actual3.get(0).getId());
        assertEquals(5L, actual3.get(1).getId());
        assertEquals(2, actual4.size());
        assertEquals(1L, actual4.get(0).getId());
        assertEquals(5L, actual4.get(1).getId());
        assertTrue(actual5.isEmpty());
    }

    @Test
    void testUpdateTitleMissingId() {
        TicketService service =
                new TicketService(new MemoryTicketRepository());

        assertThrows(TicketNotFoundException.class,
                () -> service.updateTitle(999999L, "New Title"));
    }

    @Test
    void testUpdateTitleSuccess() {
        MemoryTicketRepository repository = new MemoryTicketRepository();
        TicketService service = new TicketService(repository);

        Ticket ticket = repository.create("Old Title", "Room A");

        Ticket updated = service.updateTitle(
                ticket.getId(), "  New Title  ");

        assertEquals("New Title", updated.getTitle());
        assertEquals("Room A", updated.getDescription());
        assertEquals(TicketStatus.OPEN, updated.getStatus());

        assertEquals("New Title",
                service.getTicket(ticket.getId()).getTitle());
    }

    @Test
    void testRejectSameTitleWhenNotOpen() {
        MemoryTicketRepository repository = new MemoryTicketRepository();
        TicketService service = new TicketService(repository);

        Ticket ticket = repository.create("Old Title", "Room A");

        service.updateStatus(ticket.getId(), TicketStatus.IN_PROGRESS);

        assertThrows(InvalidStatusTransitionException.class,
                () -> service.updateTitle(ticket.getId(), "Old Title"));

        assertEquals("Old Title",
                service.getTicket(ticket.getId()).getTitle());
    }
}
