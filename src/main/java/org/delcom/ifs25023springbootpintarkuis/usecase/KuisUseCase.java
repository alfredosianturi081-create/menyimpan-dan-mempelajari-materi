package org.delcom.ifs25023springbootpintarkuis.usecase;

import org.delcom.ifs25023springbootpintarkuis.domain.ai.AiUnavailableException;
import org.delcom.ifs25023springbootpintarkuis.domain.ai.IQuizGenerator;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.AiRequest;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kuis;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisSumber;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisStatus;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IKuisRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IMateriRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Use case kuis: buat manual atau dengan AI, tinjau, setujui, sunting, hapus. */
public class KuisUseCase {

    public static final int MAX_SOAL = 100;
    public static final int MAX_AI_SOAL = 20;
    public static final int MIN_MATERI_TEXT = 80;
    public static final List<String> DIFFICULTIES = List.of("Mudah", "Sedang", "Sulit");

    private final IKuisRepository kuisRepository;
    private final IMateriRepository materiRepository;
    private final IQuizGenerator quizGenerator;

    public KuisUseCase(IKuisRepository kuisRepository, IMateriRepository materiRepository,
                       IQuizGenerator quizGenerator) {
        this.kuisRepository = kuisRepository;
        this.materiRepository = materiRepository;
        this.quizGenerator = quizGenerator;
    }

    /** true bila materi punya cukup teks untuk dijadikan soal oleh AI. */
    public static boolean hasEnoughText(Materi materi) {
        return materi.content() != null && materi.content().trim().length() >= MIN_MATERI_TEXT;
    }

    public List<KuisItem> list(int userId) {
        return kuisRepository.findItemsByUser(userId);
    }

    /** Menyimpan kuis buatan sendiri sebagai DRAF yang siap ditinjau. */
    public Kuis createManual(int userId, int materiId, String title, List<Soal> soal)
            throws ValidationException, EntityNotFoundException {
        String cleanTitle = cleanTitle(title);
        List<Soal> valid = validate(soal);
        ownedMateri(userId, materiId);
        return kuisRepository.saveWithSoal(
                new Kuis(0, userId, materiId, cleanTitle, KuisSumber.MANUAL, KuisStatus.DRAF, LocalDateTime.now()), valid);
    }

    /** Meminta AI menyusun soal dari materi yang sudah disetujui pengguna; kuis langsung siap dikerjakan. */
    public Kuis generateAi(int userId, AiRequest request)
            throws ValidationException, EntityNotFoundException, AiUnavailableException {
        if (request.jumlah() < 1 || request.jumlah() > MAX_AI_SOAL) {
            throw new ValidationException("Jumlah soal AI antara 1 dan " + MAX_AI_SOAL);
        }
        String difficulty = DIFFICULTIES.contains(request.kesulitan()) ? request.kesulitan() : "Sedang";
        String focus = request.fokus() == null ? "" : request.fokus().trim();
        MateriItem item = ownedMateri(userId, request.materiId());
        String text = item.materi().content() == null ? "" : item.materi().content().trim();
        if (text.length() < MIN_MATERI_TEXT) {
            throw new AiUnavailableException("Materi ini belum memiliki teks yang cukup untuk dijadikan soal");
        }
        List<Soal> generated = quizGenerator.generate(item.materi().title(), text, request.jumlah(), difficulty, focus);
        List<Soal> valid = new ArrayList<>(sanitize(generated));
        if (valid.isEmpty()) {
            throw new AiUnavailableException("Hasil AI tidak memenuhi format soal");
        }
        if (valid.size() > request.jumlah()) {
            valid = new ArrayList<>(valid.subList(0, request.jumlah()));
        }
        // Pengguna sudah menyetujui materi dan pengaturannya di layar tinjau, jadi kuis langsung siap dikerjakan.
        // Soal dan kuncinya sengaja tidak ditampilkan lebih dulu agar pengguna benar-benar belajar.
        return kuisRepository.saveWithSoal(new Kuis(0, userId, item.materi().id(),
                "Latihan " + item.materi().title(), KuisSumber.AI, KuisStatus.SIAP, LocalDateTime.now()), valid);
    }

