package io.github.ryanpeng69.skgit.features;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Syntax highlighter for Skript code.
 * Tokenizes Skript source into strings, keywords, types, and numbers,
 * then returns an Adventure {@link Component} with colored segments.
 * <p>
 * From <a href="https://skripthub.net/scripts/ryanpeng69/editor.988/">editor.sk by RyanPeng69</a>
 */
public class SkriptCodeHighlighter {

    private static final TextColor COLOR_STRING  = TextColor.fromHexString("#ce9178");
    private static final TextColor COLOR_KEYWORD = TextColor.fromHexString("#569cd6");
    private static final TextColor COLOR_TYPE    = TextColor.fromHexString("#4EC9B0");
    private static final TextColor COLOR_NUMBER  = TextColor.fromHexString("#b5cea8");
    private static final TextColor COLOR_COMMENT = TextColor.fromHexString("#608B4E");

    private static final List<String> BLUE_WORDS = List.of(
        "if", "else", "is", "are", "do", "does", "not", "nothing", "isn't", "aren't",
        "return", "while", "loop", "event", "set", "for", "from", "to", "in", "into",
        "of", "with", "and", "or", "on", "off", "as", "default", "group", "sub",
        "join", "starts", "start", "ends", "end", "key", "step", "let", "texts",
        "text", "options", "option", "functions", "function", "global", "new",
        "error", "call", "continue", "costume", "protected", "by", "friend",
        "structure", "properties", "property", "class", "interface",
        "enum", "alias", "try", "using", "stop", "custom", "true", "false"
    );

    private static final List<String> GREEN_WORDS = List.of(
        "objects", "object", "strings", "string", "integers", "integer",
        "booleans", "boolean", "longs", "long", "shorts", "short",
        "doubles", "double", "singles", "single", "chars", "char",
        "bytes", "byte", "dates", "date"
    );

    /**
     * Pattern that matches the four token categories:
     * Group 1: Double-quoted strings
     * Group 2: Keywords (case-insensitive word boundaries)
     * Group 3: Type keywords (word boundaries)
     * Group 4: Numeric literals
     */
    private static final Pattern HIGHLIGHT_PATTERN;

    static {
        String keywordAlt = BLUE_WORDS.stream()
            .map(kw -> kw.replace("'", "\\'"))
            .map(kw -> "\\b"+kw+"\\b")
            .reduce((a, b) -> a+"|"+b)
            .orElse("");

        String typeAlt = GREEN_WORDS.stream()
            .map(t -> "\\b"+t+"\\b")
            .reduce((a, b) -> a+"|"+b)
            .orElse("");
        String fullPattern = "(\"[^\"]*\")|(#)|("+keywordAlt+")|("+typeAlt+")|(\\d+)";
        HIGHLIGHT_PATTERN = Pattern.compile(fullPattern, Pattern.CASE_INSENSITIVE);
    }

    /**
     * Parse Skript code and return a highlighted Adventure Component.
     * Each token category is colored according to the SkriptHub theme:
     * <ul>
     *   <li>Strings: #ce9178 (green)</li>
     *   <li>Keywords: #569cd6 (blue)</li>
     *   <li>Types: #4EC9B0 (teal)</li>
     *   <li>Numbers: #b5cea8 (light green)</li>
     * </ul>
     *
     * @param code the raw Skript code to highlight
     * @return a Component with syntax-highlighted text segments
     */
    public static Component parseSkriptHub(String code) {
        if (code == null || code.isEmpty()) {
            return Component.empty();
        }

        Component comp = Component.empty();
        Matcher matcher = HIGHLIGHT_PATTERN.matcher(code);
        int lastEnd = 0;

        while (matcher.find()) {
            if (matcher.start() > lastEnd) {
                comp = comp.append(Component.text(code.substring(lastEnd, matcher.start()), NamedTextColor.WHITE));
            }

            if (matcher.group(1) != null) {
                // String literal
                comp = comp.append(Component.text(matcher.group(1), COLOR_STRING));
            } else if (matcher.group(2) != null) {
                // Comment: everything from # to end of line
                comp = comp.append(Component.text(code.substring(matcher.start()), COLOR_COMMENT));
                return comp;
            } else if (matcher.group(3) != null) {
                // Keyword
                comp = comp.append(Component.text(matcher.group(3), COLOR_KEYWORD));
            } else if (matcher.group(4) != null) {
                // Type
                comp = comp.append(Component.text(matcher.group(4), COLOR_TYPE));
            } else if (matcher.group(5) != null) {
                // Number
                comp = comp.append(Component.text(matcher.group(5), COLOR_NUMBER));
            }

            lastEnd = matcher.end();
        }

        if (lastEnd < code.length()) {
            return comp.append(Component.text(code.substring(lastEnd), NamedTextColor.WHITE));
        }

        return comp;
    }

    /**
     * Highlight a single line of Skript code.
     *
     * @param line the line to highlight
     * @return a Component with syntax-highlighted text
     */
    public static Component highlightLine(String line) {
        return parseSkriptHub(line);
    }

    /**
     * Highlight a multi-line Skript code block.
     * Lines are separated by newlines in the resulting component.
     *
     * @param code the multi-line Skript code
     * @return a Component with syntax-highlighted text preserving line breaks
     */
    public static Component highlightBlock(String code) {
        if (code == null || code.isEmpty()) {
            return Component.empty();
        }

        String[] lines = code.split("\n", -1);
        Component comp = Component.empty();

        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                comp = comp.append(Component.newline());
            }
            comp = comp.append(parseSkriptHub(lines[i]));
        }
        return comp;
    }
}
