import java.util.*;

public class PasswordAnalyzer {
    static Scanner sc = new Scanner(System.in);
    static Random rand = new Random();

    static int[] analyze(String password) {
        int upper = 0, lower = 0, digits = 0, special = 0;
        for (char c : password.toCharArray()) {
            int ascii = (int) c;
            if (ascii >= 65 && ascii <= 90) upper++;
            else if (ascii >= 97 && ascii <= 122) lower++;
            else if (ascii >= 48 && ascii <= 57) digits++;
            else if (ascii >= 33 && ascii <= 126) special++;
        }
        return new int[]{upper, lower, digits, special};
    }

    static int calculateScore(String password, int[] counts) {
        int score = 0;
        if (password.length() > 8) score += (password.length() - 8) * 2;
        int variety = 0;
        for (int c : counts) if (c > 0) variety++;
        score += variety * 10;
        String lower = password.toLowerCase();
        if (lower.contains("123") || lower.contains("abc") || lower.contains("qwerty")) score -= 10;
        return score;
    }

    static String getStrength(int score) {
        if (score <= 20) return "Weak";
        else if (score <= 50) return "Medium";
        else return "Strong";
    }

    static String generatePassword(int length) {
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "!@#$%^&*()-_=+[]{};:,.<>?";
        String all = upper + lower + digits + special;

        StringBuilder sb = new StringBuilder();
        sb.append(upper.charAt(rand.nextInt(upper.length())));
        sb.append(lower.charAt(rand.nextInt(lower.length())));
        sb.append(digits.charAt(rand.nextInt(digits.length())));
        sb.append(special.charAt(rand.nextInt(special.length())));

        for (int i = 4; i < length; i++) {
            sb.append(all.charAt(rand.nextInt(all.length())));
        }

        List<Character> chars = new ArrayList<>();
        for (char c : sb.toString().toCharArray()) chars.add(c);
        Collections.shuffle(chars);
        StringBuilder result = new StringBuilder();
        for (char c : chars) result.append(c);
        return result.toString();
    }

    static void display(List<String> passwords) {
        System.out.printf("%-15s %-7s %-9s %-11s %-7s %-14s %-6s %-10s\n", "Password", "Length", "Uppercase", "Lowercase", "Digits", "SpecialChars", "Score", "Strength");
        for (String pwd : passwords) {
            int[] counts = analyze(pwd);
            int score = calculateScore(pwd, counts);
            String strength = getStrength(score);
            System.out.printf("%-15s %-7d %-9d %-11d %-7d %-14d %-6d %-10s\n", pwd, pwd.length(), counts[0], counts[1], counts[2], counts[3], score, strength);
        }
    }

    public static void main(String[] args) {
        System.out.println("Enter number of passwords to analyze:");
        int n = sc.nextInt();
        sc.nextLine();
        List<String> passwords = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            System.out.println("Enter password " + (i + 1) + ":");
            passwords.add(sc.nextLine());
        }
        display(passwords);
        System.out.println("Enter desired length for generated password:");
        int len = sc.nextInt();
        System.out.println("Generated Strong Password: " + generatePassword(len));
    }
}
