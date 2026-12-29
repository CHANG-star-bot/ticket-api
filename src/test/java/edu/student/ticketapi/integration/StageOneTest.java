package edu.student.ticketapi.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.repository.TicketRepository;
import edu.student.ticketapi.repository.MemoryTicketRepository;
import edu.student.ticketapi.service.TicketService;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StageOneTest {
    TicketRepository repository;
    TicketService service;

    @BeforeEach
    void setup(){
        repository=new MemoryTicketRepository();
        service=new TicketService(repository);
        service.createTicket(new Ticket(18,"Air conditioner broken","Room 301"));
        service.createTicket(new Ticket(7,"Door lock broken","Room 502"));
        service.getTicket(7).changeStatus(TicketStatus.IN_PROGRESS);
        service.createTicket(new Ticket(32,"Air conditioner repaired","Room 203"));
        service.getTicket(32).changeStatus(TicketStatus.IN_PROGRESS);
        service.getTicket(32).changeStatus(TicketStatus.CLOSED);
        service.createTicket(new Ticket(4,"WiFi unavailable","Lobby"));
        service.createTicket(new Ticket(25,"TV broken","Room 606"));
    }

    @Test
    void createAndFind(){
        service.createTicket(new Ticket(100,"  Elevator broken  ",null));
        Ticket actual=service.getTicket(100);
        long actualId=actual.getId();
        String actualTitle=actual.getTitle();
        String actualDescription=actual.getDescription();
        TicketStatus actualStatus=actual.getStatus();

        assertEquals(100,actualId);
        assertEquals("Elevator broken",actualTitle);
        assertEquals("",actualDescription);
        assertEquals(TicketStatus.OPEN,actualStatus);
    }

    @Test
    void openTicketFind(){
        List<Ticket> actual=service.searchTicket(TicketStatus.OPEN," BROKEN ");

        assertEquals(2,actual.size());
        assertEquals(service.getTicket(18),actual.get(0));
        assertEquals(service.getTicket(25),actual.get(1));
        assertEquals(18,actual.get(0).getId());
        assertEquals(25,actual.get(1).getId());
    }

    @Test
    void statusChangeTest(){
        service.updateStatus(18,TicketStatus.IN_PROGRESS);
        assertEquals(TicketStatus.IN_PROGRESS,service.getTicket(18).getStatus());
        service.updateStatus(18,TicketStatus.CLOSED);
        assertEquals(TicketStatus.CLOSED,service.getTicket(18).getStatus());
    }

    @Test
    void illegalStatusChange(){
        assertThrows(IllegalStateException.class,()->service.updateStatus(4,TicketStatus.CLOSED));
        assertEquals(TicketStatus.OPEN,service.getTicket(4).getStatus());
    }

    @Test
    void exceptionInput(){
        assertThrows(IllegalArgumentException.class,()->service.createTicket(new Ticket(99,null,"Room 200")));
        assertThrows(IllegalArgumentException.class,()->service.getTicket(100));
    }
}
