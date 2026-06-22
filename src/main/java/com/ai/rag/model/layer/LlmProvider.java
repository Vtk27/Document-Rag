package com.ai.rag.model.layer;

import java.util.List;

import com.ai.rag.dto.ChunkSearchResult;

public interface LlmProvider {
    public String answerWithContext(String query, List<ChunkSearchResult> matches, String context);
}
