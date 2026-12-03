package org.delcom.ifs25023springbootpintarkuis.usecase;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriJenis;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.EntityNotFoundException;
import org.delcom.ifs25023springbootpintarkuis.domain.exception.ValidationException;
import org.delcom.ifs25023springbootpintarkuis.domain.pdf.ITextExtractor;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IMateriRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Use case bank materi: simpan (PDF atau catatan), cari, buka, hapus. */
public class MateriUseCase {

    public static final int MAX_TITLE = 150;

    private static final DateTimeFormatter SLASH_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final IMateriRepository materiRepository;
    private final ITextExtractor textExtractor;

    public MateriUseCase(IMateriRepository materiRepository, ITextExtractor textExtractor) {
        this.materiRepository = materiRepository;
        this.textExtractor = textExtractor;
    }

    /** Menyimpan materi PDF. Berkasnya sudah tersimpan di storage; teks dan halaman dibaca dari {@code data}. */
    public Materi addPdf(int userId, String title, String course, String note, String storedPath, byte[] data)
            throws ValidationException {
        String cleanTitle = cleanTitle(title);
        if (storedPath == null || storedPath.isBlank() || data == null || data.length == 0) {
            throw new ValidationException("Pilih berkas PDF (maksimal 20 MB)");
        }
        Integer pages = null;
        String text = null;
        try {
            ITextExtractor.PdfContent content = textExtractor.extract(data);
            pages = content.pages();
            text = content.text();
        } catch (IOException e) {
            // PDF tetap disimpan walau teksnya tidak terbaca (mis. hasil pindai).
        }
        return materiRepository.save(new Materi(0, userId, cleanTitle, MateriJenis.PDF, text, storedPath,
                blankToNull(course), blankToNull(note), pages, (long) data.length, LocalDate.now(), null));
    }

    /** Menyimpan materi berupa catatan teks. */
    public Materi addNote(int userId, String title, String course, String note, String content)
            throws ValidationException {
        String cleanTitle = cleanTitle(title);
        if (content == null || content.isBlank()) {
            throw new ValidationException("Isi catatan wajib diisi");
        }
        return materiRepository.save(new Materi(0, userId, cleanTitle, MateriJenis.CATATAN, content.trim(), null,
                blankToNull(course), blankToNull(note), null, null, LocalDate.now(), null));
    }

    /**
     * Daftar materi pengguna, terbaru dulu. {@code keyword} dicocokkan ke nomor, judul, dan tanggal;
     * {@code oldOnly} hanya menampilkan materi dari tahun-tahun sebelum tahun ini.
     */
    public List<MateriItem> list(int userId, String keyword, boolean oldOnly) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT).replace("#", "");
        int thisYear = LocalDate.now().getYear();
        return materiRepository.findItemsByUser(userId).stream()
                .filter(item -> !oldOnly || item.materi().savedDate().getYear() < thisYear)
                .filter(item -> needle.isEmpty() || matches(item.materi(), needle))
                .toList();
    }

    /** Membuka satu materi dan mencatat waktu terakhir dibuka. */
    public MateriItem open(int userId, int id) throws EntityNotFoundException {
        MateriItem item = materiRepository.findItem(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Materi", id));
        LocalDateTime now = LocalDateTime.now();
        materiRepository.touchOpened(id, now);
        Materi m = item.materi();
        return new MateriItem(new Materi(m.id(), m.userId(), m.title(), m.jenis(), m.content(), m.filePath(),
                m.courseName(), m.extraNote(), m.pages(), m.fileSize(), m.savedDate(), now), item.soalCount());
    }

    /** Menghapus materi (beserta kuisnya). Mengembalikan path berkas PDF yang perlu dihapus dari storage, bila ada. */
    public String delete(int userId, int id) throws EntityNotFoundException {
        MateriItem item = materiRepository.findItem(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Materi", id));
        materiRepository.deleteById(id);
        return item.materi().filePath();
    }

    public int nextNumber() {
        return materiRepository.nextNumber();
    }

    private static boolean matches(Materi m, String needle) {
        return String.format("%03d", m.id()).contains(needle)
                || Integer.toString(m.id()).equals(needle)
                || m.title().toLowerCase(Locale.ROOT).contains(needle)
                || m.savedDate().toString().contains(needle)
                || m.savedDate().format(SLASH_DATE).contains(needle);
    }

    private static String cleanTitle(String title) throws ValidationException {
        String clean = title == null ? "" : title.trim();
        if (clean.isEmpty()) {
            throw new ValidationException("Judul materi wajib diisi");
        }
        if (clean.length() > MAX_TITLE) {
            throw new ValidationException("Judul materi maksimal " + MAX_TITLE + " karakter");
        }
        return clean;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
