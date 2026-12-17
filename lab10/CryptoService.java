import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CryptoService {
    private static final Logger LOGGER = Logger.getLogger("CryptoLogger");

    // Метод шифрування через FilterWriter
    public String encrypt(String text, char keyChar) throws IOException {
        if (text == null) {
            LOGGER.severe("Передано null замість тексту для шифрування.");
            throw new IllegalArgumentException("Текст для шифрування не може бути null");
        }
        if (text.isEmpty()) {
            LOGGER.warning("Отримано порожній рядок для шифрування.");
        }

        LOGGER.info("Початок шифрування тексту (довжина: " + text.length() + ", ключ: '" + keyChar + "').");
        LOGGER.fine("Детальний режим: підготовка StringWriter та CaesarFilterWriter.");

        StringWriter stringWriter = new StringWriter();
        try (CaesarFilterWriter filterWriter = new CaesarFilterWriter(stringWriter, keyChar)) {
            filterWriter.write(text);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Помилка вводу/виводу під час шифрування.", e);
            throw e;
        }

        String encrypted = stringWriter.toString();
        LOGGER.info("Шифрування успішно завершено.");
        return encrypted;
    }

    // Метод дешифрування через FilterReader
    public String decrypt(String encryptedText, char keyChar) throws IOException {
        if (encryptedText == null) {
            LOGGER.severe("Передано null замість зашифрованого тексту.");
            throw new IllegalArgumentException("Зашифрований текст не може бути null");
        }
        if (encryptedText.isEmpty()) {
            LOGGER.warning("Отримано порожній рядок для дешифрування.");
        }

        LOGGER.info("Початок дешифрування тексту (довжина: " + encryptedText.length() + ", ключ: '" + keyChar + "').");
        LOGGER.fine("Детальний режим: підготовка StringReader та CaesarFilterReader.");

        StringBuilder decrypted = new StringBuilder();
        try (CaesarFilterReader filterReader = new CaesarFilterReader(new StringReader(encryptedText), keyChar)) {
            int ch;
            while ((ch = filterReader.read()) != -1) {
                decrypted.append((char) ch);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Помилка вводу/виводу під час дешифрування.", e);
            throw e;
        }

        LOGGER.info("Дешифрування успішно завершено.");
        return decrypted.toString();
    }
}
