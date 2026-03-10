package in.codefarm.product.service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private final RestClient restClient;

    public EmbeddingService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:11434")
                .build();
    }

    public List<Float> generateEmbedding(String text) {

        Map<String, Object> request = Map.of(
                "model", "mxbai-embed-large",
                "input", text
        );

        Map<String, Object> response = restClient.post()
                .uri("/api/embed")
                .body(request)
                .retrieve()
                .body(Map.class);

        List<List<Double>> outer =
                (List<List<Double>>) response.get("embeddings");

        List<Double> vector = outer.get(0);

        return vector.stream()
                .map(Double::floatValue)
                .toList();
    }
}
