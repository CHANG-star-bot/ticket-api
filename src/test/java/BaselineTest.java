import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import edu.student.ticketapi.domain.Baseline;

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
}
