package edu.student.ticketapi.practice.equality;

import edu.student.ticketapi.domain.Ticket;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class TicketRefTest {
    @Test
    void testEqualRefs(){
        TicketRef r1 = new TicketRef(101);
        TicketRef r2 = new TicketRef(101);

        assertEquals(true,r1.equals(r2));
        assertEquals(r1.hashCode(),r2.hashCode());
    }

    @Test
    void testDifferentRefs(){
        TicketRef r1 = new TicketRef(101);
        TicketRef r2 = new TicketRef(102);

        assertEquals(false,r1.equals(r2));
        assertEquals(false,r1.equals(null));
        assertEquals(false,r1.equals(new Ticket(101, "Printer", "")));
    }

    @Test
    void testHashSet(){
        TicketRef r1 = new TicketRef(101);
        TicketRef r2 = new TicketRef(101);
        TicketRef r3 = new TicketRef(102);

        Set<TicketRef> test=new HashSet<>();

        test.add(r1);
        test.add(r2);
        test.add(r3);
        assertEquals(2,test.size());
    }

    @Test
    void testHashMap(){
        TicketRef r1 = new TicketRef(101);
        TicketRef r2 = new TicketRef(101);
        TicketRef r3 = new TicketRef(102);
        Map<TicketRef, String> map = new HashMap<>();

        map.put(r1, "Printer");
        map.put(r2, "Network");
        map.put(r3, "Computer");

        assertEquals("Network",map.get(r1));
        assertEquals(2,map.size());
        assertEquals("Network", map.get(new TicketRef(101)));
    }
}
