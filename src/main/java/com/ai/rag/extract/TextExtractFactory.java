package com.ai.rag.extract;

import com.ai.rag.extract.layer.FileExtract;

public class TextExtractFactory {
    public static FileExtract getFileExtract(String fileType) throws Exception{
        switch(fileType){
            case "pdf":
                return new PdfExtract();
            case "txt":
                return new TxtFileExtract();
            default:
                throw new Exception("File type is not supported");
        }
    }
}
