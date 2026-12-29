package edu.student.ticketapi.repository;

import edu.student.ticketapi.TicketApplication;
import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.domain.UserRole;
import edu.student.ticketapi.query.TicketListItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TicketApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class JdbcTicketQueryRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TicketQueryRepository queryRepository;

    @Autowired
    private JdbcTicketRepository repository;

    private Long changId;
    private Long tomId;
    private Long jackId;
    private TicketListItem printer;
    private TicketListItem network;
    private TicketListItem computer;
    private TicketListItem screen;

    @BeforeEach
    void setUp() {
        // 必须先核对数据库，再执行任何 INSERT。测试事务包含本方法并默认回滚。
        assertEquals("ticket_learning_test",
                jdbcTemplate.queryForObject("SELECT DATABASE()", String.class));
        // 与现有仓库测试一致，要求专用测试库没有残留工单；不删除任何已有数据。
        assertEquals(0L, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tickets", Long.class),
                "Test database must contain no existing tickets; no data will be cleared");

        changId = insertUser("Chang", UserRole.STUDENT);
        tomId = insertUser("Tom", UserRole.REPAIRER);
        jackId = insertUser("Jack", UserRole.REPAIRER);

        printer = insertTicket("Printer broken", "Room A", TicketStatus.OPEN,
                changId, "Chang", tomId, "Tom");
        network = insertTicket("Network down", "Room B", TicketStatus.OPEN,
                changId, "Chang", null, null);
        computer = insertTicket("Computer broken", "Room C", TicketStatus.IN_PROGRESS,
                changId, "Chang", jackId, "Jack");
        screen = insertTicket("Screen broken", "Legacy ticket", TicketStatus.CLOSED,
                null, null, null, null);
    }

    @Test
    void shouldFindAllTicketsWithAllFields() {
        assertItems(null, null, printer, network, computer, screen);
    }

    @Test
    void shouldFilterByStatusOnly() {
        assertItems(TicketStatus.OPEN, null, printer, network);
        assertItems(TicketStatus.IN_PROGRESS, null, computer);
        assertItems(TicketStatus.CLOSED, null, screen);
    }

    @Test
    void shouldFilterByKeywordOnly() {
        assertItems(null, "broken", printer, computer, screen);
    }

    @Test
    void shouldCombineStatusAndKeyword() {
        assertItems(TicketStatus.OPEN, "broken", printer);
        assertItems(TicketStatus.IN_PROGRESS, "network");
    }

    @Test
    void shouldIgnoreKeywordCaseAndSurroundingWhitespace() {
        assertItems(null, "  BrOkEn  ", printer, computer, screen);
        assertItems(TicketStatus.OPEN, "  NETWORK  ", network);
    }

    @Test
    void shouldTreatEmptyAndBlankKeywordsAsNoKeyword() {
        for (String keyword : List.of("", "   ", " \t\r\n ")) {
            assertItems(null, keyword, printer, network, computer, screen);
            assertItems(TicketStatus.OPEN, keyword, printer, network);
        }
    }

    @Test
    void shouldReturnEmptyListForMissingKeyword() {
        assertItems(null, "nonexistent_keyword");
    }

    @Test
    void shouldKeepTicketWithoutAssignee() {
        assertItems(null, "Network", network);
    }

    @Test
    void shouldKeepLegacyTicketWithoutReporterOrAssignee() {
        assertItems(null, "Screen", screen);
    }

    @Test
    void shouldKeepTicketWithoutReporterButWithAssignee() {
        TicketListItem created = insertTicket("Assigned without reporter", "Assigned to Tom",
                TicketStatus.OPEN, null, null, tomId, "Tom");

        TicketListItem actual = queryRepository.searchTicketList(null, null).stream()
                .filter(item -> item.id() == created.id())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Ticket with generated ID must remain in query results"));

        assertAll(
                () -> assertEquals(created.id(), actual.id()),
                () -> assertNull(actual.reporterId()),
                () -> assertNull(actual.reporterName()),
                () -> assertEquals(tomId, actual.assigneeId()),
                () -> assertEquals("Tom", actual.assigneeName()));
    }

    @Test
    void shouldMapReporterIdAndName() {
        List<TicketListItem> actual = queryRepository.searchTicketList(null, "broken");
        assertEquals(List.of(printer, computer, screen), actual);
        assertAll(
                () -> assertEquals(changId, actual.get(0).reporterId()),
                () -> assertEquals("Chang", actual.get(0).reporterName()),
                () -> assertEquals(changId, actual.get(1).reporterId()),
                () -> assertEquals("Chang", actual.get(1).reporterName()));
    }

    @Test
    void shouldMapDifferentAssigneesIndependentlyOfReporter() {
        List<TicketListItem> actual = queryRepository.searchTicketList(null, "broken");
        assertEquals(List.of(printer, computer, screen), actual);
        assertAll(
                () -> assertEquals(tomId, actual.get(0).assigneeId()),
                () -> assertEquals("Tom", actual.get(0).assigneeName()),
                () -> assertEquals(jackId, actual.get(1).assigneeId()),
                () -> assertEquals("Jack", actual.get(1).assigneeName()));
    }

    @Test
    void shouldMapDatabaseNullToJavaNullRatherThanZero() {
        assertNull(jdbcTemplate.queryForObject(
                "SELECT assignee_id FROM tickets WHERE id = ?", Long.class, network.id()));
        assertNull(jdbcTemplate.queryForObject(
                "SELECT reporter_id FROM tickets WHERE id = ?", Long.class, screen.id()));
        List<TicketListItem> unassigned = queryRepository.searchTicketList(null, "Network");
        List<TicketListItem> legacy = queryRepository.searchTicketList(null, "Screen");
        assertEquals(List.of(network), unassigned);
        assertEquals(List.of(screen), legacy);
        assertAll(
                () -> assertNull(unassigned.getFirst().assigneeId()),
                () -> assertNull(unassigned.getFirst().assigneeName()),
                () -> assertNull(legacy.getFirst().reporterId()),
                () -> assertNull(legacy.getFirst().reporterName()),
                () -> assertNull(legacy.getFirst().assigneeId()),
                () -> assertNull(legacy.getFirst().assigneeName()));
    }

    @Test
    void shouldOrderByTicketIdAscending() {
        List<TicketListItem> actual = queryRepository.searchTicketList(null, null);
        List<TicketListItem> expected = List.of(printer, network, computer, screen).stream()
                .sorted(Comparator.comparingLong(TicketListItem::id)).toList();
        assertEquals(expected, actual);
        for (int i = 1; i < actual.size(); i++) {
            assertTrue(actual.get(i - 1).id() < actual.get(i).id());
        }
    }

    @Test
    void shouldTreatPercentAsLiteralCharacter() {
        TicketListItem percent = insertTicket("Progress 50%", "Percent literal",
                TicketStatus.OPEN, null, null, null, null);
        insertTicket("Progress 500", "Not a percent", TicketStatus.OPEN, null, null, null, null);
        assertItems(null, "%", percent);
    }

    @Test
    void shouldTreatUnderscoreAsLiteralCharacter() {
        TicketListItem underscore = insertTicket("Room_A", "Underscore literal",
                TicketStatus.OPEN, null, null, null, null);
        insertTicket("RoomXA", "Not an underscore", TicketStatus.OPEN, null, null, null, null);
        assertItems(null, "_", underscore);
    }

    @Test
    void shouldTreatSingleQuoteAsLiteralCharacter() {
        TicketListItem quote = insertTicket("Tom's computer", "Quote literal",
                TicketStatus.OPEN, changId, "Chang", tomId, "Tom");
        insertTicket("Toms computer", "No quote", TicketStatus.OPEN, null, null, null, null);
        assertItems(null, "'", quote);
        assertItems(null, "  TOM'S  ", quote);
        assertItems(null, "' OR 1=1 --");
    }

    @Test
    void shouldMatchOriginalSearchIdSequenceForSameConditions() {
        TicketListItem percent = insertTicket("Progress 50%", "Percent literal",
                TicketStatus.OPEN, null, null, null, null);
        TicketListItem underscore = insertTicket("Room_A", "Underscore literal",
                TicketStatus.OPEN, null, null, null, null);
        TicketListItem quote = insertTicket("Tom's computer", "Quote literal",
                TicketStatus.OPEN, changId, "Chang", tomId, "Tom");

        assertBothSearches(null, null, printer, network, computer, screen, percent, underscore, quote);
        assertBothSearches(TicketStatus.OPEN, null, printer, network, percent, underscore, quote);
        assertBothSearches(TicketStatus.IN_PROGRESS, null, computer);
        assertBothSearches(TicketStatus.CLOSED, null, screen);
        assertBothSearches(null, "broken", printer, computer, screen);
        assertBothSearches(TicketStatus.OPEN, "broken", printer);
        assertBothSearches(null, "  BROKEN  ", printer, computer, screen);
        assertBothSearches(TicketStatus.OPEN, " \t ", printer, network, percent, underscore, quote);
        assertBothSearches(null, "nonexistent_keyword");
        assertBothSearches(null, "%", percent);
        assertBothSearches(null, "_", underscore);
        assertBothSearches(null, "Tom's", quote);
        assertBothSearches(TicketStatus.CLOSED, "%");
    }

    private void assertItems(TicketStatus status, String keyword, TicketListItem... expected) {
        // record 的 equals 比较全部八个字段，也验证列表顺序；预期值不来自被测查询。
        assertEquals(List.of(expected), queryRepository.searchTicketList(status, keyword),
                "status=" + status + ", keyword=" + keyword);
    }

    private void assertBothSearches(TicketStatus status, String keyword, TicketListItem... expected) {
        List<TicketListItem> actual = queryRepository.searchTicketList(status, keyword);
        List<Long> oldIds = repository.searchTicket(status, keyword).stream().map(Ticket::getId).toList();
        List<Long> expectedIds = List.of(expected).stream().map(TicketListItem::id).toList();
        String condition = "status=" + status + ", keyword=" + keyword;
        assertAll(condition,
                () -> assertEquals(List.of(expected), actual),
                () -> assertEquals(expectedIds, oldIds),
                () -> assertEquals(oldIds, actual.stream().map(TicketListItem::id).toList()));
    }

    private long insertUser(String name, UserRole role) {
        return insertWithGeneratedId("INSERT INTO users (name, role) VALUES (?, ?)", name, role.name());
    }

    private TicketListItem insertTicket(String title, String description, TicketStatus status,
                                      Long reporterId, String reporterName, Long assigneeId, String assigneeName) {
        long id = insertWithGeneratedId("""
                INSERT INTO tickets (title, description, status, reporter_id, assignee_id)
                VALUES (?, ?, ?, ?, ?)
                """, title, description, status.name(), reporterId, assigneeId);
        // 姓名是独立预期值；数据库只写入关联 ID，由被测 JOIN 负责查询姓名。
        return new TicketListItem(id, title, description, status,
                reporterId, reporterName, assigneeId, assigneeName);
    }

    private long insertWithGeneratedId(String sql, Object... parameters) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < parameters.length; i++) {
                ps.setObject(i + 1, parameters[i]);
            }
            return ps;
        }, keyHolder);
        assertEquals(1, rows);
        Number key = keyHolder.getKey();
        assertNotNull(key, "Database must return the generated primary key");
        assertTrue(key.longValue() > 0);
        return key.longValue();
    }
}
