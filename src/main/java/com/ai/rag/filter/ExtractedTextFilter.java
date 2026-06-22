package com.ai.rag.filter;

public class ExtractedTextFilter {

    public String normalizeBrokenBullets(String extractedText) {
        if (extractedText == null || extractedText.isEmpty()) {
            return extractedText == null ? "" : extractedText;
        }

        String[] lines = extractedText.split("\\R", -1);
        String lineSeparator = extractedText.contains("\r\n") ? "\r\n" : "\n";
        StringBuilder normalized = new StringBuilder();

        for (int index = 0; index < lines.length; index++) {
            normalized.append(normalizeLine(lines[index]));
            if (index < lines.length - 1) {
                normalized.append(lineSeparator);
            }
        }

        return normalized.toString();
    }

    private String normalizeLine(String line) {
        int firstNonWhitespace = firstNonWhitespaceIndex(line);
        if (firstNonWhitespace >= 0 && isLikelyBrokenBullet(line, firstNonWhitespace)) {
            return line.substring(0, firstNonWhitespace) + "-" + line.substring(firstNonWhitespace + 1);
        }
        return line;
    }

    private boolean isLikelyBrokenBullet(String line, int symbolIndex) {
        char symbol = line.charAt(symbolIndex);
        if (Character.isLetterOrDigit(symbol)) {
            return false;
        }

        if (symbolIndex == line.length() - 1) {
            return true;
        }

        char nextCharacter = line.charAt(symbolIndex + 1);
        return Character.isWhitespace(nextCharacter) || Character.isLetterOrDigit(nextCharacter);
    }

    private int firstNonWhitespaceIndex(String line) {
        for (int index = 0; index < line.length(); index++) {
            if (!Character.isWhitespace(line.charAt(index))) {
                return index;
            }
        }
        return -1;
    }
}
