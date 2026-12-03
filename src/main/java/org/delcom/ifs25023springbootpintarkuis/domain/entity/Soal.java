package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.util.List;

/** Soal pilihan ganda. {@code kunci} adalah indeks (mulai 0) pilihan yang benar. */
public record Soal(String pertanyaan, List<String> opsi, int kunci, String topik, String pembahasan, String rujukan) {
}
