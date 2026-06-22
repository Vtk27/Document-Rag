package com.ai.rag.model.Gemini;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.ai.rag.embeddingprovider.EmbeddingProvider;

import dev.langchain4j.data.segment.TextSegment;

@Service
@ConditionalOnProperty(name="rag.embedding.provider", havingValue="gemini")
public class GeminiEmbedding implements EmbeddingProvider {

    private final HttpClient httpClient;
    private final String apiKey;
    private final String endpoint;

    public GeminiEmbedding(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.endpoint}") String endpoint) {
        this.httpClient = HttpClient.newHttpClient();
        this.apiKey = apiKey;
        this.endpoint = endpoint;
    }

    @Override
    public float[] embed(TextSegment text) {
        return embedText(text.text(), "RETRIEVAL_DOCUMENT");
    }

    public float[] embedQuery(String query) {
        return embedText(query, "RETRIEVAL_QUERY");
    }

    @Override
    public List<float[]> embedAll(List<TextSegment> texts) {
        throw new UnsupportedOperationException("Unimplemented method 'embedAll'");
    }

    private float[] embedText(String text, String type) {
        try {
            String response = makeRequest(text, type, 300);
            // System.out.println("Embedding response: " + response);
            JSONObject jsonResponse = new JSONObject(response).getJSONObject("embedding");
            JSONArray embeddingArray = jsonResponse.getJSONArray("values");
            float[] embedding = new float[embeddingArray.length()];
            for (int i = 0; i < embeddingArray.length(); i++) {
                embedding[i] = embeddingArray.getNumber(i).floatValue();
            }
            return normalize(embedding);
        } catch (Exception e) {
            throw new RuntimeException("Error occurred while embedding text", e);
        }
    }

    public String makeRequest(String text, String type, int dimensionality) throws Exception {
        JSONObject payload = new JSONObject()
                .put("taskType", type)
                .put("output_dimensionality", dimensionality)
                .put("content", new JSONObject()
                        .put("parts", new JSONArray()
                                .put(new JSONObject().put("text", text))));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    private float[] normalize(float[] embedding) {
        double sum = 0.0;
        for (float value : embedding) {
            sum += value * value;
        }

        double magnitude = Math.sqrt(sum);
        if (magnitude == 0.0) {
            return embedding;
        }

        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = (float) (embedding[i] / magnitude);
        }
        return embedding;
    }
}
