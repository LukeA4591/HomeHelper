package nz.ac.canterbury.seng302.homehelper.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

public class ProfanityDetectorService_Hybrid {
    private final Logger logger = LogManager.getLogger(ProfanityDetectorService_Hybrid.class);
    private static final String API_URL = "https://vector.profanity.dev";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final List<String> SAMPLE_WORDS = List.of("bolo");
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
        return checkProfanityCustom(message) || checkProfanityAPI(message);
    }

    private boolean checkProfanityCustom(String message) {
        String cleaned = normalizeMessage(message);
        for (String profane : SAMPLE_WORDS) {
            if (cleaned.contains(profane)) {
                return true;
            }
        }
        return false;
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
            throw new RuntimeException(e);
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
