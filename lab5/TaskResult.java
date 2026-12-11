import java.io.Serializable;
import java.util.Map;

public class TaskResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String maxWordsLine;
    private final int wordCount;
    private final String encryptedText;
    private final String decryptedText;
    private final String url;
    private final Map<String, Integer> tagFrequencies;

    public TaskResult(String maxWordsLine, int wordCount,
                      String encryptedText, String decryptedText,
                      String url, Map<String, Integer> tagFrequencies) {
        this.maxWordsLine = maxWordsLine;
        this.wordCount = wordCount;
        this.encryptedText = encryptedText;
        this.decryptedText = decryptedText;
        this.url = url;
        this.tagFrequencies = tagFrequencies;
    }

    public String getMaxWordsLine() { return maxWordsLine; }
    public int getWordCount() { return wordCount; }
    public String getEncryptedText() { return encryptedText; }
    public String getDecryptedText() { return decryptedText; }
    public String getUrl() { return url; }
    public Map<String, Integer> getTagFrequencies() { return tagFrequencies; }

    @Override
    public String toString() {
        return "=== ЗБЕРЕЖЕНІ РЕЗУЛЬТАТИ ===\n" +
               "1. Рядок із макс. кількістю слів (" + wordCount + " сл.): \"" + maxWordsLine + "\"\n" +
               "2. Зашифрований текст: " + encryptedText + "\n" +
               "   Дешифрований текст: " + decryptedText + "\n" +
               "3. Проаналізований URL: " + url + " (знайдено унікальних тегів: " +
               (tagFrequencies != null ? tagFrequencies.size() : 0) + ")";
    }
}
