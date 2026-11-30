package training.j6;

import java.util.*;
import java.time.*;
import java.util.function.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

public class Solution {
    public static List<String> products(List<List<String>> orders) {
       return orders
               .stream()
               .flatMap(List::stream)
               .distinct()
               .sorted()
               .toList();

    }
}
