package nz.ac.canterbury.seng302.homehelper.service.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class ChatAiService {
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;

    public ChatAiService(
            @Value("gemini-key") String apiKey
    ) {
        this.apiKey = apiKey;
    }

    public String chat(String message) {
        try {
            ObjectNode bodyNode = objectMapper.createObjectNode()
                    .set("contents", objectMapper.createArrayNode()
                            .add(objectMapper.createObjectNode()
                                    .set("parts", objectMapper.createArrayNode()
                                            .add(objectMapper.createObjectNode()
                                                    .put("text", message)
                                            )
                                    )
                            )
                    );
            String body = objectMapper.writeValueAsString(bodyNode);

            try (HttpClient client = HttpClient.newHttpClient()) {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API_URL))
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .header("x-goog-api-key", apiKey)
                        .header("Content-Type", "application/json")
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    ObjectNode responseJson = (ObjectNode) objectMapper.readTree(response.body());
                    return responseJson
                            .path("candidates")
                            .path(0)
                            .path("content")
                            .path("parts")
                            .path(0)
                            .path("text")
                            .asText();
                } else {
                    throw new RuntimeException("API call failed with status: " + response.statusCode());
                }
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
