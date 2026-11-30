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

    @Test
    void keepsRepeatedMessagesInArrivalOrder() {
        var history = new Solution();
        List.of("old", "A", "B", "A").forEach(history::add);

        assertEquals(List.of("A", "B", "A"), history.recent());
    }

    @Test
    void storageReleasesEvictedMessages() throws IllegalAccessException {
        var history = new Solution();
        List.of("m1", "m2", "m3", "m4", "m5").forEach(history::add);

        // recent() показывает только выдачу. Смотрим, что осталось в полях самой истории.
        for (var field : Solution.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(history);
            Collection<?> stored = switch (value) {
                case Collection<?> messages -> messages;
                case Object[] messages -> Arrays.asList(messages);
                case null, default -> Collections.singletonList(value);
            };
            for (String evicted : List.of("m1", "m2")) {
                assertFalse(stored.contains(evicted),
                        () -> "Поле " + field.getName() + " всё ещё хранит " + evicted);
            }
        }
    }

}
