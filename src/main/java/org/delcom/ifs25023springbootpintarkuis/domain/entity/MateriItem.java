package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Materi beserta jumlah soal yang sudah dibuat dari materi tersebut (bank soal). */
public record MateriItem(Materi materi, int soalCount) {
}
