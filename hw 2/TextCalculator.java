import java.util.*;

public class TextCalculator {
    static class EvalResult {
        double value;
        String steps;
        EvalResult(double v, String s) { value = v; steps = s; }
    }

    static boolean validateExpression(String s) {
        int balance = 0;
        char lastNonSpace = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            int ascii = (int) ch;
            if (ch == ' ') continue;
            if ((ascii >= 48 && ascii <= 57) || ch == '.') {
                lastNonSpace = ch;
                continue;
            }
            if (ch == '(') {
                balance++;
                lastNonSpace = ch;
                continue;
            }
            if (ch == ')') {
                balance--;
                if (balance < 0) return false;
                if (lastNonSpace == '+' || lastNonSpace == '-' || lastNonSpace == '*' || lastNonSpace == '/' || lastNonSpace == '(') return false;
                lastNonSpace = ch;
                continue;
            }
            if (ch == '+' || ch == '-') {
                lastNonSpace = ch;
                continue;
            }
            if (ch == '*' || ch == '/') {
                if (lastNonSpace == 0) return false;
                if (!(Character.isDigit(lastNonSpace) || lastNonSpace == ')')) return false;
                lastNonSpace = ch;
                continue;
            }
            return false;
        }
        if (balance != 0) return false;
        if (lastNonSpace == 0) return false;
        if (lastNonSpace == '+' || lastNonSpace == '-' || lastNonSpace == '*' || lastNonSpace == '/') return false;
        return true;
    }

    static String formatNumber(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return Double.toString(v);
        if (v == Math.rint(v)) return Long.toString((long) Math.rint(v));
        return Double.toString(v);
    }

    static String reconstruct(List<Double> nums, List<Character> ops) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nums.size(); i++) {
            sb.append(formatNumber(nums.get(i)));
            if (i < ops.size()) {
                sb.append(' ').append(ops.get(i)).append(' ');
            }
        }
        return sb.toString();
    }

    static EvalResult evaluateSimple(String expr) {
        List<Double> nums = new ArrayList<>();
        List<Character> ops = new ArrayList<>();
        int n = expr.length();
        int i = 0;
        boolean expectNumber = true;
        while (i < n) {
            char ch = expr.charAt(i);
            if (ch == ' ') { i++; continue; }
            if ((ch == '+' || ch == '-') && expectNumber) {
                int sign = (ch == '-') ? -1 : 1;
                i++;
                while (i < n && expr.charAt(i) == ' ') i++;
                int j = i;
                boolean foundDigit = false;
                while (j < n && (Character.isDigit(expr.charAt(j)) || expr.charAt(j) == '.')) { foundDigit = true; j++; }
                if (!foundDigit) return new EvalResult(Double.NaN, "Error: expected number after unary sign\n");
                String numStr = expr.substring(i, j);
                double val = Double.parseDouble(numStr) * sign;
                nums.add(val);
                expectNumber = false;
                i = j;
                continue;
            }
            if (Character.isDigit(ch) || ch == '.') {
                int j = i;
                while (j < n && (Character.isDigit(expr.charAt(j)) || expr.charAt(j) == '.')) j++;
                String numStr = expr.substring(i, j);
                double val = Double.parseDouble(numStr);
                nums.add(val);
                expectNumber = false;
                i = j;
                continue;
            }
            if (ch == '+' || ch == '-' || ch == '*' || ch == '/') {
                if (expectNumber && !(ch == '+' || ch == '-')) return new EvalResult(Double.NaN, "Error: unexpected operator\n");
                ops.add(ch);
                expectNumber = true;
                i++;
                continue;
            }
            return new EvalResult(Double.NaN, "Error: invalid character encountered\n");
        }
        if (nums.size() == 0) return new EvalResult(Double.NaN, "Error: no numbers found\n");
        if (nums.size() != ops.size() + 1) return new EvalResult(Double.NaN, "Error: mismatch between numbers and operators\n");

        StringBuilder steps = new StringBuilder();
        steps.append("Start: ").append(reconstruct(nums, ops)).append("\n");
        int stepNo = 1;

        int idx = 0;
        while (idx < ops.size()) {
            char op = ops.get(idx);
            if (op == '*' || op == '/') {
                double a = nums.get(idx);
                double b = nums.get(idx + 1);
                double res = (op == '*') ? a * b : a / b;
                nums.set(idx, res);
                nums.remove(idx + 1);
                ops.remove(idx);
                steps.append("Step ").append(stepNo++).append(": ").append(formatNumber(a)).append(' ').append(op).append(' ').append(formatNumber(b)).append(" = ").append(formatNumber(res)).append("\n");
                steps.append(" => ").append(reconstruct(nums, ops)).append("\n");
            } else idx++;
        }

        while (ops.size() > 0) {
            double a = nums.get(0);
            double b = nums.get(1);
            char op = ops.get(0);
            double res = (op == '+') ? a + b : a - b;
            nums.set(0, res);
            nums.remove(1);
            ops.remove(0);
            steps.append("Step ").append(stepNo++).append(": ").append(formatNumber(a)).append(' ').append(op).append(' ').append(formatNumber(b)).append(" = ").append(formatNumber(res)).append("\n");
            steps.append(" => ").append(reconstruct(nums, ops)).append("\n");
        }

        return new EvalResult(nums.get(0), steps.toString());
    }

    static EvalResult evaluateExpression(String expr) {
        String s = expr;
        StringBuilder totalSteps = new StringBuilder();
        while (s.indexOf('(') != -1) {
            int open = s.lastIndexOf('(');
            int close = s.indexOf(')', open);
            if (close == -1) return new EvalResult(Double.NaN, "Error: mismatched parentheses\n");
            String inner = s.substring(open + 1, close);
            EvalResult innerRes = evaluateSimple(inner);
            totalSteps.append("Evaluating (").append(inner).append(") -> ").append(formatNumber(innerRes.value)).append("\n");
            totalSteps.append(innerRes.steps);
            s = s.substring(0, open) + formatNumber(innerRes.value) + s.substring(close + 1);
        }
        EvalResult finalRes = evaluateSimple(s);
        totalSteps.append("Evaluating ").append(s).append("\n");
        totalSteps.append(finalRes.steps);
        return new EvalResult(finalRes.value, totalSteps.toString());
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter number of expressions:");
        int n;
        try { n = Integer.parseInt(sc.nextLine().trim()); }
        catch (Exception e) { System.out.println("Invalid number"); sc.close(); return; }
        for (int i = 1; i <= n; i++) {
            System.out.println("\nEnter expression " + i + ":");
            String expr = sc.nextLine();
            System.out.println("Original Expression: " + expr);
            if (!validateExpression(expr)) {
                System.out.println("Invalid expression format. Skipping.");
                continue;
            }
            EvalResult res = evaluateExpression(expr);
            if (Double.isNaN(res.value)) {
                System.out.println("Error during evaluation:\n" + res.steps);
            } else {
                System.out.println("Calculation Steps:\n" + res.steps);
                System.out.println("Final Result: " + formatNumber(res.value));
            }
        }
        sc.close();
    }
}
