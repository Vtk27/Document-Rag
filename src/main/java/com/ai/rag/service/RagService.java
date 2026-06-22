package com.ai.rag.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ai.rag.dto.ChunkSearchResult;
import com.ai.rag.dto.SearchResponse;
import com.ai.rag.embeddingprovider.EmbeddingProvider;
import com.ai.rag.extract.TextExtractFactory;
import com.ai.rag.extract.layer.FileExtract;
import com.ai.rag.model.Gemini.GeminiLlmClient;
import com.ai.rag.model.layer.LlmProvider;
import com.ai.rag.repo.ChuncksRepo;
import com.ai.rag.repo.DocumentRepo;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;

@Service
public class RagService {
    private final ChuncksRepo chuncksRepo;
    private final DocumentRepo documentRepo;
    private final EmbeddingProvider llmEmbedding;
    private final LlmProvider llmProvider;
    private final String filesBasePath;

    public RagService(
            ChuncksRepo chuncksRepo,
            DocumentRepo documentRepo,
            EmbeddingProvider llmEmbedding,
            LlmProvider llmProvider,
            @Value("${rag.files.base-path}") String filesBasePath) {
        this.chuncksRepo = chuncksRepo;
        this.documentRepo = documentRepo;
        this.llmEmbedding = llmEmbedding;
        this.llmProvider = llmProvider;
        this.filesBasePath = filesBasePath;
    }

    public String saveChunk(String fileName) {
        try {
            Path filePath = Path.of(filesBasePath, fileName);
            if (!Files.exists(filePath)) {
                throw new IllegalArgumentException("File not found: " + filePath);
            }
            System.out.println("Starting chunk save for file: " + fileName);

            FileExtract fileExtract = TextExtractFactory.getFileExtract(getExtension(fileName));
            String text = fileExtract.extractText(filePath.toString());
            Document document = Document.from(text);
            DocumentSplitter documentSplitter = DocumentSplitters.recursive(500, 100);
            List<TextSegment> chunks = documentSplitter.split(document);
            int documentId = documentRepo.saveDocument(fileName, filePath.toString());
            System.out.println("Saved document metadata. file=" + fileName + ", documentId=" + documentId + ", totalChunks=" + chunks.size());

            for (int i = 0; i < chunks.size(); i++) {
                float[] embedding = llmEmbedding.embed(chunks.get(i));
                chuncksRepo.savechunk(documentId, i, chunks.get(i).text(), embedding);
                if ((i + 1) % 5 == 0 || i == chunks.size() - 1) {
                    System.out.println("Inserted chunks for file=" + fileName + ", progress=" + (i + 1) + "/" + chunks.size());
                }
            }

            System.out.println("Completed chunk save for file=" + fileName + ", documentId=" + documentId);
            return "Saved " + chunks.size() + " chunks for " + fileName;
        } catch (Exception e) {
            System.out.println("Failed chunk save for file: " + fileName);
            e.printStackTrace();
            throw new RuntimeException("Failed to save chunks for file: " + fileName, e);
        }
    }

    public SearchResponse search(String query, int topK) {
        float[] queryEmbedding = llmEmbedding.embedQuery(query);
        List<ChunkSearchResult> matches = chuncksRepo.searchNearestChunks(queryEmbedding, topK);
        String context = buildContext(matches);
        String answer = llmProvider.answerWithContext(query, matches, context);
        return new SearchResponse(answer, matches);
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException("File extension missing for: " + fileName);
        }
        return fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String buildContext(List<ChunkSearchResult> matches) {
        StringBuilder builder = new StringBuilder();
        for (ChunkSearchResult match : matches) {
            builder.append("File: ").append(match.fileName()).append('\n');
            builder.append("Chunk Index: ").append(match.chunkIndex()).append('\n');
            builder.append("Distance: ").append(match.distance()).append('\n');
            builder.append("Text: ").append(match.chunkText()).append("\n\n");
        }
        return builder.toString();
    }
}
