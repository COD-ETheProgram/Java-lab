import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.logging.Logger;

public class CaesarFilterWriter extends FilterWriter {
    private static final Logger LOGGER = Logger.getLogger("CryptoLogger");
    private final int keyShift;

    public CaesarFilterWriter(Writer out, char keyChar) {
        super(out);
        this.keyShift = keyChar;
        LOGGER.fine(() -> "Ініціалізовано CaesarFilterWriter зі зсувом: " + keyShift);
    }

    @Override
    public void write(int c) throws IOException {
        LOGGER.finest(() -> "Шифрування символу з кодом: " + c);
        super.write(c + keyShift);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        LOGGER.fine(() -> "Шифрування блоку довжиною " + len + " симв.");
        char[] shifted = new char[len];
        for (int i = 0; i < len; i++) {
            shifted[i] = (char) (cbuf[off + i] + keyShift);
        }
        super.write(shifted, 0, len);
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        write(str.toCharArray(), off, len);
    }
}
