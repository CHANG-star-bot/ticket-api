package edu.student.ticketapi.practice.report;

import edu.student.ticketapi.domain.TicketStatus;

import java.util.List;
import java.util.Map;

public class TicketReport {
    private final Long total;
    private final Map<TicketStatus,Long> statusCounts;
    private final double completionRate;
    private final List<String> openTitles;

    public TicketReport(Long total,
                             Map<TicketStatus,Long> statusCounts,
                             double completionRate,List<String> openTitles){
        this.total=total;
        this.completionRate=completionRate;
        this.statusCounts = Map.copyOf(statusCounts);
        this.openTitles = List.copyOf(openTitles);
    }

    public  Long getTotal(){
        return total;
    }

    public double getCompletionRate(){
        return completionRate;
    }

    public  Map<TicketStatus,Long> getStatusCounts(){
        return statusCounts;
    }

    public List<String> getOpenTitles(){
        return openTitles;
    }
}
