import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

public class TicketTest {

    @Test
    void createsTicketWithDefaultStatus(){
        Ticket ticket=new Ticket(1," Network down ","Room A");
        String expectedTitle="Network down";
        String expectedDescription="Room A";
        TicketStatus expectedStatus=TicketStatus.OPEN;

        String actualTitle=ticket.getTitle();
        String actualDescription=ticket.getDescription();
        TicketStatus actualStatus=ticket.getStatus();

        assertEquals(expectedTitle,actualTitle);
        assertEquals(expectedDescription,actualDescription);
        assertEquals(expectedStatus,actualStatus);
    }

    @Test
    void keepsTwoTicketsIndependent() {
        Ticket ticket1=new Ticket(1,"111","11");
        Ticket ticket2=new Ticket(2,"222","22");

        assertEquals(1, ticket1.getId());
        assertEquals("111", ticket1.getTitle());

        assertEquals(2, ticket2.getId());
        assertEquals("222", ticket2.getTitle());
    }

    @Test
    void rejectsEmptyTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Ticket(1, "   ", "11")
        );
    }

    @Test
    void rejectsDirectIllegalStatusChange() {
        Ticket ticket=new Ticket(3,"test","statusChange");
        assertThrows(IllegalStateException.class,()->ticket.changeStatus(TicketStatus.CLOSED));
        assertEquals(TicketStatus.OPEN,ticket.getStatus());
    }
}
