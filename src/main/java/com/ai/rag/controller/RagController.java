package com.ai.rag.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai.rag.dto.SaveDocumentRequest;
import com.ai.rag.dto.SearchRequest;
import com.ai.rag.dto.SearchResponse;
import com.ai.rag.service.RagService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/rag")
@AllArgsConstructor
public class RagController {

    private final RagService ragService;

    @PostMapping("/documents")
    public ResponseEntity<String> saveChunks(@RequestBody SaveDocumentRequest request) {
        return ResponseEntity.ok(ragService.saveChunk(request.fileName()));
    }

    @PostMapping("/search")
    public ResponseEntity<SearchResponse> search(@RequestBody SearchRequest request) {
        int topK = request.topK() == null ? 3 : request.topK();
        return ResponseEntity.ok(ragService.search(request.query(), topK));
    }
}
