package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Preferensi pengguna: email, target mingguan, tampilan, dan teman belajar (pilihan maskot + animasi). */
public record Pengaturan(String email, int targetMingguan, Tema tema, Maskot maskot, boolean animasi) {

    public static final int DEFAULT_TARGET = 5;

    public static Pengaturan defaults() {
        return new Pengaturan("", DEFAULT_TARGET, Tema.TERANG, Maskot.KUCING, true);
    }
}
