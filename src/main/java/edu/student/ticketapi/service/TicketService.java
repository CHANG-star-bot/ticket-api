package edu.student.ticketapi.service;
import edu.student.ticketapi.domain.Baseline;
import edu.student.ticketapi.exception.InvalidInputException;
import edu.student.ticketapi.exception.TicketNotFoundException;
import org.springframework.stereotype.Service;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.repository.TicketRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repository;

    public  TicketService(TicketRepository repository){
        this.repository=repository;
    }

    public void createTicket(Ticket ticket){
        repository.save(ticket);
    }

    public Ticket getTicket(long id) {

        if(id<=0) throw new InvalidInputException("id错误");

        Ticket ticket = repository.findById(id);

        if (ticket == null) {
            throw new TicketNotFoundException("ticket not found");
        }

        return ticket;
    }

    public List<Ticket> searchTicket(TicketStatus status,String keyword){
       return repository.searchTicket(status,keyword);
    }



    public Ticket updateStatus(long id,TicketStatus newStatus){
        Ticket updateTicket=getTicket(id);
        if(updateTicket.getStatus()==newStatus) return updateTicket;
        updateTicket.changeStatus(newStatus);
        repository.updateStatus(id,newStatus);
        return updateTicket;
    }

    public Ticket updateTitle(long id,String title){
        Ticket updateTicket=getTicket(id);
        updateTicket.changeTitle(title);
        repository.updateTitle(id,updateTicket.getTitle());
        return updateTicket;
    }

    public Ticket createTicket(String title, String description) {
        return repository.create(title, description);
    }
}
