package si.barbarakralj.library.resource;

import java.util.concurrent.atomic.AtomicLong;

public class IsbnGenerator {

    private static final AtomicLong COUNTER = new AtomicLong(0);

    public static String generate() {
        String prefix = String.format("978%09d", COUNTER.incrementAndGet());
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int d = prefix.charAt(i) - '0';
            sum += (i % 2 == 0) ? d : d * 3;
        }
        int check = (10 - (sum % 10)) % 10;
        return prefix + check;
    }
}
