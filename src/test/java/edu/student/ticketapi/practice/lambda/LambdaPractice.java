package edu.student.ticketapi.practice.lambda;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class LambdaPractice {

    public static List<Ticket> filterTickets(
            List<Ticket> tickets,
            Predicate<Ticket> condition) {

        List<Ticket> result = new ArrayList<>();

        for (Ticket ticket : tickets) {
            if (condition.test(ticket)) {
                result.add(ticket);
            }
        }

        return result;
    }

    public static void main(String[] args) {

        List<Ticket> tickets = List.of(
                new Ticket(101, "Printer", ""),
                new Ticket(102, "Network", ""),
                new Ticket(103, "Computer", "")
        );

        tickets.get(1).changeStatus(TicketStatus.IN_PROGRESS);

        List<Ticket> openTickets = filterTickets(
                tickets,
                ticket -> ticket.getStatus() == TicketStatus.OPEN
        );

        List<Ticket> largeIdTickets = filterTickets(
                tickets,
                ticket -> ticket.getId() > 101
        );

        for (Ticket ticket : openTickets) {
            System.out.println(ticket.getTitle());
        }

        System.out.println("--------");

        List<Ticket> printerTickets =filterTickets(tickets,ticket -> ticket.getTitle().contains("Printer"));

        for (Ticket ticket : largeIdTickets) {
            System.out.println(ticket.getTitle());
        }

        System.out.println("--------");

        for(Ticket ticket : printerTickets){
            System.out.println(ticket.getTitle());
        }
    }
}