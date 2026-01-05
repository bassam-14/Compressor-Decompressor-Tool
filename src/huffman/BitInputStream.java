package huffman;

import java.io.InputStream;
import java.io.IOException;

public class BitInputStream implements AutoCloseable {
    private final InputStream in;
    private int currByte;
    private int bitsRemaining;

    public BitInputStream(InputStream in) {
        this.in = in;
        this.currByte = 0;
        this.bitsRemaining = 0;
    }
    public int readbit() throws IOException {
        if (bitsRemaining == 0) {
            currByte = in.read();
            if (currByte == -1) {
                return -1; // End of stream
            }
            bitsRemaining = 8;
        }
        bitsRemaining--;
        return (currByte >> bitsRemaining) & 1;
    }

    @Override
    public void close() throws IOException {
        in.close();
    }
}
