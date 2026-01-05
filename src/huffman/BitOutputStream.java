package huffman;

import java.io.OutputStream;
import java.io.IOException;

public class BitOutputStream implements AutoCloseable {

    private final OutputStream out;
    private int currByte;
    private int numBitsFilled;

    public BitOutputStream(OutputStream out) {
        this.out = out;
        this.currByte = 0;
        this.numBitsFilled = 0;
    }

    public void writebit(int bit) throws IOException {
        currByte = (currByte << 1) | bit;
        numBitsFilled++;
        if (numBitsFilled == 8) {
            try {
                out.write(currByte);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            currByte = 0;
            numBitsFilled = 0;
        }
    }

    @Override
    public void close() throws IOException {
        // Handling remaining bits
        if (numBitsFilled > 0) {
            currByte = currByte << (8 - numBitsFilled);
            try {
                out.write(currByte);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        out.close();
    }
}
