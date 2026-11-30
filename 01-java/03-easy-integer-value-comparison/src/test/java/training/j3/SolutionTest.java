package training.j3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    @Test void comparesValuesIncludingNulls() {
        for (String value : List.of("-129", "127", "128", "1000")) {
            assertTrue(Solution.equal(Integer.valueOf(value), Integer.valueOf(value)));
        }
        assertFalse(Solution.equal(1000,1001)); assertTrue(Solution.equal(null,null));
        assertFalse(Solution.equal(null,1)); assertFalse(Solution.equal(1,null));
    }

}
