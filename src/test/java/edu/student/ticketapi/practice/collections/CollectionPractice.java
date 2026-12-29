package edu.student.ticketapi.practice.collections;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

import java.util.*;

public class CollectionPractice {
    public static List<Ticket> deduplicate(List<Ticket> tickets) {
        Set<Long> seenIds = new HashSet<>();
        List<Ticket> result = new ArrayList<>();
        for(Ticket ticket:tickets){
            if(seenIds.add(ticket.getId())){
                result.add(ticket);
            }
        }
        return result;
    }

    public static Map<TicketStatus, Integer> countByStatus(
            List<Ticket> tickets) {
        HashMap<TicketStatus,Integer> counts=new HashMap<>();
        for(Ticket ticket:tickets){
            int count =counts.getOrDefault(ticket.getStatus(),0);
            counts.put(ticket.getStatus(),count+1);
        }
        return counts;
    }
}
