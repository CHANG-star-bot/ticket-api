package edu.student.ticketapi.repository;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.exception.TicketNotFoundException;
import org.springframework.stereotype.Repository;

import java.util.*;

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

    @Override
    public void updateTitle(long id,String title){
        Ticket ticket=data.get(id);

        if (ticket == null) {
            throw new TicketNotFoundException("ticket not found");
        }

        ticket.changeTitle(title);
    }

    @Override
    public List<Ticket> searchTicket(TicketStatus status,String keyword){
        List<Ticket> ticketList=this.findAll();
        List<Ticket> target=new ArrayList<>();
        String cleanKeyword =keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        for(int i=0;i<ticketList.size();i++){
            boolean statusMatches= status==null || ticketList.get(i).getStatus()==status;
            boolean keywordMatches= keyword==null ||ticketList.get(i).getTitle().toLowerCase(Locale.ROOT).contains(cleanKeyword);
            if(statusMatches&&keywordMatches){
                target.add(ticketList.get(i));
            }
        }
        target.sort(Comparator.comparingLong(Ticket::getId));
        return target;
    }
}
