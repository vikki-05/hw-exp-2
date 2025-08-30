import java.util.Scanner;

public class TextCompressor {
    static char[] getUniqueChars(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (sb.indexOf(String.valueOf(c)) == -1) sb.append(c);
        }
        return sb.toString().toCharArray();
    }

    static int[] countFrequencies(String text, char[] chars) {
        int[] freq = new int[chars.length];
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            for (int j = 0; j < chars.length; j++) {
                if (c == chars[j]) freq[j]++;
            }
        }
        return freq;
    }

    static String[][] generateCodes(char[] chars, int[] freq) {
        String[][] map = new String[chars.length][2];
        for (int i = 0; i < chars.length; i++) {
            map[i][0] = String.valueOf(chars[i]);
            map[i][1] = (i < 10 ? String.valueOf(i) : String.valueOf((char)('a' + i - 10)));
        }
        return map;
    }

    static String compress(String text, String[][] map) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            for (String[] pair : map) {
                if (pair[0].equals(ch)) {
                    sb.append(pair[1]);
                    break;
                }
            }
        }
        return sb.toString();
    }

    static String decompress(String compressed, String[][] map) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < compressed.length(); i++) {
            String ch = String.valueOf(compressed.charAt(i));
            for (String[] pair : map) {
                if (pair[1].equals(ch)) {
                    sb.append(pair[0]);
                    break;
                }
            }
        }
        return sb.toString();
    }

    static void displayAnalysis(String text, char[] chars, int[] freq, String[][] map, String compressed, String decompressed) {
        System.out.println("Character Frequency:");
        for (int i = 0; i < chars.length; i++) {
            System.out.println(chars[i] + " : " + freq[i]);
        }
        System.out.println("\nCompression Mapping:");
        for (String[] pair : map) {
            System.out.println(pair[0] + " -> " + pair[1]);
        }
        System.out.println("\nOriginal Text: " + text);
        System.out.println("Compressed Text: " + compressed);
        System.out.println("Decompressed Text: " + decompressed);
        double ratio = (double) compressed.length() / text.length() * 100;
        System.out.println("Compression Efficiency: " + (100 - ratio) + "%");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String text = sc.nextLine();
        char[] chars = getUniqueChars(text);
        int[] freq = countFrequencies(text, chars);
        String[][] map = generateCodes(chars, freq);
        String compressed = compress(text, map);
        String decompressed = decompress(compressed, map);
        displayAnalysis(text, chars, freq, map, compressed, decompressed);
    }
}
