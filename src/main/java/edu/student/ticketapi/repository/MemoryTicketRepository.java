package edu.student.ticketapi.repository;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.exception.TicketNotFoundException;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryTicketRepository implements TicketRepository {

    private final Map<Long, Ticket> data = new HashMap<>();

    @Override
    public void save(Ticket ticket){
        data.put(ticket.getId(),ticket);
    }

    @Override
    public Ticket findById(long id){
        return data.get(id);
    }

    @Override
    public List<Ticket> findAll(){
        return new ArrayList<>(data.values());
    }

    @Override
    public Ticket create(String title,String description){
        long max=0;
        for (Ticket ticket : data.values()) {
            if(ticket.getId()>max) max=ticket.getId();
        }
        max=max+1;
        Ticket ticket=new Ticket(max,title,description);

        data.put(max,ticket);

        return ticket;
    }

    @Override
    public void updateStatus(long id, TicketStatus status) {
        Ticket ticket = data.get(id);

        if (ticket == null) {
            throw new TicketNotFoundException("ticket not found");
        }

        ticket.changeStatus(status);
    }
}
