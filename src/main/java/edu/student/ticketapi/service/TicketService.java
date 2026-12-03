package edu.student.ticketapi.service;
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

        if(id<=0) throw new IllegalArgumentException("id错误");

        Ticket ticket = repository.findById(id);

        if (ticket == null) {
            throw new TicketNotFoundException("ticket not found");
        }

        return ticket;
    }

    public List<Ticket> searchTicket(TicketStatus status,String keyword){
        List<Ticket> ticketList=repository.findAll();
        List<Ticket> target=new ArrayList<>();
        String cleanKeyword =keyword == null ? "" : keyword.trim().toLowerCase();
        for(int i=0;i<ticketList.size();i++){
            boolean statusMatches= status==null || ticketList.get(i).getStatus()==status;
            boolean keywordMatches= keyword==null ||ticketList.get(i).getTitle().toLowerCase().contains(cleanKeyword);
            if(statusMatches&&keywordMatches){
                target.add(ticketList.get(i));
            }
        }
        target.sort(Comparator.comparingLong(Ticket::getId));
        return target;
    }



    public Ticket updateStatus(long id,TicketStatus newStatus){
        Ticket updateTicket=getTicket(id);
        updateTicket.changeStatus(newStatus);
        return updateTicket;
    }

    public Ticket createTicket(String title,String description){
        List<Ticket> tickets=repository.findAll();

        long maxId=0;
        for(int i=0;i<tickets.size();i++){
            if(tickets.get(i).getId()>maxId) maxId=tickets.get(i).getId();
        }
        maxId+=1;
        Ticket newTicket=new Ticket(maxId,title,description);
        repository.save(newTicket);
        return newTicket;
    }
}
