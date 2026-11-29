import java.security.Provider;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;


public class TicketService {

    private final TicketRepository repository;

    public  TicketService(TicketRepository repository){
        this.repository=repository;
    }

    public void createTicket(Ticket ticket){
        repository.save(ticket);
    }

    public Ticket getTicket(long id) {
        Ticket ticket = repository.findById(id);

        if (ticket == null) {
            throw new IllegalArgumentException("id不存在");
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
        if (newStatus == null) {
            throw new IllegalArgumentException("目标状态不能为空");
        }
        Ticket updateTicket=getTicket(id);
        TicketStatus currentStatus=updateTicket.getStatus();
        if(currentStatus==newStatus) return updateTicket;
        if((currentStatus==TicketStatus.OPEN&&newStatus==TicketStatus.IN_PROGRESS)||
                (currentStatus==TicketStatus.IN_PROGRESS&&newStatus==TicketStatus.CLOSED)){
            updateTicket.changeStatus(newStatus);
            return updateTicket;
        }
        else throw new IllegalStateException("Invalid status transition");
    }
}
