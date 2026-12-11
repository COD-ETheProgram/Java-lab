import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlTagCounter {

    public Map<String, Integer> countTagsFromUrl(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        StringBuilder htmlContent = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                htmlContent.append(line).append("\n");
            }
        }

        // Регулярний вираз для пошуку відкриваючих тегів (наприклад, <div>, <a href="...">)
        Pattern tagPattern = Pattern.compile("<\\s*([a-zA-Z][a-zA-Z0-9-]*)\\b[^>]*>");
        Matcher matcher = tagPattern.matcher(htmlContent.toString());

        Map<String, Integer> tagCounts = new HashMap<>();
        while (matcher.find()) {
            String tagName = matcher.group(1).toLowerCase();
            tagCounts.put(tagName, tagCounts.getOrDefault(tagName, 0) + 1);
        }
        return tagCounts;
    }

    // Виведення у лексикографічному порядку (за зростанням)
    public void printSortedAlphabetically(Map<String, Integer> tagCounts) {
        System.out.println("\n--- Теги в лексикографічному порядку (за зростанням) ---");
        Map<String, Integer> sortedMap = new TreeMap<>(tagCounts);
        for (Map.Entry<String, Integer> entry : sortedMap.entrySet()) {
            System.out.printf("<%-12s : %d%n", entry.getKey() + ">", entry.getValue());
        }
    }

    // Виведення в порядку зростання частоти появи тегів
    public void printSortedByFrequency(Map<String, Integer> tagCounts) {
        System.out.println("\n--- Теги в порядку зростання частоти появи ---");
        List<Map.Entry<String, Integer>> list = new ArrayList<>(tagCounts.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue()
                .thenComparing(Map.Entry.comparingByKey()));

        for (Map.Entry<String, Integer> entry : list) {
            System.out.printf("<%-12s : %d%n", entry.getKey() + ">", entry.getValue());
        }
    }
}
