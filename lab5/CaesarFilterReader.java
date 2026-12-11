import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;

public class CaesarFilterReader extends FilterReader {
    private final int keyShift;

    public CaesarFilterReader(Reader in, char keyChar) {
        super(in);
        this.keyShift = keyChar;
    }

    @Override
    public int read() throws IOException {
        int c = super.read();
        return (c == -1) ? -1 : (c - keyShift);
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int count = super.read(cbuf, off, len);
        if (count == -1) {
            return -1;
        }
        for (int i = 0; i < count; i++) {
            cbuf[off + i] = (char) (cbuf[off + i] - keyShift);
        }
        return count;
    }
}
