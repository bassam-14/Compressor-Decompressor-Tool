package huffman;

public class HuffmanNode implements Comparable<HuffmanNode> {
    // Fields 
    private int frequency;
    private ByteBlock data;
    private HuffmanNode left;
    private HuffmanNode right;

    // Constructor for leaf nodes
    public HuffmanNode(ByteBlock data, int frequency) {
        this.data = data;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }
    // Constructor for internal nodes
    public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right) {
        this.data = null;
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }
    // Getters
    public int getFrequency() {
        return frequency;
    }
    public ByteBlock getData() {
        return data;
    }
    public HuffmanNode getLeft() {
        return left;
    }
    public HuffmanNode getRight() {
        return right;
    }
    // Check if node is leaf
    public boolean isLeaf() {
        return (this.left == null) && (this.right == null);
    }
    
    // Method required by comparable interface
    @Override
    public int compareTo(HuffmanNode other) {
        return Integer.compare(this.frequency, other.frequency);
    }
}