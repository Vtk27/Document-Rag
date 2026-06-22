package com.ai.rag.extract;

import java.nio.file.Files;
import java.nio.file.Paths;

import com.ai.rag.extract.layer.FileExtract;

public class TxtFileExtract implements FileExtract {

    @Override
    public String extractText(String filePath) {
        try {
            String content = Files.readString(Paths.get(filePath));
            return content;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
    
}
