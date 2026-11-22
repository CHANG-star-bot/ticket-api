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
}
