package org.delcom.ifs25023springbootpintarkuis.domain.entity;

/** Permintaan pembuatan draf soal oleh AI. */
public record AiRequest(int materiId, int jumlah, String kesulitan, String fokus) {
}
