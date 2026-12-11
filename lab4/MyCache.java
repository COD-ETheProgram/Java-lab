public class MyCache<K, V> {
    private static class CacheNode<K, V> {
        K key;
        V value;
        CacheNode<K, V> next;
        CacheNode<K, V> prev, nextOrder;

        CacheNode(K key, V value, CacheNode<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private CacheNode<K, V>[] table;
    private final int capacity;
    private int size;
    private static final int TABLE_CAPACITY = 32;

    private CacheNode<K, V> head;
    private CacheNode<K, V> tail;

    @SuppressWarnings("unchecked")
    public MyCache(int capacity) {
        this.capacity = capacity;
        this.table = (CacheNode<K, V>[]) new CacheNode[TABLE_CAPACITY];
        this.size = 0;
    }

    private int hash(Object key) {
        if (key == null) return 0;
        return Math.abs(key.hashCode()) % TABLE_CAPACITY;
    }

    public V get(K key) {
        int bucket = hash(key);
        CacheNode<K, V> node = table[bucket];
        while (node != null) {
            if ((key == null && node.key == null) || (key != null && key.equals(node.key))) {
                moveToTail(node);
                return node.value;
            }
            node = node.next;
        }
        return null;
    }

    public void put(K key, V value) {
        int bucket = hash(key);
        CacheNode<K, V> node = table[bucket];

        while (node != null) {
            if ((key == null && node.key == null) || (key != null && key.equals(node.key))) {
                node.value = value;
                moveToTail(node);
                return;
            }
            node = node.next;
        }

        if (size >= capacity) {
            removeOldest();
        }

        CacheNode<K, V> newNode = new CacheNode<>(key, value, table[bucket]);
        table[bucket] = newNode;
        addToTail(newNode);
        size++;
    }

    // Wildcards для копіювання записів з іншого кешу сумісних типів
    public void putAll(MyCache<? extends K, ? extends V> otherCache) {
        if (otherCache == null) return;
        CacheNode<? extends K, ? extends V> current = otherCache.head;
        while (current != null) {
            put(current.key, current.value);
            current = current.nextOrder;
        }
    }

    private void addToTail(CacheNode<K, V> node) {
        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.nextOrder = node;
            node.prev = tail;
            tail = node;
        }
    }

    private void moveToTail(CacheNode<K, V> node) {
        if (node == tail) return;

        if (node == head) {
            head = node.nextOrder;
            if (head != null) head.prev = null;
        } else {
            node.prev.nextOrder = node.nextOrder;
            node.nextOrder.prev = node.prev;
        }

        node.nextOrder = null;
        node.prev = tail;
        tail.nextOrder = node;
        tail = node;
    }

    private void removeOldest() {
        if (head == null) return;
        CacheNode<K, V> oldest = head;

        head = head.nextOrder;
        if (head != null) head.prev = null;
        else tail = null;

        int bucket = hash(oldest.key);
        CacheNode<K, V> current = table[bucket];
        CacheNode<K, V> prevNode = null;

        while (current != null) {
            if (current == oldest) {
                if (prevNode == null) table[bucket] = current.next;
                else prevNode.next = current.next;
                size--;
                break;
            }
            prevNode = current;
            current = current.next;
        }
    }

    public int size() {
        return size;
    }
}