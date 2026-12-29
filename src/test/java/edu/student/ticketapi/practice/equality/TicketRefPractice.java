package edu.student.ticketapi.practice.equality;

import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

public class TicketRefPractice {
    public static void main(String[] args) {
        TicketRef r1 = new TicketRef(101);
        TicketRef r2 = new TicketRef(101);
        TicketRef r3 = new TicketRef(102);

        System.out.println("=== 对象比较 ===");
        System.out.println(r1 == r2);
        System.out.println(r1.equals(r2));
        System.out.println(r1.equals(r3));
        System.out.println(r1.equals(null));

        System.out.println("=== hashCode ===");
        System.out.println(r1.hashCode());
        System.out.println(r2.hashCode());
        System.out.println(r3.hashCode());

        System.out.println("=== HashSet ===");
        Set<TicketRef> refs = new HashSet<>();
        refs.add(r1);
        refs.add(r2);
        refs.add(r3);
        System.out.println(refs.size());

        System.out.println("=== HashMap ===");
        Map<TicketRef, String> map = new HashMap<>();

        map.put(r1, "Printer");
        map.put(r2, "Network");
        map.put(r3, "Computer");

        System.out.println(map.size());
        System.out.println(map.get(r1));
        System.out.println(map.get(new TicketRef(101)));
    }
}