package edu.student.ticketapi.web;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.service.TicketService;

import edu.student.ticketapi.web.dto.CreateTicketRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service){
        this.service=service;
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

    @PostMapping("/tickets")
    public ResponseEntity<Ticket> createTicket(@RequestBody CreateTicketRequest request){ //告诉 Spring MVC 从 HTTP 请求体获取方法参数/它就会借助Jackson，将JSON转换成CreateTicketRequest对象。
        String title=request.getTitle();
        String description=request.getDescription();
        Ticket ticket= service.createTicket(title,description);
        return ResponseEntity.status(201).body(ticket);
    }
}
