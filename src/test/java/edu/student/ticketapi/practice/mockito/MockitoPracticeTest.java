package edu.student.ticketapi.practice.mockito;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.repository.TicketRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MockitoPracticeTest {

    @Test
    void testMockRepository() {

        // 1. 创建模拟对象
        TicketRepository repository =
                mock(TicketRepository.class);

        // 2. 准备测试数据
        Ticket ticket = new Ticket(1L, "Printer", "");

        // 3. 规定模拟对象的行为
        when(repository.findById(1L)).thenReturn(ticket);

        // 4. 调用方法
        Ticket result = repository.findById(1L);

        // 5. 验证结果
        assertEquals("Printer", result.getTitle());
        assertNull(repository.findById(99L));
    }
}