package edu.student.ticketapi.practice.stream;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;

public class StreamPractice {
    public static void main(String[] args) {

        List<Ticket> tickets = List.of(
                new Ticket(101, "Printer", ""),
                new Ticket(102, "Network", ""),
                new Ticket(103, "Computer", "")
        );

        tickets.get(1).changeStatus(TicketStatus.IN_PROGRESS);

        List<Ticket> openTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.OPEN).toList();
        System.out.println(openTickets);

        List<String> titles = tickets.stream().map(ticket -> ticket.getTitle()).toList();
        System.out.println(titles);

        List<String> strings = tickets.stream().filter(ticket -> ticket.getId()>101).map(ticket -> ticket.getTitle()).toList();
        System.out.println(strings);

        List<String> titles2 = tickets.stream().map(Ticket::getTitle).toList();
        List<String> title3=tickets.stream()
                .sorted(Comparator.comparingLong(Ticket::getId).reversed()).map(Ticket::getTitle).toList();
        List<String> title4=tickets.stream().sorted(Comparator.comparingLong(Ticket::getId))
                .skip((long)2).limit(2).map(Ticket::getTitle).toList();
        long count = tickets.stream()
                .filter(ticket -> ticket.getStatus() == TicketStatus.OPEN)
                .count();

        Map<TicketStatus,List<Ticket>> statusMap=tickets.stream()
                .collect(Collectors.groupingBy(Ticket::getStatus));

        Map<TicketStatus,Long> statusCount=tickets.stream().collect(Collectors.groupingBy(Ticket::getStatus, Collectors.counting()));
        List<String> stringList=tickets.stream().filter(ticket -> ticket.getStatus()==TicketStatus.OPEN).map(Ticket::getTitle).sorted().toList();
    }
}