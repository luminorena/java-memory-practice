package training.j4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    @Test void recordsActualInitializationOrder() {
        assertEquals(List.of("parent-static","child-static",
            "parent-instance","parent-constructor","child-instance","child-constructor",
            "parent-instance","parent-constructor","child-instance","child-constructor"),
            Solution.createTwoChildren());
    }

}
