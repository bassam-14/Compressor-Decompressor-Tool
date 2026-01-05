package huffman;

public class Main {
    public static void main(String[] args) {
        int argsLength = args.length;
        // Validate arguments
        if (argsLength < 2 || argsLength > 3) {
            System.out.println("Usage: java -jar Huffman.jar <compress|decompress> <input file> n");
            return;
        }
        String operation = args[0];
        String inputfile = args[1];
        if (!operation.equals("c") && !operation.equals("d")) {
            System.out.println("First argument must be 'c' for compress or 'd' for decompress.");
            return;
        }
        int n = 0;
        boolean isCompress = operation.equals("c");
        if (isCompress) {
            if (argsLength != 3) {
                System.out.println("Compression requires a third argument for 'n'.");
                return;
            }
            try {
                n = Integer.parseInt(args[2]);
                if (n <= 0) {
                    System.out.println("Third argument must be a positive integer for 'n'.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Third argument must be an integer for 'n'.");
                return;
            }
        } else {
            if (argsLength != 2) {
                System.out.println("Decompression requires only two arguments.");
                return;
            }
        }
        try {
            long startTime = System.currentTimeMillis();
            if (isCompress) {
                Compress compressor = new Compress();
                compressor.compress(inputfile, n);
            } else {
                Decompress decompressor = new Decompress();
                decompressor.decompress(inputfile);
            }
            long endTime = System.currentTimeMillis();
            System.out.println("Time taken: " + (endTime - startTime) + " ms");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("An error occurred: " + e.getMessage());
        }
    }
}