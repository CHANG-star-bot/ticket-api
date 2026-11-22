import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TicketServiceTest {
    TicketRepository repository=new MemoryTicketRepository();
    TicketService service=new TicketService(repository);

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
}
