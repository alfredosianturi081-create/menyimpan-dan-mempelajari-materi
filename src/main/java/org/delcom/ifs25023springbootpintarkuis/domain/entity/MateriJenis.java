package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Jenis materi: berkas PDF atau catatan yang diketik langsung. */
public enum MateriJenis {
    PDF("PDF"),
    CATATAN("Catatan");

    private final String label;

    MateriJenis(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
