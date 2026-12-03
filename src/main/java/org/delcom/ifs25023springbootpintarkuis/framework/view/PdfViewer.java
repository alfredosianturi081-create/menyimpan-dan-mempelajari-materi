package org.delcom.ifs25023springbootpintarkuis.framework.view;

import org.delcom.ifs25023springbootpintarkuis.adapter.storage.MateriStorage;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.server.streams.DownloadResponse;
import com.vaadin.flow.server.streams.InputStreamDownloadHandler;

import java.io.ByteArrayInputStream;

/** Penampil PDF di dalam halaman (penampil bawaan browser): bisa digulir dan dizoom, ditambah tautan tab baru. */
final class PdfViewer {

    private PdfViewer() {
    }

    static Div of(MateriStorage storage, Materi materi) {
        String fileName = materi.title().replaceAll("[^A-Za-z0-9_.-]", "_") + ".pdf";
        InputStreamDownloadHandler handler = new InputStreamDownloadHandler(event -> {
            byte[] data = storage.read(materi.filePath());
            byte[] bytes = data == null ? new byte[0] : data;
            return new DownloadResponse(new ByteArrayInputStream(bytes), fileName, "application/pdf", bytes.length);
        }).inline();
        IFrame viewer = new IFrame(handler);
        viewer.addClassName("pdf-viewer");
        viewer.getElement().setAttribute("title", "Berkas PDF: " + materi.title());
        Anchor open = new Anchor(handler, "Buka di tab baru →");
        open.setTarget("_blank");
        open.getStyle().set("display", "inline-block").set("margin-top", "0.8rem").set("font-weight", "600");
        Div box = new Div(viewer, open);
        box.setWidthFull();
        return box;
    }
}
