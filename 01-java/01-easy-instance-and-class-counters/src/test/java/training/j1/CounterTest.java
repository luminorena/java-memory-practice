package training.j1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Timeout(10)
class CounterTest {

    @Test
    void independentStateAndCreationCount() {
        var counters = new ArrayList<Counter>();
        assertState(counters);

        var first = new Counter();
        counters.add(first);
        assertState(counters, 0);

        var second = new Counter();
        counters.add(second);
        assertState(counters, 0, 0);

        first.increment();
        assertState(counters, 1, 0);
        first.increment();
        assertState(counters, 2, 0);
        second.increment();
        assertState(counters, 2, 1);

        var third = new Counter();
        counters.add(third);
        assertState(counters, 2, 1, 0);

        first.increment();
        assertState(counters, 3, 1, 0);
        third.increment();
        assertState(counters, 3, 1, 1);
        second.increment();
        assertState(counters, 3, 2, 1);
        third.increment();
        assertState(counters, 3, 2, 2);
        third.increment();
        assertState(counters, 3, 2, 3);

        var fourth = new Counter();
        counters.add(fourth);
        assertState(counters, 3, 2, 3, 0);

        for (int step = 1; step <= 10; step++) {
            first.increment();
            assertState(counters, 3 + step, 2, 3, step - 1);
            fourth.increment();
            assertState(counters, 3 + step, 2, 3, step);
        }
    }

    private static void assertState(List<Counter> counters, int... expectedValues) {
        for (int read = 0; read < 2; read++) {
            assertEquals(counters.size(), Counter.createdCount(),
                    "Количество экземпляров должно меняться только при создании счётчика");
            for (int i = 0; i < counters.size(); i++) {
                assertEquals(expectedValues[i], counters.get(i).value(),
                        "Неверное значение счётчика с индексом " + i);
            }
        }
        assertEquals(counters.size(), Counter.createdCount(),
                "Чтение значений не должно менять количество экземпляров");
    }
}
