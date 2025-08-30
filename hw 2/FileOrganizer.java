import java.util.*;
import java.text.SimpleDateFormat;

public class FileOrganizer {
    static class FileInfo {
        String original;
        String name;
        String extension;
        String category;
        String subcategory;
        String newName;
        boolean valid;
    }

    static FileInfo extract(String file) {
        FileInfo info = new FileInfo();
        info.original = file;
        int dot = file.lastIndexOf('.');
        if (dot == -1 || dot == file.length() - 1) {
            info.valid = false;
            info.name = file;
            info.extension = "";
        } else {
            info.name = file.substring(0, dot);
            info.extension = file.substring(dot + 1).toLowerCase();
            info.valid = true;
        }
        return info;
    }

    static void categorize(FileInfo f) {
        String ext = f.extension;
        if (ext.equals("txt") || ext.equals("doc")) f.category = "Document";
        else if (ext.equals("jpg") || ext.equals("png")) f.category = "Image";
        else if (ext.equals("mp4") || ext.equals("mp3")) f.category = "Media";
        else f.category = "Unknown";
    }

    static void generateNewName(FileInfo f, Map<String, Integer> counter) {
        String date = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String base = f.category + "_" + date;
        int c = counter.getOrDefault(base, 0) + 1;
        counter.put(base, c);
        f.newName = base + "_" + c + "." + f.extension;
    }

    static void analyzeContent(FileInfo f, String content) {
        if (f.extension.equals("txt") || f.extension.equals("doc")) {
            if (content.toLowerCase().contains("resume")) f.subcategory = "Resume";
            else if (content.toLowerCase().contains("report")) f.subcategory = "Report";
            else if (content.toLowerCase().contains("class") || content.toLowerCase().contains("public")) f.subcategory = "Code";
            else f.subcategory = "General";
        } else f.subcategory = "-";
    }

    static void report(List<FileInfo> files) {
        System.out.printf("%-20s %-12s %-12s %-20s %-15s\n", "Original", "Category", "Subcat", "NewName", "Valid");
        for (FileInfo f : files) {
            System.out.printf("%-20s %-12s %-12s %-20s %-15s\n", f.original, f.category, f.subcategory, f.newName, f.valid);
        }
    }

    static void categoryStats(List<FileInfo> files) {
        Map<String, Integer> counts = new HashMap<>();
        for (FileInfo f : files) counts.put(f.category, counts.getOrDefault(f.category, 0) + 1);
        System.out.println("\nCategory Counts:");
        for (String c : counts.keySet()) System.out.println(c + ": " + counts.get(c));
    }

    static void renameCommands(List<FileInfo> files) {
        System.out.println("\nBatch Rename Commands:");
        for (FileInfo f : files) {
            if (f.valid) System.out.println("rename " + f.original + " -> " + f.newName);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<FileInfo> files = new ArrayList<>();
        Map<String, Integer> counter = new HashMap<>();
        System.out.println("Enter file names (empty line to stop):");
        while (true) {
            String line = sc.nextLine();
            if (line.isEmpty()) break;
            FileInfo f = extract(line);
            categorize(f);
            generateNewName(f, counter);
            analyzeContent(f, f.extension.equals("txt") ? "sample resume content" : "");
            files.add(f);
        }
        report(files);
        categoryStats(files);
        renameCommands(files);
    }
}
