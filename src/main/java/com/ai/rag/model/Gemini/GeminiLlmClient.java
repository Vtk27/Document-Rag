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
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.ai.rag.constants.Constants;
import com.ai.rag.dto.ChunkSearchResult;
import com.ai.rag.model.layer.LlmProvider;

@Service
@ConditionalOnProperty(name = "rag.llm.provider", havingValue = "gemini")
public class GeminiLlmClient implements LlmProvider{

    private final HttpClient httpClient;
    private final String apiKey;
    private final String model;
    private final String endpointTemplate;

    public GeminiLlmClient(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.llm.model}") String model,
            @Value("${gemini.llm.endpoint-template}") String endpointTemplate) {
        this.httpClient = HttpClient.newHttpClient();
        this.apiKey = apiKey;
        this.model = model;
        this.endpointTemplate = endpointTemplate;
    }

    public String answerWithContext(String query, List<ChunkSearchResult> matches, String context) {
        try {
            String prompt = Constants.promptTemplate.formatted(query, context);

            JSONObject payload = new JSONObject()
                    .put("contents", new JSONArray()
                            .put(new JSONObject()
                                    .put("parts", new JSONArray()
                                            .put(new JSONObject().put("text", prompt)))));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpointTemplate.formatted(model)))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject responseJson = new JSONObject(response.body());
            JSONArray candidates = responseJson.optJSONArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "No answer returned by Gemini.";
            }

            JSONObject firstCandidate = candidates.getJSONObject(0);
            JSONObject content = firstCandidate.getJSONObject("content");
            JSONArray parts = content.getJSONArray("parts");
            return parts.getJSONObject(0).getString("text");
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate answer with Gemini", e);
        }
    }
}
