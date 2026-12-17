import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class StringReflectionDemo {

    private static void replaceStringValue(String target, String replacement)
            throws NoSuchFieldException, IllegalAccessException {
        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);

        Class<?> fieldType = valueField.getType();
        if (fieldType == char[].class) {
            // JDK 8: поле value має тип char[]
            valueField.set(target, replacement.toCharArray());
        } else if (fieldType == byte[].class) {
            // JDK 9+: Compact Strings (value має тип byte[], кодування зберігається в coder)
            Field coderField = String.class.getDeclaredField("coder");
            coderField.setAccessible(true);

            byte[] replacementBytes = (byte[]) valueField.get(replacement);
            byte replacementCoder = coderField.getByte(replacement);

            valueField.set(target, replacementBytes.clone());
            coderField.setByte(target, replacementCoder);
        } else {
            throw new IllegalStateException("Непідтримуваний тип поля value: " + fieldType.getName());
        }
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            // 1. Рядок, створений як строковий літерал
            String literalString = "Початковий літерал";
            String literalReplacement = "Змінений літерал";

            System.out.println("=== Спосіб 1: строковий літерал ===");
            System.out.println("До зміни:    " + literalString);
            replaceStringValue(literalString, literalReplacement);
            System.out.println("Після зміни: " + literalString);
            // Літерал із пулу рядків (String Pool) теж посилається на той самий об'єкт String
            System.out.println("Повторне звернення до того ж літералу: " + "Початковий літерал");

            // 2. Рядок, введений із клавіатури
            System.out.println("\n=== Спосіб 2: введення з клавіатури ===");
            System.out.print("Введіть початковий рядок: ");
            String inputString = scanner.nextLine();

            System.out.print("Введіть значення для заміни: ");
            String inputReplacement = scanner.nextLine();

            System.out.println("До зміни:    " + inputString);
            replaceStringValue(inputString, inputReplacement);
            System.out.println("Після зміни: " + inputString);
        } catch (ReflectiveOperationException e) {
            System.err.println("Помилка доступу через рефлексію: " + e.getMessage());
            System.err.println("Для JDK 16+ запустіть із прапором: --add-opens java.base/java.lang=ALL-UNNAMED");
        }
    }
}
