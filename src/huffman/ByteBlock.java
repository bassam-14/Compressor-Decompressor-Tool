package huffman;

import java.util.Arrays;

public class ByteBlock {
    private final byte[] bytes;

    public ByteBlock(byte[] bytes) {
        this.bytes = bytes;
    }

    public int size() {
        return bytes.length;
    }

    // Getter for byte array
    public byte[] getBytes() {
        return bytes;
    }
    // Override to hash the byte array
    @Override
    public int hashCode(){
        return Arrays.hashCode(bytes);
    }

    // Override equals to compare byte arrays
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        ByteBlock other = (ByteBlock) obj;
        return Arrays.equals(this.bytes, other.bytes);
    }
}
