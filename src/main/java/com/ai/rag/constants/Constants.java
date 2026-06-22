package com.ai.rag.constants;

public class Constants {
    public static final String promptTemplate = """
                    Answer the user query using only the provided context.
                    If the context is insufficient, say that clearly.

                    Query:
                    %s

                    Context:
                    %s
                    """;
    
}
