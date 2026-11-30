package training.m1;

import java.util.*;
import java.time.*;
import java.util.function.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Collectors;

public class Solution {

    List<String> list = new ArrayList<>();

    public void add(String message) {
            list.add(message);
    }

    public List<String> recent() {

        int index = Math.max(0, list.size() - 3);

        Set<String> set = new LinkedHashSet<>(
                list.subList(index, list.size())
        );

        return new ArrayList<>(set);
    }

}
