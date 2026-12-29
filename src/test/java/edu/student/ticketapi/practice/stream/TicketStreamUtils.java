package edu.student.ticketapi.practice.stream;

import edu.student.ticketapi.practice.generics.PageResult;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TicketStreamUtils {
    public static List<Ticket> findOpenTickets(List<Ticket> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket.getStatus() == TicketStatus.OPEN)
                .toList();
    }

    public static List<String> getSortedTitles(List<Ticket> tickets){
        List<String> stringTickets = tickets.stream()
                .map(Ticket::getTitle).sorted().toList();
        return stringTickets;
    }

    public static Map<TicketStatus, Long> countByStatus(List<Ticket> tickets){
        Map<TicketStatus,Long> statusCount=tickets.stream()
                .collect(Collectors.groupingBy(Ticket::getStatus, Collectors.counting()));
        return statusCount;
    }

    public static PageResult<Ticket> paginate(
            List<Ticket> tickets, int page, int size){
        if (page <= 0 || size <= 0) {
            throw new IllegalArgumentException("分页参数非法");
        }

        long offset = (long) (page - 1) * size;

        List<Ticket> items = tickets.stream()
                .sorted(Comparator.comparingLong(Ticket::getId))
                .skip(offset)
                .limit(size)
                .toList();

        return new PageResult<>(page, size, tickets.size(), items);
    }
}
