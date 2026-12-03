package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Tampilan aplikasi: terang atau gelap. */
public enum Tema {
    TERANG("Terang"),
    GELAP("Gelap");

    private final String label;

    Tema(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
