public interface MyList<E> extends Iterable<E> {
    void add(E e);
    void add(int index, E element);
    void addAll(E[] c);
    void addAll(int index, E[] c);

    // Wildcards (PECS: Producer Extends, Consumer Super)
    boolean addAll(MyList<? extends E> c);
    boolean addAll(int index, MyList<? extends E> c);
    void copyTo(MyList<? super E> destination);

    E get(int index);
    E remove(int index);
    void set(int index, E element);
    int indexOf(Object o);
    int size();
    Object[] toArray();
}