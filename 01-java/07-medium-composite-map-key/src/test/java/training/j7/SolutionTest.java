package training.j7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;

@Timeout(10)
class SolutionTest {

    @Test void valueKeysWorkInMap() {
        var a = new Solution.Key("RU","123"); var equal = new Solution.Key("RU","123");
        var third = new Solution.Key("RU","123");
        assertEquals(a,a); assertEquals(a,equal); assertEquals(equal,a); assertEquals(equal,third); assertEquals(a,third);
        assertEquals(a.hashCode(),equal.hashCode()); assertNotEquals(a,null); assertNotEquals(a,"RU123");
        var map = new HashMap<Solution.Key,String>(); map.put(a,"Ольга");
        assertEquals("Ольга",map.get(equal)); assertNull(map.get(new Solution.Key("ru","123")));
        assertNull(map.get(new Solution.Key("RU","124")));
        assertNotEquals(new Solution.Key("A","BC"),new Solution.Key("AB","C"));
    }

}
