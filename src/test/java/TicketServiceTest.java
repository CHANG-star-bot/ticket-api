import org.junit.jupiter.api.Test;
import java.util.ArrayList;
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

        assertEquals(4, actual.size());
    }

    @Test
    void returnsAllTicketsWhenFiltersAreNull() {
        List<Ticket> actual =service.searchTicket(null, null);

        assertEquals(4, actual.size());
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

        assertEquals(4, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(3, result.get(2).getId());
        assertEquals(4, result.get(3).getId());
    }
}
