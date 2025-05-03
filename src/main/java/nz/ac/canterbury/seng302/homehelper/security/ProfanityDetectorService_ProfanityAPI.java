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

public class ProfanityDetectorService_ProfanityAPI {
    private final Logger logger = LogManager.getLogger(ProfanityDetectorService_ProfanityAPI.class);
    private static final String API_URL = "https://vector.profanity.dev";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean containsProfanity(String message) {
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
}
