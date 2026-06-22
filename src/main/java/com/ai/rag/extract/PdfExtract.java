package com.ai.rag.extract;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import com.ai.rag.filter.ExtractedTextFilter;
import com.ai.rag.extract.layer.FileExtract;

public class PdfExtract implements FileExtract {
    private final ExtractedTextFilter extractedTextFilter = new ExtractedTextFilter();

    @Override
    public String extractText(String filePath) {
        try (PDDocument document = Loader.loadPDF(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            String rawText = stripper.getText(document);
            return extractedTextFilter.normalizeBrokenBullets(rawText);
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }
    
}
