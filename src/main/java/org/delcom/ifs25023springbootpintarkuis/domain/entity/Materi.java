package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Materi belajar milik satu pengguna. {@code content} berisi teks (catatan atau hasil baca PDF). */
public record Materi(int id, int userId, String title, MateriJenis jenis, String content, String filePath,
                     String courseName, String extraNote, Integer pages, Long fileSize,
                     LocalDate savedDate, LocalDateTime lastOpened) {
}
