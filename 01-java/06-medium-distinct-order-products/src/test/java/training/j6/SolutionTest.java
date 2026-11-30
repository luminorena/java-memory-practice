package training.j6;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    @Test void flattensDeduplicatesAndSorts() {
        assertEquals(List.of("кофе","чай"),Solution.products(List.of(List.of("чай","кофе"),List.of(),List.of("чай"))));
        assertEquals(List.of(),Solution.products(List.of()));
        assertEquals(List.of(),Solution.products(List.of(List.of(),List.of())));
        var inner = new ArrayList<>(List.of("b","a","b"));
        assertEquals(List.of("a","b"),Solution.products(List.of(inner)));
        assertEquals(List.of("b","a","b"),inner);
    }

}
