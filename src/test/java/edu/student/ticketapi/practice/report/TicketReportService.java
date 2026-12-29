package edu.student.ticketapi.practice.report;

import edu.student.ticketapi.practice.stream.TicketStreamUtils;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class TicketReportService {

    public static TicketReport generateReport(List<Ticket> tickets){
        if(tickets==null) throw new IllegalArgumentException("null input");
        int total=tickets.size();
        Map<TicketStatus,Long> statusCount=TicketStreamUtils.countByStatus(tickets);
        statusCount.putIfAbsent(TicketStatus.OPEN,0L);
        statusCount.putIfAbsent(TicketStatus.IN_PROGRESS,0L);
        statusCount.putIfAbsent(TicketStatus.CLOSED,0L);
        double completeRate;

        if (total != 0) {
            completeRate = statusCount.get(TicketStatus.CLOSED) / (double) total;
        } else {
            completeRate = 0;
        }
        List<String> openTitles=TicketStreamUtils.
                findOpenTickets(tickets).
                stream().
                sorted(Comparator.comparingLong(Ticket::getId)).
                map(Ticket::getTitle).toList();
        return new TicketReport((long)total,statusCount,completeRate,openTitles);
    }
}
