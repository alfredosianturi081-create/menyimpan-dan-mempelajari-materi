package org.delcom.ifs25023springbootpintarkuis.domain.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Percobaan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.RiwayatItem;

import java.util.List;
import java.util.Optional;

/** Port riwayat pengerjaan kuis. */
public interface IPercobaanRepository extends IRepository<Percobaan, Integer> {

    /** Riwayat pengguna, terbaru dulu. */
    List<RiwayatItem> findItemsByUser(int userId);

    Optional<RiwayatItem> findItem(int id, int userId);
}
