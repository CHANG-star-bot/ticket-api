package edu.student.ticketapi.repository;
import edu.student.ticketapi.domain.Ticket;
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
}
