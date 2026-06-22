package com.ai.rag.preparedstatements;

public enum PrepareStatements {
    SAVE_DOCUMENT("Insert into documents (file_name, src_path) values (?, ?)"),
    FIND_DOCUMENT_ID("SELECT id FROM documents WHERE file_name = ? AND src_path = ? ORDER BY id DESC LIMIT 1"),
    SAVE_CHUNKS("Insert into document_chunks (document_id, chunk_index, chunk_text, embedding) values (?, ?, ?, ?)"),
    SEARCH_NEAREST_CHUNKS("SELECT d.id AS document_id,d.file_name, c.chunk_index,c.chunk_text,c.embedding <-> ? AS distance FROM document_chunks c JOIN documents d ON d.id = c.document_id ORDER BY c.embedding <-> ? LIMIT ?");

    private String statement;
    PrepareStatements(String statement){
        this.statement = statement;
    }

    public String getQuery(){
        return statement;
    }
}
