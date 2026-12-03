package org.delcom.ifs25023springbootpintarkuis.domain.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kuis;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisStatus;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;

import java.util.List;
import java.util.Optional;

/** Port kuis dan soalnya. Penyimpanan kuis + soal bersifat atomik. */
public interface IKuisRepository extends IRepository<Kuis, Integer> {

    /** Menyimpan kuis baru beserta seluruh soalnya dalam satu transaksi. */
    Kuis saveWithSoal(Kuis kuis, List<Soal> soal);

    /** Mengganti judul dan seluruh soal, status kembali menjadi DRAF. */
    void replaceSoal(int kuisId, String title, List<Soal> soal);

    void updateStatus(int kuisId, KuisStatus status);

    List<Soal> findSoal(int kuisId);

    List<KuisItem> findItemsByUser(int userId);

    Optional<KuisItem> findItem(int kuisId, int userId);
}
