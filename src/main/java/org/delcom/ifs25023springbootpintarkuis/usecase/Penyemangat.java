package org.delcom.ifs25023springbootpintarkuis.usecase;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Semangat;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Suasana;

/**
 * Kata penyemangat untuk teman belajar. Murni logika (tanpa database): setiap rentang nilai punya judul,
 * beberapa variasi pesan, dan suasana hati. Variasi dipilih dari {@code seed} (mis. ID percobaan) agar
 * pesan untuk sebuah hasil tetap sama saat halaman dimuat ulang.
 */
public final class Penyemangat {

    private record Tingkat(int batasBawah, String judul, Suasana suasana, String[] pesan) {
    }

    private static final Tingkat[] TINGKAT = {
            new Tingkat(100, "Sempurna! Semua jawabanmu benar.", Suasana.SELEBRASI, new String[]{
                    "Kerja kerasmu terbayar. Kamu benar-benar menguasai materi ini!",
                    "Tidak ada yang meleset. Bagikan ilmumu ke teman, mereka pasti senang.",
                    "Luar biasa! Pertahankan kebiasaan belajarmu yang rapi ini."}),
            new Tingkat(80, "Hebat! Sedikit lagi sempurna.", Suasana.SELEBRASI, new String[]{
                    "Pemahamanmu sudah kuat. Cek pembahasan untuk menyempurnakan sisanya.",
                    "Hampir tanpa cela. Satu atau dua soal lagi dan kamu sempurna!",
                    "Kamu di jalur yang sangat baik. Terus berlatih, ya!"}),
            new Tingkat(60, "Bagus! Kamu di jalur yang benar.", Suasana.SENANG, new String[]{
                    "Dasar-dasarnya sudah kamu pegang. Baca pembahasan untuk menutup celahnya.",
                    "Lebih dari separuh sudah benar. Sedikit latihan lagi akan terasa bedanya.",
                    "Progresmu nyata. Ulangi kuisnya dan lihat nilaimu naik."}),
            new Tingkat(40, "Lumayan! Terus asah lagi.", Suasana.SEMANGAT, new String[]{
                    "Separuh jalan sudah dilewati. Baca ulang bagian yang masih keliru, lalu coba lagi.",
                    "Setiap soal yang salah menunjukkan bagian mana yang perlu diperkuat. Kamu pasti bisa.",
                    "Belajar itu proses. Buka pembahasan, pahami alasannya, lalu ulangi."}),
            new Tingkat(20, "Jangan menyerah, kamu sedang belajar.", Suasana.GIGIH, new String[]{
                    "Tidak apa-apa salah. Dari sinilah pemahaman tumbuh. Baca materinya pelan-pelan.",
                    "Hari ini belum maksimal, besok bisa lebih baik. Mulai dari pembahasan, ya.",
                    "Yang penting kamu sudah mencoba. Yuk, pelajari lagi dan ulangi kuisnya."}),
            new Tingkat(0, "Awal yang berani. Ayo mulai dari sini!", Suasana.GIGIH, new String[]{
                    "Semua orang mulai dari nol. Baca materinya, lalu coba lagi. Aku menemanimu.",
                    "Nilai ini bukan akhir, hanya titik awal. Buka pembahasan dan kita perbaiki bersama.",
                    "Kamu berani mencoba, itu langkah terpenting. Pelan-pelan, pasti sampai."})
    };

    private static final String[] SELAMA_KUIS = {
            "Santai saja, kamu pasti bisa!",
            "Bagus, lanjutkan. Baca soalnya dengan tenang.",
            "Setengah jalan lewat. Terus semangat!",
            "Tinggal sedikit lagi. Kamu hebat!",
            "Soal terakhir. Kerahkan yang kamu tahu!"};

    private Penyemangat() {
    }

    /** Kata penyemangat untuk skor 0-100. */
    public static Semangat untukSkor(int skor, int seed) {
        int s = Math.max(0, Math.min(100, skor));
        for (Tingkat t : TINGKAT) {
            if (s >= t.batasBawah()) {
                return new Semangat(t.judul(), t.pesan()[Math.floorMod(seed, t.pesan().length)], t.suasana());
            }
        }
        throw new IllegalStateException("Tingkat nilai tidak lengkap");
    }

    /** Dukungan singkat selama mengerjakan soal ke-{@code index} (mulai 0) dari {@code total}. */
    public static String selamaKuis(int index, int total) {
        if (total <= 1 || index <= 0) {
            return SELAMA_KUIS[0];
        }
        if (index >= total - 1) {
            return SELAMA_KUIS[4];
        }
        double progress = (double) index / (total - 1);
        return progress < 0.4 ? SELAMA_KUIS[1] : progress < 0.7 ? SELAMA_KUIS[2] : SELAMA_KUIS[3];
    }
}
