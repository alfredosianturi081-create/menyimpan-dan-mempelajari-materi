package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Tujuan menggunakan aplikasi; pengguna boleh memilih lebih dari satu saat mendaftar. */
public enum Kebutuhan {
    BELAJAR("Belajar"),
    MENYIMPAN("Menyimpan"),
    MENGAJAR("Mengajar");

    private final String label;

    Kebutuhan(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
