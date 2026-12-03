package org.delcom.ifs25023springbootpintarkuis.domain.pdf;

import java.io.IOException;

/** Port pembaca teks PDF. */
public interface ITextExtractor {

    PdfContent extract(byte[] data) throws IOException;

    record PdfContent(int pages, String text) {
    }
}
