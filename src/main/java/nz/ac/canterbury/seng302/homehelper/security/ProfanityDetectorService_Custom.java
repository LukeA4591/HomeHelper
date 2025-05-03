package nz.ac.canterbury.seng302.homehelper.security;

import java.util.List;
import java.util.Map;

public class ProfanityDetectorService_Custom {
    private static final List<String> SAMPLE_WORDS = List.of("fuck", "fck", "fuk");

    private static final Map<Character, Character> SYMBOL_SUBSTITUTIONS = Map.of(
            '@', 'a',
            '$', 's',
            '!', 'i',
            '1', 'i',
            '3', 'e',
            '0', 'o',
            '7', 't'
    );

    public boolean containsProfanity(String message) {
        String cleaned = normalizeMessage(message);
        for (String profane : SAMPLE_WORDS) {
            if (cleaned.contains(profane)) {
                return true;
            }
        }
        return false;
    }

    private String normalizeMessage(String input) {
        StringBuilder cleaned = new StringBuilder();
        input = input.toLowerCase();

        for (char c : input.toCharArray()) {
            if (Character.isLetter(c)) {
                cleaned.append(c);
            } else if (SYMBOL_SUBSTITUTIONS.containsKey(c)) {
                cleaned.append(SYMBOL_SUBSTITUTIONS.get(c));
            }
        }
        return cleaned.toString();
    }
}
