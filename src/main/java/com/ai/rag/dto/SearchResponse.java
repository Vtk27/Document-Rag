package com.ai.rag.dto;

import java.util.List;

public record SearchResponse(String answer, List<ChunkSearchResult> matches) {
}
