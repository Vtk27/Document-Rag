package com.ai.rag.repo;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.ai.rag.dto.ChunkSearchResult;
import com.ai.rag.preparedstatements.PrepareStatements;
import com.pgvector.PGvector;

import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class  ChuncksRepo {
    private final JdbcTemplate jdbcTemplate;

    public void savechunk(int documentId, int chunkIndex, String chunkText, float[] embedding) {
        String query = PrepareStatements.SAVE_CHUNKS.getQuery();
        jdbcTemplate.update(query, documentId, chunkIndex, chunkText, new PGvector(embedding));
    }

    public List<ChunkSearchResult> searchNearestChunks(float[] queryEmbedding, int topK) {
        String query = PrepareStatements.SEARCH_NEAREST_CHUNKS.getQuery();
        PGvector vector = new PGvector(queryEmbedding);

        return jdbcTemplate.query(
                query,
                (resultSet, rowNum) -> new ChunkSearchResult(
                        resultSet.getInt("document_id"),
                        resultSet.getString("file_name"),
                        resultSet.getInt("chunk_index"),
                        resultSet.getString("chunk_text"),
                        resultSet.getDouble("distance")),
                vector,
                vector,
                topK);
    }
}
