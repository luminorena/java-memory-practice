package training.j2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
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

}
