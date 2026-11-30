package training.j5;

import java.math.BigDecimal;
import java.util.*;
import java.time.*;
import java.util.function.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class Solution {
    public static String total(List<String> prices) {

        BigDecimal result = new BigDecimal("0.00");

        for (int i = 0; i < prices.size(); i++) {
            BigDecimal price = new BigDecimal(prices.get(i));
            result = result.add(price);

        }

        return String.valueOf(result);
    }
}
