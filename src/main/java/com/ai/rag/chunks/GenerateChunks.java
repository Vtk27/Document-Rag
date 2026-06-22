package com.ai.rag.chunks;

import java.util.List;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;

public class GenerateChunks {
    public static List<TextSegment> generateChunks(String text){
        Document document = Document.from(text);
			DocumentSplitter documentSplitter = DocumentSplitters.recursive(500,100);
			List<TextSegment> chunks = documentSplitter.split(document);
			chunks.forEach(chunk -> {
				System.out.println("Chunk: " + chunk.text());
				System.out.println("Metadata: " + chunk.metadata());
			});
        return chunks;
    }
}
