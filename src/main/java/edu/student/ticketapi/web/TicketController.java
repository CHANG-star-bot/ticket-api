package edu.student.ticketapi.web;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.repository.MemoryTicketRepository;
import edu.student.ticketapi.service.TicketService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketController {

    private final TicketService service;

    public TicketController(){
        service=new TicketService(new MemoryTicketRepository());
        service.createTicket(new Ticket(1L,"Printer broken","Room A"));
        service.createTicket(new Ticket(2L,"Network down","Room B"));
    }

    @GetMapping("/tickets/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable("id") long id){
        try{
            Ticket ticket=service.getTicket(id);
            return ResponseEntity.ok(ticket);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
