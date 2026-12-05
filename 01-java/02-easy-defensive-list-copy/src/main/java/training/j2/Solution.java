package training.j2;

import java.util.*;
import java.time.*;
import java.util.function.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class Solution {

    private final List<String> list;

    public Solution(List<String> names) {
        list = new ArrayList<>(names);
    }

    public List<String> names() {
        return new ArrayList<>(list);
    }
}
