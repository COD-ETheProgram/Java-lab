import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;
import java.util.logging.Logger;

public class CaesarFilterReader extends FilterReader {
    private static final Logger LOGGER = Logger.getLogger("CryptoLogger");
    private final int keyShift;

    public CaesarFilterReader(Reader in, char keyChar) {
        super(in);
        this.keyShift = keyChar;
        LOGGER.fine(() -> "Ініціалізовано CaesarFilterReader зі зсувом: " + keyShift);
    }

    @Override
    public int read() throws IOException {
        int c = super.read();
        if (c == -1) {
            LOGGER.finer("Досягнуто кінця зашифрованого потоку.");
            return -1;
        }
        LOGGER.finest(() -> "Дешифрування символу з кодом: " + c);
        return c - keyShift;
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int count = super.read(cbuf, off, len);
        if (count == -1) {
            return -1;
        }
        LOGGER.fine(() -> "Дешифрування блоку довжиною " + count + " симв.");
        for (int i = 0; i < count; i++) {
            cbuf[off + i] = (char) (cbuf[off + i] - keyShift);
        }
        return count;
    }
}
