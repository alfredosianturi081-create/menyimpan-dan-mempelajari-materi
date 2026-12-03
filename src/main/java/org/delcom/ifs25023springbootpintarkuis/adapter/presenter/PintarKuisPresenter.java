package org.delcom.ifs25023springbootpintarkuis.adapter.presenter;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisSumber;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisStatus;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Role;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Presenter: mengubah data domain menjadi teks siap tampil (nomor materi, tanggal, label).
 * Format bukan tanggung jawab entity maupun use case.
 */
public class PintarKuisPresenter {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, HH.mm", ID);
    private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("d MMM", ID);
    private static final String LETTERS = "ABCDEF";

    /** Nomor materi dengan tiga digit: {@code #003}. */
    public String materiNumber(int id) {
        return String.format("#%03d", id);
    }

    public String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE);
    }

    public String formatDateTime(LocalDateTime time) {
        return time == null ? "-" : time.format(DATE_TIME);
    }

    public String formatDayMonth(LocalDateTime time) {
        return time == null ? "" : time.format(DAY_MONTH);
    }

    /** "Hari ini" bila tanggalnya hari ini, selain itu tanggal lengkap. */
    public String relativeDate(LocalDateTime time) {
        if (time == null) {
            return "-";
        }
        return time.toLocalDate().equals(LocalDate.now()) ? "Hari ini" : time.format(DATE);
    }

    public String fileSize(Long bytes) {
        if (bytes == null) {
            return "-";
        }
        if (bytes < 1024 * 1024) {
            return Math.max(1, Math.round(bytes / 1024.0)) + " KB";
        }
        return String.format(ID, "%.1f MB", bytes / 1048576.0);
    }

    public String optionLetter(int index) {
        return index >= 0 && index < LETTERS.length() ? String.valueOf(LETTERS.charAt(index)) : "?";
    }

    public String roleLabel(Role role) {
        return role == Role.ADMIN ? "Admin" : "Mahasiswa";
    }

    public String statusLabel(KuisStatus status, KuisSumber sumber) {
        if (status == KuisStatus.SIAP) {
            return "Siap dikerjakan";
        }
        return sumber == KuisSumber.AI ? "Perlu ditinjau" : "Draf manual";
    }

    public String sourceLabel(KuisStatus status, KuisSumber sumber) {
        if (status == KuisStatus.SIAP) {
            return "Pilihan ganda";
        }
        return sumber == KuisSumber.AI ? "Hasil AI tervalidasi" : "Tanpa bantuan AI";
    }

    public String pageCount(Integer pages) {
        return pages == null ? "" : ", " + pages + " halaman";
    }

    public String scoreMessage(int score) {
        if (score >= 80) {
            return "Pemahamanmu sudah kuat. Tetap buka pembahasan untuk memastikan alasan setiap jawaban benar.";
        }
        if (score >= 50) {
            return "Sedikit lagi, kamu hampir sampai. Baca kembali bagian materi yang masih keliru.";
        }
        return "Yang terpenting: pahami alasannya. Buka kunci dan pembahasan setiap soal, lalu baca kembali materinya.";
    }

    public String weeklyNote(int done, int target) {
        int left = target - done;
        if (left <= 0) {
            return "Target tercapai. Hebat!";
        }
        return left == 1 ? "Satu kuis lagi. Kamu bisa!" : left + " kuis lagi menuju target";
    }

    public String trendNote(int percobaan, int improvement) {
        if (percobaan == 0) {
            return "Belum ada kuis dikerjakan";
        }
        if (improvement > 0) {
            return "Naik " + improvement + " poin dari sebelumnya";
        }
        return improvement < 0 ? "Turun " + (-improvement) + " poin dari sebelumnya" : "Stabil dari sebelumnya";
    }
}
