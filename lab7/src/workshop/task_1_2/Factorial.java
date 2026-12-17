package workshop.task_1_2;

import java.util.stream.LongStream;

/**
 * Created by olenasyrota on 6/28/16.
 */
public class Factorial {

    // Option 2: LongStream.rangeClosed + reduce
    public static long factorial(long i) {
        if (i < 0) {
            throw new IllegalArgumentException("Factorial is undefined for negative numbers: " + i);
        }
        return LongStream.rangeClosed(1, i)
                .reduce(1L, (a, b) -> a * b);
    }

    // Option 1: LongStream.iterate + limit + reduce
    public static long factorialWithIterate(long i) {
        if (i < 0) {
            throw new IllegalArgumentException("Factorial is undefined for negative numbers: " + i);
        }
        return LongStream.iterate(1L, n -> n + 1)
                .limit(i)
                .reduce(1L, (a, b) -> a * b);
    }
}
