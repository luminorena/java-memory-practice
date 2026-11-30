package training.j3;

import java.util.*;
import java.time.*;
import java.util.function.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class Solution {
    public static boolean equal(Integer a, Integer b) {
        if (a != null && b == null) return false;
        if (a == null && b != null) return false;
        if (a == null && b == null) return true;
        else return a.equals(b);
    }
}
