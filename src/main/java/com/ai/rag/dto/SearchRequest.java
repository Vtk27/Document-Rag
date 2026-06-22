package com.ai.rag.dto;

public record SearchRequest(String query, Integer topK) {
}
