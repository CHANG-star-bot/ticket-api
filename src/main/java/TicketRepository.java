public interface TicketRepository {
    void save(Ticket ticket);

    Ticket findById(long id);
}

