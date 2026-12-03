package org.delcom.ifs25023springbootpintarkuis.domain.captcha;

import java.time.LocalDateTime;

/**
 * Satu soal CAPTCHA yang sedang dipegang sebuah halaman pendaftaran. Hanya sekali pakai:
 * setiap pemeriksaan (benar atau salah) menghabiskannya, sehingga jawaban tidak bisa ditebak berulang
 * pada gambar yang sama.
 */
public final class CaptchaChallenge {

    private final String answer;
    private final byte[] png;
    private final LocalDateTime expiresAt;
    private boolean used;

    public CaptchaChallenge(String answer, byte[] png, LocalDateTime expiresAt) {
        this.answer = answer;
        this.png = png;
        this.expiresAt = expiresAt;
    }

    public byte[] png() {
        return png;
    }

    public LocalDateTime expiresAt() {
        return expiresAt;
    }

    public synchronized boolean isUsed() {
        return used;
    }

    /** Memeriksa jawaban (huruf besar/kecil dianggap sama) lalu menghabiskan soal ini. */
    public synchronized Result check(String input, LocalDateTime now) {
        if (used) {
            return Result.USED;
        }
        used = true;
        if (now.isAfter(expiresAt)) {
            return Result.EXPIRED;
        }
        String typed = input == null ? "" : input.trim();
        return answer.equalsIgnoreCase(typed) ? Result.OK : Result.WRONG;
    }

    public enum Result { OK, WRONG, EXPIRED, USED }
}
