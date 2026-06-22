package com.ai.rag.dto;

public record ChunkSearchResult(
        int documentId,
        String fileName,
        int chunkIndex,
        String chunkText,
        double distance) {
}
