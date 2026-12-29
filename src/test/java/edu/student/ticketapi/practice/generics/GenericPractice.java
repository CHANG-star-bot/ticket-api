package edu.student.ticketapi.practice.generics;

import edu.student.ticketapi.domain.Ticket;

public class GenericPractice {

    public static void main(String[] args) {

        Box<String> stringBox = new Box<>();
        stringBox.setValue("Hello Java");
        System.out.println(stringBox.getValue());

        Box<Integer> integerBox = new Box<>();
        integerBox.setValue(100);
        System.out.println(integerBox.getValue());

        Box<Ticket> ticketBox = new Box<>();
        ticketBox.setValue(new Ticket(101, "Printer", ""));
        System.out.println(ticketBox.getValue().getTitle());
    }
}