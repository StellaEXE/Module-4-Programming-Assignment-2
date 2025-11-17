import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class KeywordCounter {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java KeywordCounter <java_file_name>");
            System.exit(1);
        }

        File file = new File(args[0]);
        if (!file.exists()) {
            System.out.println("File " + args[0] + " does not exist.");
            System.exit(1);
        }

        Set<String> keywords = new HashSet<>(Arrays.asList(
                "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
                "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
                "for", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new",
                "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super",
                "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void", "volatile", "while",
                "true", "false", "null" // Literals are also considered keywords in this context
        ));

        int keywordCount = 0;
        boolean inBlockComment = false;
        boolean inString = false;

        try (Scanner input = new Scanner(file)) {
            while (input.hasNextLine()) {
                String line = input.nextLine();

                for (int i = 0; i < line.length(); i++) {
                    char currentChar = line.charAt(i);

                    // Handle block comments
                    if (!inString && currentChar == '/' && i + 1 < line.length() && line.charAt(i + 1) == '*') {
                        inBlockComment = true;
                        i++; // Skip the '*'
                        continue;
                    }
                    if (inBlockComment && currentChar == '*' && i + 1 < line.length() && line.charAt(i + 1) == '/') {
                        inBlockComment = false;
                        i++; // Skip the '/'
                        continue;
                    }

                    // Handle line comments
                    if (!inString && !inBlockComment && currentChar == '/' && i + 1 < line.length()
                            && line.charAt(i + 1) == '/') {
                        break; // Rest of the line is a comment
                    }

                    // Handle strings
                    if (!inBlockComment && currentChar == '"') {
                        inString = !inString;
                        continue;
                    }

                    if (!inBlockComment && !inString) {
                        // Extract words and check if they are keywords
                        if (Character.isLetterOrDigit(currentChar) || currentChar == '_') {
                            StringBuilder wordBuilder = new StringBuilder();
                            while (i < line.length()
                                    && (Character.isLetterOrDigit(line.charAt(i)) || line.charAt(i) == '_')) {
                                wordBuilder.append(line.charAt(i));
                                i++;
                            }
                            String word = wordBuilder.toString();
                            if (keywords.contains(word)) {
                                keywordCount++;
                            }
                            i--; // Decrement i to re-evaluate the last character in the next loop iteration
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("Number of keywords in " + args[0] + ": " + keywordCount);
    }
}