package huffman;

import java.io.File;
import java.io.FileInputStream;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.io.FileOutputStream;
import java.io.BufferedOutputStream;

public class Decompress {

    private int n;
    private int paddingCount;
    private Map<ByteBlock, Integer> frequencyTable;

    public void decompress(String inputFile) throws IOException {
        String outputFile = getOutputFile(inputFile);
        try (FileInputStream fis = new FileInputStream(inputFile);
                BufferedInputStream in = new BufferedInputStream(fis);
                DataInputStream dis = new DataInputStream(in);
                BitInputStream bit = new BitInputStream(in);) {

            // Read header information
            readHeader(dis);

            // Reconstruct Huffman Tree
            HuffmanTree huffmanTree = new HuffmanTree(this.frequencyTable);
            HuffmanNode root = huffmanTree.getRoot();

            // Get total number of blocks
            long totalBlocks = 0;
            for (int freq : this.frequencyTable.values()) {
                totalBlocks += freq;
            }

            // Decompress body
            decompressBody(bit, outputFile, root, totalBlocks);

        }
    }

    private String getOutputFile(String inputFile) {

        File fileIn = new File(inputFile);
        String parentDir = fileIn.getParent();
        String originalName = fileIn.getName();

        // Check if it ends with .hc and strip it
        if (originalName.endsWith(".hc")) {
            originalName = originalName.substring(0, originalName.length() - 3);
        }

        String newName = "extracted" + originalName;

        File fileOut = new File(parentDir, newName);
        return fileOut.getAbsolutePath();
    }

    private void readHeader(DataInputStream dis) throws IOException {
        this.n = dis.readInt();
        this.paddingCount = dis.readInt();
        int blocks = dis.readInt();

        this.frequencyTable = new LinkedHashMap<>();

        for (int i = 0; i < blocks; i++) {
            byte[] blockBytes = new byte[n];
            dis.readFully(blockBytes);
            ByteBlock block = new ByteBlock(blockBytes);
            int frequency = dis.readInt();
            this.frequencyTable.put(block, frequency);
        }
    }

    private void decompressBody(BitInputStream bit, String outputFile, HuffmanNode root, long totalBlocks)
            throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFile);
                BufferedOutputStream out = new BufferedOutputStream(fos);) {
            HuffmanNode currentNode = root;
            long blocksWritten = 0;
            while (blocksWritten < totalBlocks) {
                int bitValue = bit.readbit();
                if (bitValue == -1) {
                    break; // End of stream
                }
                else if ( bitValue == 0 )
                    currentNode = currentNode.getLeft();
                else
                    currentNode = currentNode.getRight();
                if (currentNode.isLeaf()) {
                    byte[] data = currentNode.getData().getBytes();

                    // Handle padding for the last block
                    if (blocksWritten == totalBlocks - 1 && paddingCount > 0) {
                        out.write(data, 0, n - paddingCount);
                    } else {
                        out.write(data);
                    }
                    blocksWritten++;
                    currentNode = root;
                }
            }
        }
    }
}