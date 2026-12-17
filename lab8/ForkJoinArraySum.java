import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoinArraySum {

    private static final int ARRAY_SIZE = 1_000_000;
    private static final int MAX_VALUE = 100;
    private static final int THRESHOLD = 20;

    static class ArraySumTask extends RecursiveTask<Long> {
        private final int[] array;
        private final int start;
        private final int end;

        public ArraySumTask(int[] array, int start, int end) {
            this.array = array;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {
            int length = end - start;
            if (length < THRESHOLD) {
                long sum = 0L;
                for (int i = start; i < end; i++) {
                    sum += array[i];
                }
                return sum;
            }

            int middle = start + (length / 2);
            ArraySumTask leftTask = new ArraySumTask(array, start, middle);
            ArraySumTask rightTask = new ArraySumTask(array, middle, end);

            leftTask.fork();
            long rightResult = rightTask.compute();
            long leftResult = leftTask.join();

            return leftResult + rightResult;
        }
    }

    public static void main(String[] args) {
        int[] numbers = new int[ARRAY_SIZE];
        Random random = new Random();
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = random.nextInt(MAX_VALUE + 1);
        }

        ForkJoinPool pool = new ForkJoinPool();
        try {
            long forkJoinSum = pool.invoke(new ArraySumTask(numbers, 0, numbers.length));

            long sequentialSum = 0L;
            for (int value : numbers) {
                sequentialSum += value;
            }

            System.out.println("Розмір масиву: " + numbers.length);
            System.out.println("Сума (ForkJoin): " + forkJoinSum);
            System.out.println("Сума (послідовна перевірка): " + sequentialSum);
            System.out.println("Результати збігаються: " + (forkJoinSum == sequentialSum));
        } finally {
            pool.shutdown();
        }
    }
}
