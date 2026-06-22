package com.ai.rag.repo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.ai.rag.preparedstatements.PrepareStatements;

import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class DocumentRepo {
    private final JdbcTemplate jdbcTemplate;

    public int saveDocument(String docName, String docPath) {
        String insertQuery = PrepareStatements.SAVE_DOCUMENT.getQuery();
        jdbcTemplate.update(insertQuery, docName, docPath);

        String findIdQuery = PrepareStatements.FIND_DOCUMENT_ID.getQuery();
        Integer documentId = jdbcTemplate.queryForObject(findIdQuery, Integer.class, docName, docPath);
        if (documentId == null) {
            throw new IllegalStateException("Document id was not found after insert");
        }
        return documentId;
    }
}
