package training.m2;

import java.util.function.*;

public class Solution {

    public static void use(Supplier<? extends AutoCloseable> factory, Runnable action) throws Exception {
        AutoCloseable resource = factory.get();

        try (resource) {
            action.run();
       }
    }

}
