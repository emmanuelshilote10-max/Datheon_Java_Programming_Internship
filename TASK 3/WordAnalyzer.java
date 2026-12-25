import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Analyzes a UTF-8 text file without loading the whole file into memory. */
public final class WordAnalyzer {
    // Words consist of Unicode letters and numbers; punctuation separates words.
    private static final Pattern TOKENS = Pattern.compile("[\\p{L}\\p{N}]+|[.!?]+");

    private WordAnalyzer() { }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java WordAnalyzer <text-file>");
            System.exit(1);
        }

        Path file = Paths.get(args[0]);
        Map<String, Long> frequencies = new HashMap<>();
        long totalWords = 0;
        long sentenceCount = 0;
        boolean sentenceHasWords = false;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = TOKENS.matcher(line);
                while (matcher.find()) {
                    String token = matcher.group();
                    char first = token.charAt(0);
                    if (first == '.' || first == '!' || first == '?') {
                        if (sentenceHasWords) {
                            sentenceCount++;
                            sentenceHasWords = false;
                        }
                    } else {
                        String word = token.toLowerCase(Locale.ROOT);
                        frequencies.merge(word, 1L, Long::sum);
                        totalWords++;
                        sentenceHasWords = true;
                    }
                }
            }
        } catch (IOException | SecurityException e) {
            System.err.println("Unable to read file '" + file + "': " + e.getMessage());
            System.exit(1);
            return;
        }

        // Treat a final passage without terminal punctuation as a sentence.
        if (sentenceHasWords) {
            sentenceCount++;
        }
        double average = sentenceCount == 0 ? 0.0 : (double) totalWords / sentenceCount;
        System.out.println("Total words:             " + totalWords);
        System.out.println("Unique words:            " + frequencies.size());
        System.out.println("Sentences:               " + sentenceCount);
        System.out.printf(Locale.ROOT, "Average sentence length: %.2f words%n", average);
        System.out.println();
        System.out.println("Top 10 words");
        System.out.printf("%-6s %-24s %s%n", "Rank", "Word", "Count");
        System.out.println("----------------------------------------");

        List<Map.Entry<String, Long>> entries = new ArrayList<>(frequencies.entrySet());
        entries.sort(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                .reversed().thenComparing(Map.Entry::getKey));
        for (int i = 0; i < Math.min(10, entries.size()); i++) {
            Map.Entry<String, Long> entry = entries.get(i);
            System.out.printf("%-6d %-24s %d%n", i + 1, entry.getKey(), entry.getValue());
        }
        if (entries.isEmpty()) {
            System.out.println("(no words found)");
        }
    }
}
