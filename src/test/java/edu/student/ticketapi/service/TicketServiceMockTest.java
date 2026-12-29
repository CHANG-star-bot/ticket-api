package edu.student.ticketapi.service;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.exception.InvalidStatusTransitionException;
import edu.student.ticketapi.exception.TicketNotFoundException;
import edu.student.ticketapi.repository.TicketRepository;
import edu.student.ticketapi.service.TicketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) //让 JUnit 启用 Mockito 扩展
class TicketServiceMockTest {

    @Mock
    private TicketRepository repository;

    @InjectMocks
    private TicketService service;

    @Test
    void testGetTicketSuccess() {
        Ticket ticket = new Ticket(1L, "Printer", "");

        when(repository.findById(1L)).thenReturn(ticket);

        Ticket result = service.getTicket(1L);

        assertEquals(1L, result.getId());
        assertEquals("Printer", result.getTitle());

        verify(repository).findById(1L); //检查刚才执行 Service 业务逻辑时，Repository 的 findById(1L) 是否被调用了恰好一次
    }

    @Test
    void testGetTicketNotFound(){
        when(repository.findById(99L)).thenReturn(null);

        assertThrows(TicketNotFoundException.class,()->service.getTicket(99L));

        verify(repository).findById(99L);
    }

    @Test
    void testInvalidStatusTransition(){
        Ticket ticket = new Ticket(1L, "Printer", "");
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.CLOSED);

        when(repository.findById(1L)).thenReturn(ticket);

        assertThrows(InvalidStatusTransitionException.class,()->service.updateStatus(1L,TicketStatus.OPEN));

        verify(repository,never()).updateStatus(anyLong(),any());
    }

    @Test
    void testDatabaseUpdateFailure() {
        Ticket ticket = new Ticket(1L, "Printer", "");

        when(repository.findById(1L)).thenReturn(ticket);

        doThrow(new DataAccessResourceFailureException("Database update failed"))
                .when(repository)
                .updateStatus(1L, TicketStatus.IN_PROGRESS);

        assertThrows(DataAccessResourceFailureException.class,
                () -> service.updateStatus(1L, TicketStatus.IN_PROGRESS));

        verify(repository).updateStatus(1L, TicketStatus.IN_PROGRESS);
    }
}