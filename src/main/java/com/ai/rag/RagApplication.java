package com.ai.rag;

import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.ai.rag.embeddingprovider.EmbeddingProvider;
import com.ai.rag.extract.TextExtractFactory;
import com.ai.rag.extract.layer.FileExtract;
import com.ai.rag.model.Gemini.GeminiEmbedding;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;


@SpringBootApplication
public class RagApplication {
	public static void main(String[] args) {
		//PdfExtract.printExtract("C:\\Users\\91939\\IdeaProjects\\DocumentRAG\\rag\\files\\Tharun_Vemula.pdf");
		SpringApplication.run(RagApplication.class, args);
		
	}	
}
