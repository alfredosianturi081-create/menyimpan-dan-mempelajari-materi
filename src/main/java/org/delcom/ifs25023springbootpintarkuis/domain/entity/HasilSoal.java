package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Satu soal beserta jawaban pengguna (null bila tidak dijawab). */
public record HasilSoal(Soal soal, Integer pilihan) {

    public boolean benar() {
        return pilihan != null && pilihan == soal.kunci();
    }
}
