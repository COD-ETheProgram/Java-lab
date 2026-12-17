import java.util.concurrent.atomic.AtomicInteger;

public class ProducerConsumerRingBufferTask {

    static class RingBuffer<T> {
        private static final class Node<T> {
            T value;
            Node<T> next;
        }

        private Node<T> head;
        private Node<T> tail;

        public RingBuffer(int capacity) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("Ємність буфера має бути більшою за 0");
            }
            // Один додатковий вузол дозволяє відрізнити повний буфер від порожнього (head == tail)
            Node<T> first = new Node<>();
            Node<T> current = first;
            for (int i = 1; i < capacity + 1; i++) {
                current.next = new Node<>();
                current = current.next;
            }
            current.next = first;

            this.head = first;
            this.tail = first;
        }

        public synchronized void put(T item) throws InterruptedException {
            while (tail.next == head) {
                wait();
            }
            tail.value = item;
            tail = tail.next;
            notifyAll();
        }

        public synchronized T take() throws InterruptedException {
            while (head == tail) {
                wait();
            }
            T item = head.value;
            head.value = null;
            head = head.next;
            notifyAll();
            return item;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        final int bufferCapacity = 16;
        final int producerCount = 5;
        final int translatorCount = 2;
        final int messagesToRead = 100;

        RingBuffer<String> firstBuffer = new RingBuffer<>(bufferCapacity);
        RingBuffer<String> secondBuffer = new RingBuffer<>(bufferCapacity);
        AtomicInteger messageCounter = new AtomicInteger(1);

        // П'ять потоків-демонів генерують рядки у перший кільцевий буфер
        for (int i = 1; i <= producerCount; i++) {
            final int threadNumber = i;
            Thread producer = new Thread(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        int msgId = messageCounter.getAndIncrement();
                        String msg = "Потік № " + threadNumber + " згенерував повідомлення " + msgId;
                        firstBuffer.put(msg);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Producer-" + threadNumber);
            producer.setDaemon(true);
            producer.start();
        }

        // Два потоки-демони перекладають рядки з першого буфера у другий
        for (int i = 1; i <= translatorCount; i++) {
            final int threadNumber = producerCount + i;
            Thread translator = new Thread(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        String original = firstBuffer.take();
                        String translated = "Потік № " + threadNumber + " переклав повідомлення [" + original + "]";
                        secondBuffer.put(translated);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Translator-" + threadNumber);
            translator.setDaemon(true);
            translator.start();
        }

        // Основний потік вичитує та друкує 100 повідомлень із другого буфера
        for (int i = 1; i <= messagesToRead; i++) {
            String message = secondBuffer.take();
            System.out.println(i + ". " + message);
        }
    }
}
