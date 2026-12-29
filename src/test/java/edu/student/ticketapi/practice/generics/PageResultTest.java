package edu.student.ticketapi.practice.generics;

import edu.student.ticketapi.domain.Ticket;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class PageResultTest {
    @Test
    void testTotalPages() {
        PageResult<String> result1 =
                new PageResult<>(1, 10, 23, List.of("Tom"));

        PageResult<String> result2 =
                new PageResult<>(1, 10, 20, List.of("Tom"));

        PageResult<String> result3 =
                new PageResult<>(1, 10, 1, List.of("Tom"));

        assertEquals(3L, result1.getTotalPages());
        assertEquals(2L, result2.getTotalPages());
        assertEquals(1L, result3.getTotalPages());
    }

    @Test
    void testEmptyPage(){
        PageResult<String> result=new PageResult<>(1,10,0,List.of());

        assertEquals(0L,result.getTotalPages());
        assertTrue(result.getItems().isEmpty());
        assertEquals(0L, result.getTotal());
    }

    @Test
    void testGenericTypes(){
        PageResult<String> result1=new PageResult<>(1,10,0,List.of("tom"));
        PageResult<Ticket> result2=new PageResult<>(1,10,0,List.of(new Ticket(101, "Printer", "")));

        assertEquals("tom",result1.getItems().getFirst());
        assertEquals("Printer", result2.getItems().getFirst().getTitle());
    }

    @Test
    void PageResultTest(){
        assertThrows(IllegalArgumentException.class,()->new PageResult<>(0,1,0,List.of("tom")));
        assertThrows(IllegalArgumentException.class,()->new PageResult<>(1,1,0,null));
        assertThrows(IllegalArgumentException.class,()->new PageResult<>(1,0,0,List.of("tom")));
        assertThrows(IllegalArgumentException.class,()->new PageResult<>(1,1,-1,List.of("tom")));
    }

}
