package org.delcom.ifs25023springbootpintarkuis.usecase;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Maskot;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Tema;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPengaturanRepository;

import java.util.regex.Pattern;

/** Use case preferensi: email, target kuis mingguan, dan tampilan terang/gelap. */
public class PengaturanUseCase {

    public static final int MIN_TARGET = 1;
    public static final int MAX_TARGET = 30;

    private static final Pattern EMAIL = Pattern.compile("\\S+@\\S+\\.\\S+");

    private final IPengaturanRepository repository;

    public PengaturanUseCase(IPengaturanRepository repository) {
        this.repository = repository;
    }

    public Pengaturan get(int userId) {
        return repository.find(userId);
    }

    public Pengaturan save(int userId, String email, int target, Tema tema) throws ValidationException {
        String cleanEmail = email == null ? "" : email.trim();
        if (!cleanEmail.isEmpty() && (cleanEmail.length() > 150 || !EMAIL.matcher(cleanEmail).matches())) {
            throw new ValidationException("Format alamat email belum benar");
        }
        if (target < MIN_TARGET || target > MAX_TARGET) {
            throw new ValidationException("Target mingguan antara " + MIN_TARGET + " dan " + MAX_TARGET + " kuis");
        }
        Pengaturan current = repository.find(userId);   // teman belajar tidak ikut berubah
        Pengaturan pengaturan = new Pengaturan(cleanEmail, target, tema == null ? Tema.TERANG : tema,
                current.maskot(), current.animasi());
        repository.save(userId, pengaturan);
        return pengaturan;
    }

    /** Mengubah hanya tema (dipakai pilihan Terang/Gelap), preferensi lain dipertahankan. */
    public Pengaturan saveTheme(int userId, Tema tema) {
        Pengaturan current = repository.find(userId);
        Pengaturan updated = new Pengaturan(current.email(), current.targetMingguan(), tema == null ? Tema.TERANG : tema,
                current.maskot(), current.animasi());
        repository.save(userId, updated);
        return updated;
    }

    /** Mengubah hanya teman belajar: pilihan maskot dan animasi hidup/mati. */
    public Pengaturan saveCompanion(int userId, Maskot maskot, boolean animasi) {
        Pengaturan current = repository.find(userId);
        Pengaturan updated = new Pengaturan(current.email(), current.targetMingguan(), current.tema(),
                maskot == null ? Maskot.KUCING : maskot, animasi);
        repository.save(userId, updated);
        return updated;
    }
}
