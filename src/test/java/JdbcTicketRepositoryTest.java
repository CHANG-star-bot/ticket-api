import edu.student.ticketapi.TicketApplication;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.exception.InvalidInputException;
import edu.student.ticketapi.repository.JdbcTicketRepository;
import edu.student.ticketapi.repository.MemoryTicketRepository;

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
    public void setUp() {
        repository = new JdbcTicketRepository(jdbcTemplate);
    }

    @Test
    public void testFindById() {
        Ticket created = repository.create(
                "Printer broken", "Room A"
        );

        repository.updateStatus(
                created.getId(),
                TicketStatus.IN_PROGRESS
        );

        Ticket ticket = repository.findById(created.getId());

        assertNotNull(ticket);
        assertEquals(created.getId(), ticket.getId());
        assertEquals("Printer broken", ticket.getTitle());
        assertEquals("Room A", ticket.getDescription());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    public void testFindMissingId() {
        Ticket ticket = repository.findById(99L);

        assertNull(ticket);
    }

    @Test
    public void testFindAll() {
        List<Ticket> ticketList = repository.findAll();

        assertNotNull(ticketList);
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tickets",
                Integer.class
        );

        assertEquals(count.intValue(), ticketList.size());
        assertEquals(1L, ticketList.get(0).getId());
        boolean up = true;
        for (int i = 0; i < ticketList.size() - 1; i++) {
            if (ticketList.get(i).getId() > ticketList.get(i + 1).getId()) up = false;
        }
        assertEquals(true, up);
    }

    @Test
    public void testCreate() {
        Ticket ticket = repository.create("  Computer broken  ", null);

        assertNotNull(ticket);
        assertTrue(ticket.getId() > 0);

        Ticket saved = repository.findById(ticket.getId());

        assertNotNull(saved);
        assertEquals(ticket.getId(), saved.getId());
        assertEquals("Computer broken", saved.getTitle());
        assertEquals("", saved.getDescription());
        assertEquals(TicketStatus.OPEN, saved.getStatus());

        System.out.println("数据库生成的ID：" + ticket.getId());
    }

    @Test
    public void testCreateSameTitle() {
        Ticket test1 = repository.create("123", "456");
        Ticket test2 = repository.create("123", "456");

        assertTrue(test1.getId() > 0);
        assertTrue(test2.getId() > 0);
        assertNotEquals(test1.getId(), test2.getId());
        assertEquals(test1.getId(), repository.findById(test1.getId()).getId());
        assertEquals(test2.getId(), repository.findById(test2.getId()).getId());
    }

    @Test
    public void testCreateWithQuote() {
        Ticket test1 = repository.create("Tom's computer", "Room E");

        assertEquals("Tom's computer", repository.findById(test1.getId()).getTitle());
    }

    @Test
    public void testSearchByStatus() {
        assertSearchMatches(TicketStatus.OPEN, null);
    }

    private void assertSearchMatches(TicketStatus status, String keyword) {

        MemoryTicketRepository memory = new MemoryTicketRepository();

        for (Ticket ticket : repository.findAll()) {
            memory.save(ticket);
        }
        List<Ticket> expected = memory.searchTicket(status, keyword);

        List<Ticket> actual = repository.searchTicket(status, keyword);

        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(
                    expected.get(i).getId(),
                    actual.get(i).getId()
            );
        }
    }

    @Test
    public void testSearchByKeyword() {
        assertSearchMatches(null, "broken");
    }

    @Test
    public void testSearchByBoth() {
        assertSearchMatches(TicketStatus.OPEN, "broken");
    }

    @Test
    public void testSearchWithoutConditions() {
        assertSearchMatches(null, null);
    }

    @Test
    public void testSearchIgnoreCase() {
        assertSearchMatches(null, "  BROKEN  ");
    }

    @Test
    public void testSearchBlankKeyword() {
        assertSearchMatches(TicketStatus.OPEN, "   ");
    }

    @Test
    public void testSearchPercent() {
        assertSearchMatches(null, "%");
    }

    @Test
    public void testSearchUnderscore() {
        assertSearchMatches(null, "_");
    }

    @Test
    public void testSearchQuote() {
        assertSearchMatches(null, "Tom's");
    }

    @Test
    public void testCreateMaxTitle() {

        String title = "A".repeat(60);

        Ticket ticket = repository.create(title, "");

        Ticket saved = repository.findById(ticket.getId());

        assertNotNull(saved);
        assertEquals(title, saved.getTitle());
        assertEquals(60, saved.getTitle().length());
    }

    @Test
    public void testRejectLongTitle() {
        assertThrows(
                InvalidInputException.class,
                () -> repository.create("A".repeat(61), "")
        );
    }

    @Test
    public void testCreateMaxDescription() {

        String description= "A".repeat(1000);

        Ticket ticket = repository.create("a", description);

        Ticket saved = repository.findById(ticket.getId());

        assertNotNull(saved);
        assertEquals(description, saved.getDescription());
        assertEquals(1000, saved.getDescription().length());
    }

    @Test
    public void testRejectLongDescription() {

        assertThrows(
                InvalidInputException.class,
                () -> repository.create("a", "A".repeat(1001))
        );
    }
}
