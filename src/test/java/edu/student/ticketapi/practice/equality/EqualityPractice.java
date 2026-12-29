package edu.student.ticketapi.practice.equality;

import edu.student.ticketapi.domain.Ticket;

import java.util.HashSet;
import java.util.Set;

public class EqualityPractice {
    public static void main(String[] args) {

        Ticket t1 = new Ticket(101, "Printer", "");
        Ticket t2 = new Ticket(101, "Printer", "");
        Ticket t3 = t1;

        System.out.println("=== 引用比较 ===");
        System.out.println(t1 == t2);
        System.out.println(t1 == t3);

        System.out.println("=== equals 比较 ===");
        System.out.println(t1.equals(t2));
        System.out.println(t1.equals(t3));

        System.out.println("=== hashCode ===");
        System.out.println(t1.hashCode());
        System.out.println(t2.hashCode());
        System.out.println(t3.hashCode());

        System.out.println("=== HashSet 去重 ===");
        Set<Ticket> tickets = new HashSet<>();

        System.out.println(tickets.add(t1));
        System.out.println(tickets.add(t2));
        System.out.println(tickets.add(t3));

        System.out.println(tickets.size());
    }
}