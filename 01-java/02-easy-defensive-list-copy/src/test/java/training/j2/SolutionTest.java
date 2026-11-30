package training.j2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Modifier;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    @Test void sourceMutationDoesNotChangeSnapshot() {
        var input = new ArrayList<>(List.of("Аня"));
        var snapshot = new Solution(input);
        input.add("Оля"); input.set(0,"Маша"); input.clear();
        assertEquals(List.of("Аня"), snapshot.names());
    }
    @Test void returnedValueCannotChangeStoredNames() {
        var snapshot = new Solution(List.of("Аня", "Аня"));
        try { snapshot.names().clear(); } catch (UnsupportedOperationException expected) { }
        assertEquals(List.of("Аня", "Аня"), snapshot.names());
        assertEquals(List.of(), new Solution(List.of()).names());
    }

    @Test void samePackageCallerCannotClearStoredNames() throws IllegalAccessException {
        var expected = List.of("Аня");
        var snapshot = new Solution(expected);
        var previouslyReturned = snapshot.names();

        for (var field : Solution.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !field.canAccess(snapshot)) {
                continue;
            }
            if (field.get(snapshot) instanceof List<?> exposedNames) {
                try {
                    exposedNames.clear();
                } catch (UnsupportedOperationException ignored) {
                    // Неизменяемый список сам защищает содержимое.
                }
            }
        }

        assertAll(
                () -> assertEquals(expected, previouslyReturned, "Изменился ранее выданный снимок"),
                () -> assertEquals(expected, snapshot.names(), "Изменились сохранённые имена"));
    }

}
