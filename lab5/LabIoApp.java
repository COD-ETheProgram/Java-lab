import java.io.IOException;
import java.util.Map;
import java.util.Scanner;

public class LabIoApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FileManager fileManager = new FileManager();
        CryptoService cryptoService = new CryptoService();
        HtmlTagCounter tagCounter = new HtmlTagCounter();

        TaskResult lastResult = null;
        boolean running = true;

        while (running) {
            System.out.println("\n================ МЕНЮ ПРОГРАМИ ================");
            System.out.println("1. Виконати всі 3 завдання (введення даних з клавіатури)");
            System.out.println("2. Зберегти результати у файл (серіалізація)");
            System.out.println("3. Завантажити результати з файлу (десеріалізація)");
            System.out.println("4. Створити тестовий текстовий файл (sample.txt)");
            System.out.println("0. Вихід");
            System.out.print("Оберіть дію: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        // --- ЗАВДАННЯ 1 ---
                        System.out.print("Введіть шлях до вхідного текстового файлу (наприклад, sample.txt): ");
                        String inputFilePath = scanner.nextLine().trim();
                        if (inputFilePath.isEmpty()) {
                            throw new IllegalArgumentException("Шлях до файлу не може бути порожнім!");
                        }

                        String[] maxLineData = fileManager.findLineWithMaxWords(inputFilePath);
                        String maxLine = maxLineData[0];
                        int maxWords = Integer.parseInt(maxLineData[1]);
                        System.out.println("\n[Результат 1] Рядок з макс. кількістю слів (" + maxWords + " сл.):");
                        System.out.println("-> " + maxLine);

                        // --- ЗАВДАННЯ 2 ---
                        System.out.print("\nВведіть текст для шифрування (або натисніть Enter, щоб зашифрувати знайдений рядок): ");
                        String textToEncrypt = scanner.nextLine();
                        if (textToEncrypt.isEmpty()) {
                            textToEncrypt = maxLine;
                        }

                        System.out.print("Введіть ключовий символ (1 символ): ");
                        String keyInput = scanner.nextLine();
                        if (keyInput.isEmpty()) {
                            throw new IllegalArgumentException("Ключовий символ не може бути порожнім!");
                        }
                        char keyChar = keyInput.charAt(0);

                        String encrypted = cryptoService.encrypt(textToEncrypt, keyChar);
                        String decrypted = cryptoService.decrypt(encrypted, keyChar);
                        System.out.println("[Результат 2] Зашифрований потік: " + encrypted);
                        System.out.println("[Результат 2] Дешифрований потік: " + decrypted);

                        // --- ЗАВДАННЯ 3 ---
                        System.out.print("\nВведіть URL сторінки (наприклад, https://example.com): ");
                        String urlInput = scanner.nextLine().trim();
                        if (urlInput.isEmpty()) {
                            urlInput = "https://example.com";
                            System.out.println("Використано URL за замовчуванням: " + urlInput);
                        }

                        Map<String, Integer> tags = tagCounter.countTagsFromUrl(urlInput);
                        tagCounter.printSortedAlphabetically(tags);
                        tagCounter.printSortedByFrequency(tags);

                        lastResult = new TaskResult(maxLine, maxWords, encrypted, decrypted, urlInput, tags);
                        break;

                    case "2":
                        if (lastResult == null) {
                            System.out.println("[Попередження] Спочатку виконайте завдання (пункт 1)!");
                            break;
                        }
                        System.out.print("Введіть розташування та ім'я файлу для збереження (наприклад, data/result.dat): ");
                        String savePath = scanner.nextLine().trim();
                        if (savePath.isEmpty()) {
                            throw new IllegalArgumentException("Ім'я файлу для збереження не може бути порожнім!");
                        }
                        fileManager.saveResultToFile(lastResult, savePath);
                        System.out.println("[Успіх] Об'єкт успішно серіалізовано у файл: " + savePath);
                        break;

                    case "3":
                        System.out.print("Введіть шлях до файлу для завантаження даних: ");
                        String loadPath = scanner.nextLine().trim();
                        if (loadPath.isEmpty()) {
                            throw new IllegalArgumentException("Шлях до файлу не може бути порожнім!");
                        }
                        TaskResult loaded = fileManager.loadResultFromFile(loadPath);
                        System.out.println("\n" + loaded);
                        if (loaded.getTagFrequencies() != null && !loaded.getTagFrequencies().isEmpty()) {
                            tagCounter.printSortedAlphabetically(loaded.getTagFrequencies());
                            tagCounter.printSortedByFrequency(loaded.getTagFrequencies());
                        }
                        break;

                    case "4":
                        fileManager.createSampleTextFile("sample.txt");
                        System.out.println("[Успіх] Тестовий файл 'sample.txt' створено у корені проєкту.");
                        break;

                    case "0":
                        running = false;
                        System.out.println("Роботу програми завершено.");
                        break;

                    default:
                        System.out.println("[Помилка] Невідома команда. Оберіть пункт від 0 до 4.");
                }
            } catch (IllegalArgumentException e) {
                System.err.println("[Помилка введення даних] " + e.getMessage());
            } catch (IOException e) {
                System.err.println("[Помилка вводу/виводу або мережі] " + e.getMessage());
            } catch (ClassNotFoundException e) {
                System.err.println("[Помилка десеріалізації] Клас об'єкта не знайдено: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Непередбачена помилка] " + e.getMessage());
            }
        }
        scanner.close();
    }
}
