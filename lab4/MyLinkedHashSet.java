import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedHashSet<E> implements Iterable<E> {
    private static class Entry<E> {
        E key;
        Entry<E> next;
        Entry<E> before, after;

        Entry(E key, Entry<E> next) {
            this.key = key;
            this.next = next;
        }
    }

    private Entry<E>[] table;
    private int size;
    private static final int CAPACITY = 16;

    private Entry<E> head;
    private Entry<E> tail;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Entry<E>[]) new Entry[CAPACITY];
        size = 0;
    }

    private int hash(Object key) {
        if (key == null) return 0;
        return Math.abs(key.hashCode()) % CAPACITY;
    }

    public boolean add(E key) {
        int bucket = hash(key);
        Entry<E> current = table[bucket];

        while (current != null) {
            if (key == null && current.key == null) return false;
            if (key != null && key.equals(current.key)) return false;
            current = current.next;
        }

        Entry<E> newEntry = new Entry<>(key, table[bucket]);
        table[bucket] = newEntry;

        if (head == null) {
            head = newEntry;
            tail = newEntry;
        } else {
            tail.after = newEntry;
            newEntry.before = tail;
            tail = newEntry;
        }

        size++;
        return true;
    }

    // Wildcard з обмеженням зверху (? extends E)
    public boolean addAll(Iterable<? extends E> elements) {
        if (elements == null) return false;
        boolean modified = false;
        for (E element : elements) {
            if (add(element)) {
                modified = true;
            }
        }
        return modified;
    }

    public boolean contains(Object key) {
        int bucket = hash(key);
        Entry<E> current = table[bucket];
        while (current != null) {
            if (key == null && current.key == null) return true;
            if (key != null && key.equals(current.key)) return true;
            current = current.next;
        }
        return false;
    }

    // Unbounded wildcard (?) для перевірки наявності елементів будь-якого типу
    public boolean containsAll(Iterable<?> elements) {
        if (elements == null) return true;
        for (Object element : elements) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    public int size() {
        return size;
    }

    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        Entry<E> current = head;
        while (current != null) {
            result[i++] = current.key;
            current = current.after;
        }
        return result;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Entry<E> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E key = current.key;
                current = current.after;
                return key;
            }
        };
    }
}