package nz.ac.canterbury.seng302.homehelper.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ProfanityService {
    private final Logger logger = LogManager.getLogger(ProfanityService.class);

    private static final String API_URL = "https://vector.profanity.dev";
    private static final Map<Character, Character> SYMBOL_SUBSTITUTIONS = Map.of(
            '@', 'a',
            '$', 's',
            '!', 'i',
            '1', 'i',
            '3', 'e',
            '0', 'o',
            '7', 't'
    );

    private final ObjectMapper objectMapper = new ObjectMapper();
    private Pattern profanityPattern;

    @PostConstruct
    public void init() {
        // read the bad words from a text file
        List<String> badWords;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/badwords.txt")), StandardCharsets.UTF_8))) {

            badWords = reader.lines()
                    .map(String::toLowerCase)
                    .filter(line -> !line.isBlank())
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load bad words", e);
        }

        // compile the words into a regex
        String regex = badWords.stream()
                .map(Pattern::quote) // escape special characters
                .collect(Collectors.joining("|"));
        profanityPattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
    }

    public boolean containsProfanity(String message) {
        return checkProfanityCustom(message) || checkProfanityAPI(message);
    }

    private boolean checkProfanityCustom(String message) {
        String cleaned = normalizeMessage(message);
        return profanityPattern.matcher(cleaned).matches();
    }

    private boolean checkProfanityAPI(String message) {
        try {
            ObjectNode jsonObject = objectMapper.createObjectNode();
            jsonObject.put("message", message);
            String body = objectMapper.writer().writeValueAsString(jsonObject);

            try (HttpClient client = HttpClient.newHttpClient()) {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API_URL))
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .header("Content-Type", "application/json")
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    return jsonNode.get("isProfanity").asBoolean();
                }
                logger.warn("Unable to detect profanity. Received response code {}: {}",
                        response.statusCode(), response.body());
                return false;
            }
        } catch (IOException | InterruptedException e) {
            logger.error("Failed to detect profanity", e);
            return false;
        }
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

