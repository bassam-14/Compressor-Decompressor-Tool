package huffman;

import java.util.Map;
import java.util.HashMap;
import java.util.PriorityQueue;


public class HuffmanTree {

    private HuffmanNode root;

    public HuffmanTree(Map<ByteBlock, Integer> frequencyTable) {
        this.root = buildTree(frequencyTable);
    }

    public HuffmanNode getRoot() {
        return root;
    }

    private PriorityQueue<HuffmanNode> constructPriorityQueue(Map<ByteBlock, Integer> frequencyTable) {
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (Map.Entry<ByteBlock, Integer> entry : frequencyTable.entrySet()) {
            ByteBlock key = entry.getKey();
            Integer value = entry.getValue();
            pq.add(new HuffmanNode(key, value));
        }
        return pq;
    }

    public HuffmanNode buildTree(Map<ByteBlock, Integer> frequencyTable) {
        PriorityQueue<HuffmanNode> pq = constructPriorityQueue(frequencyTable);
        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            HuffmanNode parent = new HuffmanNode(left.getFrequency() + right.getFrequency(), left, right);
            pq.add(parent);
        }
        // Return root node
        return pq.poll();
    }

    public Map<ByteBlock, String> generateCodes() {
        Map<ByteBlock, String> codeMap = new HashMap<>();
        if (this.root != null){
            StringBuilder sb = new StringBuilder();
            generateCodeAux(this.root, sb, codeMap);
        }
        return codeMap;
    }
    
    private void generateCodeAux(HuffmanNode curr, StringBuilder sb, Map<ByteBlock, String> codeMap) {
        if (curr.isLeaf()) {
            codeMap.put(curr.getData(), sb.toString());
            return;
        }
        // Traverse left
        sb.append('0');
        generateCodeAux(curr.getLeft(), sb, codeMap);
        sb.deleteCharAt(sb.length() - 1);

        // Traverse right
        sb.append('1');
        generateCodeAux(curr.getRight(), sb, codeMap);
        sb.deleteCharAt(sb.length() - 1);
    }

}