    /** Kuis lengkap dengan kunci, untuk layar tinjau dan editor. */
    public KuisDetail review(int userId, int kuisId) throws EntityNotFoundException {
        KuisItem item = kuisRepository.findItem(kuisId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Kuis", kuisId));
        return new KuisDetail(item.kuis(), item.materiTitle(), kuisRepository.findSoal(kuisId));
    }

    /** Kuis untuk dikerjakan: hanya yang sudah disetujui. */
    public KuisDetail forAttempt(int userId, int kuisId) throws EntityNotFoundException, ValidationException {
        KuisDetail detail = review(userId, kuisId);
        if (detail.kuis().status() != KuisStatus.SIAP) {
            throw new ValidationException("Kuis ini masih draf. Tinjau dan setujui soalnya terlebih dahulu");
        }
        return detail;
    }

    /** Mengubah judul dan soal. Kuis kembali menjadi DRAF agar ditinjau ulang. */
    public void update(int userId, int kuisId, String title, List<Soal> soal)
            throws ValidationException, EntityNotFoundException {
        String cleanTitle = cleanTitle(title);
        List<Soal> valid = validate(soal);
        review(userId, kuisId);
        kuisRepository.replaceSoal(kuisId, cleanTitle, valid);
    }

    public void approve(int userId, int kuisId) throws EntityNotFoundException {
        review(userId, kuisId);
        kuisRepository.updateStatus(kuisId, KuisStatus.SIAP);
    }

    public void delete(int userId, int kuisId) throws EntityNotFoundException {
        review(userId, kuisId);
        kuisRepository.deleteById(kuisId);
    }

    // ------------------------------------------------------------------ validasi

    /** Validasi ketat untuk soal buatan pengguna: pesan galat menyebut nomor soal yang bermasalah. */
    public static List<Soal> validate(List<Soal> soal) throws ValidationException {
        if (soal == null || soal.isEmpty()) {
            throw new ValidationException("Tambahkan minimal satu soal");
        }
        if (soal.size() > MAX_SOAL) {
            throw new ValidationException("Maksimal " + MAX_SOAL + " soal per kuis");
        }
        List<Soal> out = new ArrayList<>();
        for (int i = 0; i < soal.size(); i++) {
            Soal s = clean(soal.get(i));
            String label = "Soal " + (i + 1) + ": ";
            if (s.pertanyaan().isEmpty()) {
                throw new ValidationException(label + "pertanyaan wajib diisi");
            }
            if (s.opsi().size() < 2 || s.opsi().size() > 6 || s.opsi().stream().anyMatch(String::isEmpty)) {
                throw new ValidationException(label + "isi semua pilihan jawaban (2 sampai 6 pilihan)");
            }
            if (s.kunci() < 0 || s.kunci() >= s.opsi().size()) {
                throw new ValidationException(label + "pilih satu kunci jawaban");
            }
            out.add(s);
        }
        return out;
    }

    /** Validasi longgar untuk hasil AI: soal yang rusak dibuang, sisanya dipakai. */
    static List<Soal> sanitize(List<Soal> soal) {
        List<Soal> out = new ArrayList<>();
        if (soal == null) {
            return out;
        }
        for (Soal item : soal) {
            Soal s = clean(item);
            boolean ok = !s.pertanyaan().isEmpty()
                    && s.opsi().size() >= 2 && s.opsi().size() <= 6
                    && s.opsi().stream().noneMatch(String::isEmpty)
                    && s.kunci() >= 0 && s.kunci() < s.opsi().size();
            if (ok) {
                out.add(s);
            }
        }
        return out;
    }

    private static Soal clean(Soal s) {
        String topik = s.topik() == null ? "" : s.topik().trim();
        if (topik.length() > 100) {
            topik = topik.substring(0, 100);
        }
        List<String> opsi = s.opsi() == null ? List.of()
                : s.opsi().stream().map(o -> o == null ? "" : o.trim()).toList();
        return new Soal(s.pertanyaan() == null ? "" : s.pertanyaan().trim(), opsi, s.kunci(), topik,
                s.pembahasan() == null ? "" : s.pembahasan().trim(),
                s.rujukan() == null ? "" : s.rujukan().trim());
    }

    private static String cleanTitle(String title) throws ValidationException {
        String clean = title == null ? "" : title.trim();
        if (clean.isEmpty()) {
            throw new ValidationException("Judul kuis wajib diisi");
        }
        return clean.length() > 150 ? clean.substring(0, 150) : clean;
    }

    private MateriItem ownedMateri(int userId, int materiId) throws EntityNotFoundException {
        return materiRepository.findItem(materiId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Materi", materiId));
    }
}
