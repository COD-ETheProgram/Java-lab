import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

public class CryptoService {

    // Метод шифрування через FilterWriter
    public String encrypt(String text, char keyChar) throws IOException {
        StringWriter stringWriter = new StringWriter();
        try (CaesarFilterWriter filterWriter = new CaesarFilterWriter(stringWriter, keyChar)) {
            filterWriter.write(text);
        }
        return stringWriter.toString();
    }

    // Метод дешифрування через FilterReader
    public String decrypt(String encryptedText, char keyChar) throws IOException {
        StringBuilder decrypted = new StringBuilder();
        try (CaesarFilterReader filterReader = new CaesarFilterReader(new StringReader(encryptedText), keyChar)) {
            int ch;
            while ((ch = filterReader.read()) != -1) {
                decrypted.append((char) ch);
            }
        }
        return decrypted.toString();
    }
}
