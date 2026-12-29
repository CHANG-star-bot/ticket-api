package edu.student.ticketapi.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import edu.student.ticketapi.domain.Baseline;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

public class BaselineTest {

    @Test
    void removesSpaceAtBothEnds(){
        String input = " Printer broken ";
        String expected = "Printer broken";

        String actual=Baseline.normalizeTitle(input);

        assertEquals(expected,actual);
    }

    @Test
    void acceptsTitleOfExactly60Characters(){
        String input="a".repeat(60);
        String expected="a".repeat(60);

        String actual=Baseline.normalizeTitle(input);

        assertEquals(expected,actual);
    }

    @Test
    void rejectsTitleOf61Characters(){
        String input="a".repeat(61);

        assertThrows(IllegalArgumentException.class,()->Baseline.normalizeTitle(input));
    }

    @Test
    void rejectsNullTitle(){
        String input=null;

        assertThrows(IllegalArgumentException.class,()->Baseline.normalizeTitle(input));
    }

    @Test
    void rejectsEmptyTitle(){
        String input="";

        assertThrows(IllegalArgumentException.class,()->Baseline.normalizeTitle(input));
    }

    @Test
    void rejectsWhitespaceOnlyTitle(){
        String input=" ";

        assertThrows(IllegalArgumentException.class,()->Baseline.normalizeTitle(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t", "\n"})
    void testInvalidTitle(String title){
        assertThrows(IllegalArgumentException.class,
                ()->Baseline.normalizeTitle(title));
    }

    @ParameterizedTest
    @CsvSource({
            "'  Printer  ', Printer",
            "'Computer ', Computer",
            "' Network', Network",
            "Server, Server"
    })
    void testNormalizeTitle(String title, String expected) {
        assertEquals(expected, Baseline.normalizeTitle(title));
    }
}
