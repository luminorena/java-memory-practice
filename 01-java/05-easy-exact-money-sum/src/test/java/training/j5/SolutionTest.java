package training.j5;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    @Test void sumsDecimalPrices() {
        assertEquals("1.30",Solution.total(List.of("0.10","0.20","1.00")));
        assertEquals("0.00",Solution.total(List.of()));
        assertEquals("0.00",Solution.total(List.of("0.00")));
        assertEquals("1000000000000.01",Solution.total(List.of("999999999999.99","0.02")));
        assertEquals("1.00",Solution.total(Collections.nCopies(100,"0.01")));
        assertEquals("9007199254740992.01",Solution.total(List.of("9007199254740992.00","0.01")));
    }

}
