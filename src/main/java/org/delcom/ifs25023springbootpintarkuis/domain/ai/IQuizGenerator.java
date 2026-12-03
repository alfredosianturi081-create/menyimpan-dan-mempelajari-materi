package org.delcom.ifs25023springbootpintarkuis.domain.ai;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;

import java.util.List;

/** Port pembuat soal otomatis. Implementasinya (HTTP ke layanan AI) ada di layer adapter. */
public interface IQuizGenerator {

    /** Menyusun {@code count} soal pilihan ganda dari teks materi. */
    List<Soal> generate(String materiTitle, String materiText, int count, String difficulty, String focus)
            throws AiUnavailableException;
}
