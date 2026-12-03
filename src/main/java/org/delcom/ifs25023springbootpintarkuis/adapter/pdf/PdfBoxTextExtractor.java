package org.delcom.ifs25023springbootpintarkuis.adapter.pdf;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.delcom.ifs25023springbootpintarkuis.domain.pdf.ITextExtractor;

import java.io.IOException;

/** Membaca teks dan jumlah halaman PDF memakai Apache PDFBox. */
public class PdfBoxTextExtractor implements ITextExtractor {

    @Override
    public PdfContent extract(byte[] data) throws IOException {
        try (PDDocument document = Loader.loadPDF(data)) {
            String text = new PDFTextStripper().getText(document)
                    .replaceAll("[ \\t]+\\n", "\n")
                    .replaceAll("\\n{3,}", "\n\n")
                    .trim();
            return new PdfContent(document.getNumberOfPages(), text);
        }
    }
}
