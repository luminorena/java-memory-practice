package training.m2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    static class Resource implements AutoCloseable {
        int closes;
        public void close() { closes++; }
    }
    @Test void closesOnSuccess() throws Exception {
        var resource = new Resource(); var uses = new java.util.concurrent.atomic.AtomicInteger();
        var creations = new java.util.concurrent.atomic.AtomicInteger();
        Solution.use(()->{creations.incrementAndGet();return resource;},()->{assertEquals(0,resource.closes);uses.incrementAndGet();});
        assertEquals(1,creations.get()); assertEquals(1,uses.get()); assertEquals(1,resource.closes);
    }
    @Test void preservesFailureAndCloses() {
        var resource = new Resource(); var failure = new IllegalStateException("учебная ошибка");
        assertSame(failure,assertThrows(IllegalStateException.class,()->Solution.use(()->resource,()->{throw failure;})));
        assertEquals(1,resource.closes);
    }

}
