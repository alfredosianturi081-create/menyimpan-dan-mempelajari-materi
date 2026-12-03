package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.storage.MateriStorage;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

/**
 * Kolom unggah satu berkas PDF. Berkas ditampung di memori sampai form disimpan, sehingga
 * membatalkan form tidak meninggalkan berkas yatim di folder materi.
 */
public class PdfUploadField extends Div {

    private final Upload upload;
    private volatile String pendingName;
    private volatile byte[] pendingData;

    public PdfUploadField() {
        addClassName("image-upload-field");
        upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            // Dijalankan di thread request upload (tanpa kunci sesi UI): hanya menampung data.
            pendingName = metadata.fileName();
            pendingData = data;
        }));
        upload.setMaxFiles(1);
        upload.setMaxFileSize((int) MateriStorage.MAX_BYTES);
        upload.setAcceptedFileTypes("application/pdf", ".pdf");
        upload.setUploadButton(new Button("Pilih berkas PDF", VaadinIcon.UPLOAD.create()));
        upload.setDropLabel(new Span("Seret berkas PDF ke sini (maksimal 20 MB)"));
        upload.addFileRemovedListener(event -> clearPending());
        upload.addFileRejectedListener(event -> Notices.error(event.getErrorMessage()));
        add(upload);
    }

    public boolean hasFile() {
        return pendingData != null;
    }

    public byte[] data() {
        return pendingData;
    }

    public String fileName() {
        return pendingName;
    }

    public void clear() {
        clearPending();
        upload.clearFileList();
    }

    private void clearPending() {
        pendingName = null;
        pendingData = null;
    }
}
