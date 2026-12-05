package training.j7;

import java.util.*;
import java.time.*;
import java.util.function.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class Solution {

    public static final class Key {
        private final String country;
        private final String number;

        public Key(String country, String number) {
            this.country = country;
            this.number = number;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Key)) {
                return false;
            }

            Key param = (Key) other;
            return country.equals(param.country) && number.equals(param.number);

        }

        @Override
        public int hashCode() {
            return Objects.hash(country) * 31 + Objects.hash(number);
        }
    }
}
