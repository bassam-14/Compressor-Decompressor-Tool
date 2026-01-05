package huffman;

import java.util.LinkedHashMap;
import java.util.Map;
import java.io.IOException;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;

public class Compress {
    private int paddingCount = 0;

    public void compress(String inputFile, int n) throws IOException {
        Map<ByteBlock, Integer> map = constructFrequencyTable(inputFile, n);
        HuffmanTree huffmanTree = new HuffmanTree(map);
        Map<ByteBlock, String> codeMap = huffmanTree.generateCodes();
        String outputFile = getOutputPath(inputFile, n);
        try (FileOutputStream fos = new FileOutputStream(outputFile);
                BufferedOutputStream out = new BufferedOutputStream(fos);
                DataOutputStream dos = new DataOutputStream(out);
                BitOutputStream bit = new BitOutputStream(out);) {

            // Write header
            writeHeader(dos, map, n);
            dos.flush();

            // Write Body
            writeBody(bit, inputFile, n, codeMap);
        }
    }

    private Map<ByteBlock, Integer> constructFrequencyTable(String inputFile, int n) throws IOException {
        Map<ByteBlock, Integer> frequencyTable = new LinkedHashMap<>();

        try (FileInputStream fis = new FileInputStream(inputFile);
                BufferedInputStream in = new BufferedInputStream(fis)) {
            byte[] buffer = new byte[n];
            int bytesRead;
            while (true) {
                bytesRead = in.readNBytes(buffer,0,n);
                if (bytesRead == 0) {
                    break; // End of file
                }
                if (bytesRead == n) {
                    byte[] copy = new byte[n];
                    System.arraycopy(buffer, 0, copy, 0, n);
                    ByteBlock block = new ByteBlock(copy);
                    frequencyTable.put(block, frequencyTable.getOrDefault(block, 0) + 1);
                } else {
                    // Save padding count
                    this.paddingCount = n - bytesRead;

                    byte[] lastBlock = new byte[n];
                    System.arraycopy(buffer, 0, lastBlock, 0, bytesRead);

                    // Rest of the bytes are already zero-initialized
                    ByteBlock block = new ByteBlock(lastBlock);
                    frequencyTable.put(block, frequencyTable.getOrDefault(block, 0) + 1);
                }
            }
        }
        return frequencyTable;
    }

    private String getOutputPath(String inputFile, int n) {
        File fileIn = new File(inputFile);
        String parentDir = fileIn.getParent();
        String newName = "8576." + n + "." + fileIn.getName() + ".hc";
        File fileOut = new File(parentDir, newName);

        // Get the full string path to pass to your write method
        String outputFilePath = fileOut.getAbsolutePath();
        return outputFilePath;
    }

    private void writeHeader(DataOutputStream dos, Map<ByteBlock, Integer> freqMap, int n) throws IOException {
        // Write n
        dos.writeInt(n);

        // Write padding count
        dos.writeInt(this.paddingCount);

        // Write number of unique byte blocks
        dos.writeInt(freqMap.size());

        // Write frequency table
        for (Map.Entry<ByteBlock, Integer> entry : freqMap.entrySet()) {
            ByteBlock block = entry.getKey();
            Integer frequency = entry.getValue();
            // Write byte block
            dos.write(block.getBytes());
            // Write frequency
            dos.writeInt(frequency);
        }
    }

    private void writeBody(BitOutputStream bit, String inputFile, int n, Map<ByteBlock, String> codeMap)
            throws IOException {
        try (FileInputStream fis = new FileInputStream(inputFile);
                BufferedInputStream in = new BufferedInputStream(fis)) {
            byte[] buffer = new byte[n];
            int bytesRead;
            while (true) {
                bytesRead = in.readNBytes(buffer,0,n);
                if (bytesRead == 0) {
                    break; // End of file
                }
                ByteBlock block;
                if (bytesRead == n) {
                    byte[] copy = new byte[n];
                    System.arraycopy(buffer, 0, copy, 0, n);
                    block = new ByteBlock(copy);
                } else {
                    byte[] lastBlock = new byte[n];
                    System.arraycopy(buffer, 0, lastBlock, 0, bytesRead);
                    block = new ByteBlock(lastBlock);
                }
                String code = codeMap.get(block);
                for (char c : code.toCharArray()) {
                    if (c == '0')
                        bit.writebit(0);
                    else
                        bit.writebit(1);
                }
            }
        }
    }
}