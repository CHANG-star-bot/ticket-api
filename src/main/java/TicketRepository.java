import java.util.List;

public interface TicketRepository {
    void save(Ticket ticket);

    Ticket findById(long id);

    List<Ticket> findAll();
}

