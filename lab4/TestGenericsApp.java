import java.util.Arrays;

public class TestGenericsApp {
    public static void main(String[] args) {
        // 1. Тест Wildcard (? extends E) у списках: додаємо Integer та Double у Number
        MyList<Integer> integers = new MyArrayList<>();
        integers.add(10);
        integers.add(20);

        MyList<Double> doubles = new MyLinkedList<>();
        doubles.add(3.14);
        doubles.add(2.71);

        MyList<Number> numbers = new MyArrayList<>();
        numbers.addAll(integers); // Працює завдяки MyList<? extends E>
        numbers.addAll(doubles);  // Працює завдяки MyList<? extends E>
        System.out.println("Список Number після addAll з підтипами: " + Arrays.toString(numbers.toArray()));

        // 2. Тест Wildcard (? super E): копіюємо String у Object
        MyList<String> strings = new MyLinkedList<>();
        strings.add("Java");
        strings.add("Generics");

        MyList<Object> objects = new MyArrayList<>();
        strings.copyTo(objects); // Працює завдяки MyList<? super E>
        System.out.println("Список Object після copyTo: " + Arrays.toString(objects.toArray()));

        // 3. Тест MyLinkedHashSet<Number> із додаванням Integer
        MyLinkedHashSet<Number> numberSet = new MyLinkedHashSet<>();
        numberSet.addAll(integers);
        numberSet.add(10); // дублікат ігнорується
        System.out.println("Множина Number: " + Arrays.toString(numberSet.toArray()));

        // 4. Тест MyCache<Number, CharSequence> із додаванням MyCache<Integer, String>
        MyCache<Integer, String> intStringCache = new MyCache<>(2);
        intStringCache.put(1, "Один");
        intStringCache.put(2, "Два");

        MyCache<Number, CharSequence> generalCache = new MyCache<>(3);
        generalCache.putAll(intStringCache); // Працює завдяки <? extends K, ? extends V>
        System.out.println("Отримано з узагальненого кешу за ключем 1: " + generalCache.get(1));
    }
}