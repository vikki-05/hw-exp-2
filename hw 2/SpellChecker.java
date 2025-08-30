import java.util.Scanner;

public class SpellChecker {
    public static String[] splitWords(String sentence) {
        String[] words = new String[sentence.length()];
        int count = 0, start = 0;
        for (int i = 0; i < sentence.length(); i++) {
            char c = sentence.charAt(i);
            if (c == ' ' || c == '.' || c == ',' || c == '!' || c == '?') {
                if (start < i) {
                    words[count++] = sentence.substring(start, i);
                }
                start = i + 1;
            }
        }
        if (start < sentence.length()) {
            words[count++] = sentence.substring(start);
        }
        String[] result = new String[count];
        for (int i = 0; i < count; i++) result[i] = words[i];
        return result;
    }

    public static int stringDistance(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) {
            for (int j = 0; j <= n; j++) {
                if (i == 0) dp[i][j] = j;
                else if (j == 0) dp[i][j] = i;
                else if (a.charAt(i - 1) == b.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1];
                else dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],
                        Math.min(dp[i - 1][j], dp[i][j - 1]));
            }
        }
        return dp[m][n];
    }

    public static String findClosestWord(String word, String[] dict) {
        int minDist = Integer.MAX_VALUE;
        String closest = word;
        for (String d : dict) {
            int dist = stringDistance(word, d);
            if (dist < minDist) {
                minDist = dist;
                closest = d;
            }
        }
        if (minDist <= 2) return closest;
        return word;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter sentence:");
        String sentence = sc.nextLine();
        String[] dictionary = {"this", "is", "a", "simple", "spell", "checker", "program", "java"};
        String[] words = splitWords(sentence);
        System.out.printf("%-15s %-15s %-10s %-15s\n", "Word", "Suggestion", "Distance", "Status");
        for (String w : words) {
            String suggestion = findClosestWord(w, dictionary);
            int dist = stringDistance(w, suggestion);
            String status = (dist == 0) ? "Correct" : "Misspelled";
            System.out.printf("%-15s %-15s %-10d %-15s\n", w, suggestion, dist, status);
        }
    }
}
