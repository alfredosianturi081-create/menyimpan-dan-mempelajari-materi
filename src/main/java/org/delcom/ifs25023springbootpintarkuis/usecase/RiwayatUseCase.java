package org.delcom.ifs25023springbootpintarkuis.usecase;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.HasilDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.HasilSoal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisDetail;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Percobaan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.RiwayatItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Ringkasan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.TopikLemah;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.TrenTitik;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IKuisRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IMateriRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPengaturanRepository;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPercobaanRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Use case pengerjaan kuis: kirim jawaban, riwayat, hasil, dan ringkasan progres. */
public class RiwayatUseCase {

    public static final int WEAK_TOPIC_PERCENT = 75;
    public static final int MAX_WEAK_TOPICS = 3;
    private static final int TOPIC_WINDOW = 50;

    private final IPercobaanRepository percobaanRepository;
    private final IKuisRepository kuisRepository;
    private final IMateriRepository materiRepository;
    private final IPengaturanRepository pengaturanRepository;
    private final KuisUseCase kuisUseCase;

    public RiwayatUseCase(IPercobaanRepository percobaanRepository, IKuisRepository kuisRepository,
                          IMateriRepository materiRepository, IPengaturanRepository pengaturanRepository,
                          KuisUseCase kuisUseCase) {
        this.percobaanRepository = percobaanRepository;
        this.kuisRepository = kuisRepository;
        this.materiRepository = materiRepository;
        this.pengaturanRepository = pengaturanRepository;
        this.kuisUseCase = kuisUseCase;
    }

    /** Menilai jawaban (indeks pilihan; null = tidak dijawab) dan menyimpannya sebagai satu percobaan. */
    public Percobaan submit(int userId, int kuisId, List<Integer> answers)
            throws EntityNotFoundException, ValidationException {
        KuisDetail detail = kuisUseCase.forAttempt(userId, kuisId);
        int benar = 0;
        List<Integer> stored = new ArrayList<>();
        for (int i = 0; i < detail.soal().size(); i++) {
            Integer pick = answers != null && i < answers.size() ? answers.get(i) : null;
            stored.add(pick);
            if (pick != null && pick == detail.soal().get(i).kunci()) {
                benar++;
            }
        }
        return percobaanRepository.save(new Percobaan(0, kuisId, userId, benar, detail.soal().size(), stored,
                LocalDateTime.now()));
    }

    /** Riwayat pengguna, terbaru dulu. */
    public List<RiwayatItem> history(int userId) {
        return percobaanRepository.findItemsByUser(userId);
    }

    /** Hasil satu percobaan berikut kunci dan jawaban pengguna. */
    public HasilDetail detail(int userId, int percobaanId) throws EntityNotFoundException {
        RiwayatItem item = percobaanRepository.findItem(percobaanId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Hasil kuis", percobaanId));
        Percobaan p = item.percobaan();
        KuisDetail kuis = kuisUseCase.review(userId, p.kuisId());
        List<HasilSoal> hasil = new ArrayList<>();
        for (int i = 0; i < kuis.soal().size(); i++) {
            Integer pick = i < p.jawaban().size() ? p.jawaban().get(i) : null;
            hasil.add(new HasilSoal(kuis.soal().get(i), pick));
        }
        return new HasilDetail(p, kuis.kuis(), kuis.materiTitle(), item.materiId(), hasil);
    }

    /** Ringkasan untuk dashboard dan halaman progres. */
    public Ringkasan summary(int userId) {
        List<RiwayatItem> history = percobaanRepository.findItemsByUser(userId);
        List<Integer> scores = history.stream().map(item -> item.percobaan().skor()).toList();
        LocalDateTime weekStart = LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay();
        int thisWeek = (int) history.stream().filter(item -> !item.percobaan().createdAt().isBefore(weekStart)).count();

        List<Integer> recent = scores.subList(0, Math.min(5, scores.size()));
        List<Integer> previous = scores.size() > 5 ? scores.subList(5, Math.min(10, scores.size())) : List.of();
        int improvement = previous.isEmpty() ? 0 : (int) Math.round(average(recent) - average(previous));

        List<TrenTitik> trend = new ArrayList<>();
        for (int i = Math.min(6, history.size()) - 1; i >= 0; i--) {
            trend.add(new TrenTitik(scores.get(i), history.get(i).percobaan().createdAt()));
        }
        return new Ringkasan(materiRepository.countByUser(userId), history.size(), thisWeek,
                pengaturanRepository.find(userId).targetMingguan(), (int) Math.round(average(scores)), improvement,
                history.isEmpty() ? null : history.get(0), trend, weakTopics(history));
    }

    private List<TopikLemah> weakTopics(List<RiwayatItem> history) {
        Map<Integer, List<Soal>> soalByKuis = new HashMap<>();
        Map<String, int[]> counts = new LinkedHashMap<>();   // topik -> {benar, total, materiId}
        for (RiwayatItem item : history.subList(0, Math.min(TOPIC_WINDOW, history.size()))) {
            Percobaan p = item.percobaan();
            List<Soal> soal = soalByKuis.computeIfAbsent(p.kuisId(), kuisRepository::findSoal);
            for (int i = 0; i < soal.size(); i++) {
                String topik = soal.get(i).topik();
                if (topik == null || topik.isBlank()) {
                    continue;
                }
                int[] c = counts.computeIfAbsent(topik, key -> new int[]{0, 0, item.materiId()});
                c[1]++;
                Integer pick = i < p.jawaban().size() ? p.jawaban().get(i) : null;
                if (pick != null && pick == soal.get(i).kunci()) {
                    c[0]++;
                }
            }
        }
        List<TopikLemah> weak = new ArrayList<>();
        counts.forEach((topik, c) -> {
            int percent = (int) Math.round(100.0 * c[0] / c[1]);
            if (percent < WEAK_TOPIC_PERCENT) {
                weak.add(new TopikLemah(topik, percent, c[2]));
            }
        });
        weak.sort(Comparator.comparingInt(TopikLemah::persen));
        return weak.size() > MAX_WEAK_TOPICS ? new ArrayList<>(weak.subList(0, MAX_WEAK_TOPICS)) : weak;
    }

    private static double average(List<Integer> values) {
        return values.isEmpty() ? 0 : values.stream().mapToInt(Integer::intValue).average().orElse(0);
    }
}
