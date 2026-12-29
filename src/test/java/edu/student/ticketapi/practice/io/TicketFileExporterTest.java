package edu.student.ticketapi.practice.io;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TicketFileExporterTest {

    private List<Ticket> tickets;

    @BeforeEach
    void setUp() {
        tickets = List.of(
                new Ticket(103L, "Computer", ""),
                new Ticket(101L, "Printer", ""),
                new Ticket(102L, "Network", ""),
                new Ticket(104L, "Database", "")
        );

        tickets.get(2).changeStatus(TicketStatus.IN_PROGRESS);
    }

    @TempDir //创建临时目录
    Path tempDir;

    @Test
    void testExportTickets() throws IOException {
        Path path = tempDir.resolve("tickets.txt"); //得到文件路径

        TicketFileExporter.exportTickets(tickets,path);

        List<String> expected=List.of(
                "101 | Printer | OPEN",
                "103 | Computer | OPEN",
                "104 | Database | OPEN"
        );

        assertEquals(expected,Files.readAllLines(path));
    }

    @Test
    void testEmptyTickets() throws IOException {
        Path path = tempDir.resolve("tickets.txt");

        TicketFileExporter.exportTickets(List.of(),path);

        assertTrue(Files.exists(path));
        assertEquals(0,Files.size(path));
    }

    @Test
    void testNoOpenTickets() throws IOException {
        Path path = tempDir.resolve("tickets.txt");

        tickets.get(0).changeStatus(TicketStatus.IN_PROGRESS);
        tickets.get(1).changeStatus(TicketStatus.IN_PROGRESS);
        tickets.get(2).changeStatus(TicketStatus.IN_PROGRESS);
        tickets.get(3).changeStatus(TicketStatus.IN_PROGRESS);

        TicketFileExporter.exportTickets(tickets,path);

        assertTrue(Files.exists(path));
        assertEquals(0,Files.size(path));
    }

    @Test
    void testOverwriteFile() throws IOException {
        Path path = tempDir.resolve("tickets.txt");

        // 准备旧文件
        Files.writeString(path, "Old ticket data");

        // 执行导出
        TicketFileExporter.exportTickets(tickets, path);

        // 验证文件只包含新数据
        List<String> expected = List.of(
                "101 | Printer | OPEN",
                "103 | Computer | OPEN",
                "104 | Database | OPEN"
        );

        assertEquals(expected, Files.readAllLines(path));
    }
}