package nz.ac.canterbury.seng302.homehelper.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class MapboxService {

    @Value("${mapbox.access.token}")
    private String apiKey;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://api.mapbox.com")
            .build();

    /**
     * Fetches locations that match the query from the MapBox API
     *
     * @param query string to query the MapBox API with
     * @return Mono<String> Json data to pass back to the client for autocomplete
     */
    public Mono<String> autocomplete(String query, double longitude, double latitude) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/geocode/v6/forward")
                        .queryParam("q", query)
                        .queryParam("access_token", apiKey)
                        .queryParam("limit", 5)
                        .queryParam("types", "address")
                        .queryParam("proximity", longitude + "," + latitude)
                        .build())
                .retrieve()
                .bodyToMono(String.class);
    }
}
