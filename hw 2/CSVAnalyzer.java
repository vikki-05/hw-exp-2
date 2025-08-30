import java.util.*;

public class CSVAnalyzer {
    static List<List<String>> parseCSV(String input) {
        List<List<String>> data = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '\"') inQuotes = !inQuotes;
            else if (c == ',' && !inQuotes) {
                row.add(field.toString());
                field.setLength(0);
            } else if (c == '\n' && !inQuotes) {
                row.add(field.toString());
                field.setLength(0);
                data.add(row);
                row = new ArrayList<>();
            } else field.append(c);
        }
        if (field.length() > 0) row.add(field.toString());
        if (!row.isEmpty()) data.add(row);
        return data;
    }

    static List<List<String>> cleanData(List<List<String>> data) {
        List<List<String>> cleaned = new ArrayList<>();
        for (List<String> row : data) {
            List<String> newRow = new ArrayList<>();
            for (String f : row) {
                String val = f.trim();
                newRow.add(val.isEmpty() ? "MISSING" : val);
            }
            cleaned.add(newRow);
        }
        return cleaned;
    }

    static boolean isNumeric(String s) {
        if (s.equals("MISSING")) return false;
        for (int i = 0; i < s.length(); i++) if (!Character.isDigit(s.charAt(i)) && s.charAt(i) != '.') return false;
        return true;
    }

    static void analyze(List<List<String>> data) {
        int cols = data.get(0).size();
        int rows = data.size();
        for (int j = 0; j < cols; j++) {
            boolean numeric = true;
            for (int i = 1; i < rows; i++) if (!isNumeric(data.get(i).get(j))) { numeric = false; break; }
            if (numeric) {
                double min = Double.MAX_VALUE, max = -Double.MAX_VALUE, sum = 0;
                int count = 0;
                for (int i = 1; i < rows; i++) {
                    String s = data.get(i).get(j);
                    if (isNumeric(s)) {
                        double v = Double.parseDouble(s);
                        min = Math.min(min, v);
                        max = Math.max(max, v);
                        sum += v;
                        count++;
                    }
                }
                System.out.println("Column " + data.get(0).get(j) + " -> Min: " + min + " Max: " + max + " Avg: " + (count > 0 ? sum/count : 0));
            } else {
                Set<String> unique = new HashSet<>();
                int missing = 0;
                for (int i = 1; i < rows; i++) {
                    String s = data.get(i).get(j);
                    if (s.equals("MISSING")) missing++;
                    else unique.add(s);
                }
                System.out.println("Column " + data.get(0).get(j) + " -> Unique Values: " + unique.size() + " Missing: " + missing);
            }
        }
    }

    static void formatTable(List<List<String>> data) {
        int cols = data.get(0).size();
        int[] widths = new int[cols];
        for (int j = 0; j < cols; j++) {
            int maxw = 0;
            for (List<String> row : data) maxw = Math.max(maxw, row.get(j).length());
            widths[j] = maxw + 2;
        }
        StringBuilder sb = new StringBuilder();
        for (List<String> row : data) {
            for (int j = 0; j < cols; j++) {
                sb.append(String.format("%-" + widths[j] + "s", row.get(j)));
            }
            sb.append("\n");
        }
        System.out.println(sb);
    }

    static void summary(List<List<String>> data) {
        int rows = data.size()-1, cols = data.get(0).size();
        int missing = 0, total = 0;
        for (int i = 1; i < data.size(); i++) {
            for (int j = 0; j < cols; j++) {
                total++;
                if (data.get(i).get(j).equals("MISSING")) missing++;
            }
        }
        double completeness = 100.0 * (total - missing) / total;
        System.out.println("Records: " + rows);
        System.out.println("Columns: " + cols);
        System.out.println("Missing values: " + missing);
        System.out.println("Completeness: " + completeness + "%");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StringBuilder input = new StringBuilder();
        System.out.println("Enter CSV data (end with empty line):");
        while (true) {
            String line = sc.nextLine();
            if (line.isEmpty()) break;
            input.append(line).append("\n");
        }
        List<List<String>> data = parseCSV(input.toString());
        data = cleanData(data);
        System.out.println("\nFormatted Table:");
        formatTable(data);
        System.out.println("Analysis:");
        analyze(data);
        System.out.println("\nSummary Report:");
        summary(data);
    }
}
