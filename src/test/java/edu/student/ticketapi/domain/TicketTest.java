package edu.student.ticketapi.domain;

import edu.student.ticketapi.exception.InvalidInputException;
import edu.student.ticketapi.exception.InvalidStatusTransitionException;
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

    @Test
    void openTicketTitleChange() {
        Ticket ticket = new Ticket(3, "test", "titleChange");

        ticket.changeTitle("change");

        assertEquals("change", ticket.getTitle());
        assertEquals(3L, ticket.getId());
        assertEquals("titleChange", ticket.getDescription());
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }

    @Test
    void inProgressTicketTitleChange() {
        Ticket ticket = new Ticket(3, "test", "titleChange");
        ticket.changeStatus(TicketStatus.IN_PROGRESS);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeTitle("change"));

        assertEquals("test", ticket.getTitle());
    }

    @Test
    void closedTicketTitleChange() {
        Ticket ticket = new Ticket(3, "test", "titleChange");
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.CLOSED);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeTitle("change"));

        assertEquals("test", ticket.getTitle());
    }

    @Test
    void openTicketBlankTitleChange() {
        Ticket ticket = new Ticket(3, "test", "titleChange");

        assertThrows(InvalidInputException.class,
                () -> ticket.changeTitle("   "));

        assertEquals("test", ticket.getTitle());
    }

    @Test
    void rejectLongTitleChange() {
        Ticket ticket = new Ticket(3, "test", "titleChange");

        assertThrows(InvalidInputException.class,
                () -> ticket.changeTitle("a".repeat(61)));

        assertEquals("test", ticket.getTitle());
    }

    @Test
    void acceptMaxLengthTitleChange() {
        Ticket ticket = new Ticket(3, "test", "titleChange");
        String title = "a".repeat(60);

        ticket.changeTitle(title);

        assertEquals(title, ticket.getTitle());
    }

    @Test
    void changeToSameTitle() {
        Ticket ticket = new Ticket(3, "test", "titleChange");

        ticket.changeTitle("test");

        assertEquals("test", ticket.getTitle());
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }

    @Test
    void normalizeChangedTitle() {
        Ticket ticket = new Ticket(3, "test", "titleChange");

        ticket.changeTitle("  New Title  ");

        assertEquals("New Title", ticket.getTitle());
    }


}
