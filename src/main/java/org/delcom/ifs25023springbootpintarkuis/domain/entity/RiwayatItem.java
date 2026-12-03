package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Baris riwayat: percobaan + judul kuis + nomor materi sumber. */
public record RiwayatItem(Percobaan percobaan, String kuisTitle, int materiId) {
}
