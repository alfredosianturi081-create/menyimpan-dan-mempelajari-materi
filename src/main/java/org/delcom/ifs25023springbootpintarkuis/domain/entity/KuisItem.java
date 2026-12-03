package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Baris daftar kuis: kuis + judul materi sumber + jumlah soal. */
public record KuisItem(Kuis kuis, String materiTitle, int soalCount) {
}
