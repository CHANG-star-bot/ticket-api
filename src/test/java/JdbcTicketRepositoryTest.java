import edu.student.ticketapi.TicketApplication;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.repository.JdbcTicketRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        classes = TicketApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
public class JdbcTicketRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private JdbcTicketRepository repository;

    @BeforeEach
    public void setUp(){
        repository=new JdbcTicketRepository(jdbcTemplate);
    }

    @Test
    public void testFindById(){
        Ticket ticket=repository.findById(1L);

        assertNotNull(ticket);
        assertEquals(1L, ticket.getId());
        assertEquals("Printer broken", ticket.getTitle());
        assertEquals("Room A", ticket.getDescription());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    public void testFindMissingId(){
        Ticket ticket=repository.findById(99L);

        assertNull(ticket);
    }

    @Test
    public void testFindAll(){
        List<Ticket> ticketList=repository.findAll();

        assertNotNull(ticketList);
        assertEquals(5, ticketList.size());
        assertEquals(1L, ticketList.get(0).getId());
        boolean up=true;
        for(int i=0;i<ticketList.size()-1;i++){
            if(ticketList.get(i).getId()>ticketList.get(i+1).getId()) up=false;
        }
        assertEquals(true, up);
    }
}
