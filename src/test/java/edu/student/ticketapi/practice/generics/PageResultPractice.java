package edu.student.ticketapi.practice.generics;

import edu.student.ticketapi.domain.Ticket;
import java.util.List;

public class PageResultPractice {

    public static void main(String[] args) {

        PageResult<Ticket> ticketPage = new PageResult<>(
                1, 10, 23,
                List.of(
                        new Ticket(101, "Printer", ""),
                        new Ticket(102, "Network", "")
                )
        );

        System.out.println(ticketPage.getTotalPages());
        System.out.println(ticketPage.getItems().get(0).getTitle());

        PageResult<String> stringPage = new PageResult<>(
                1, 10, 2,
                List.of("Tom", "Jack")
        );

        System.out.println(stringPage.getTotalPages());
        System.out.println(stringPage.getItems().get(0));
    }
}