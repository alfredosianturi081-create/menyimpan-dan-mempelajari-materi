package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.time.LocalDateTime;
import java.util.List;

/** Satu kali pengerjaan kuis. {@code jawaban} berisi indeks pilihan; null berarti tidak dijawab. */
public record Percobaan(int id, int kuisId, int userId, int benar, int total, List<Integer> jawaban,
                        LocalDateTime createdAt) {

    /** Skor 0-100 (pembulatan terdekat). */
    public int skor() {
        return total == 0 ? 0 : (int) Math.round(100.0 * benar / total);
    }
}
