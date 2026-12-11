import java.io.*;
import java.nio.charset.StandardCharsets;

public class FileManager {

    // Пошук рядка з максимальною кількістю слів у файлі
    public String[] findLineWithMaxWords(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("Файл не знайдено за шляхом: " + filePath);
        }

        String maxLine = "";
        int maxWords = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                int count = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
                if (count > maxWords) {
                    maxWords = count;
                    maxLine = line;
                }
            }
        }
        return new String[]{maxLine, String.valueOf(maxWords)};
    }

    // Збереження об'єкта через ObjectOutputStream (серіалізація за замовчуванням)
    public void saveResultToFile(TaskResult result, String filePath) throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(result);
        }
    }

    // Зчитування серіалізованого об'єкта через ObjectInputStream
    public TaskResult loadResultFromFile(String filePath) throws IOException, ClassNotFoundException {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("Файл зі збереженими даними не знайдено: " + filePath);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (TaskResult) ois.readObject();
        }
    }

    // Допоміжний метод для створення тестового текстового файлу
    public void createSampleTextFile(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            writer.write("Перший короткий рядок.\n");
            writer.write("Цей рядок містить значно більше слів для перевірки роботи алгоритму пошуку максимуму.\n");
            writer.write("Третій рядок тексту.\n");
        }
    }
}
