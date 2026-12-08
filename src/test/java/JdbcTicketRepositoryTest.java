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
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tickets",
                Integer.class
        );

        assertEquals(count.intValue(), ticketList.size());
        assertEquals(1L, ticketList.get(0).getId());
        boolean up=true;
        for(int i=0;i<ticketList.size()-1;i++){
            if(ticketList.get(i).getId()>ticketList.get(i+1).getId()) up=false;
        }
        assertEquals(true, up);
    }

    @Test
    public void testCreate(){
        Ticket ticket =repository.create("  Computer broken  ", null);

        assertNotNull(ticket);
        assertTrue(ticket.getId()>0);

        Ticket saved=repository.findById(ticket.getId());

        assertNotNull(saved);
        assertEquals(ticket.getId(),saved.getId());
        assertEquals("Computer broken", saved.getTitle());
        assertEquals("", saved.getDescription());
        assertEquals(TicketStatus.OPEN, saved.getStatus());

        System.out.println("数据库生成的ID：" + ticket.getId());
    }

    @Test
    public void testCreateSameTitle(){
        Ticket test1=repository.create("123","456");
        Ticket test2=repository.create("123","456");

        assertTrue(test1.getId()>0);
        assertTrue(test2.getId()>0);
        assertNotEquals(test1.getId(),test2.getId());
        assertEquals(test1.getId(),repository.findById(test1.getId()).getId());
        assertEquals(test2.getId(),repository.findById(test2.getId()).getId());
    }

    @Test
    public void testCreateWithQuote() {
        Ticket test1=repository.create("Tom's computer","Room E");

        assertEquals("Tom's computer",repository.findById(test1.getId()).getTitle());
    }
}
