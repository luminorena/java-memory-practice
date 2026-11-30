package training.m1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    @Test void retainsOnlyThreeLatestMessages() {
        var history = new Solution(); assertEquals(List.of(),history.recent());
        for (int i=1;i<=5;i++) {
            history.add("m"+i);
            var expected = new ArrayList<String>();
            for (int j=Math.max(1,i-2);j<=i;j++) expected.add("m"+j);
            assertEquals(expected,history.recent());
        }
    }

}
