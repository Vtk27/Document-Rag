package com.ai.rag.embeddingprovider;

import java.util.List;

import dev.langchain4j.data.segment.TextSegment;

public interface EmbeddingProvider {
    float[] embed(TextSegment text);
    List<float[]> embedAll(List<TextSegment> texts);
    float[] embedQuery(String query);
}
