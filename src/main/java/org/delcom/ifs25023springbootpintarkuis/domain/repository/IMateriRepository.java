package org.delcom.ifs25023springbootpintarkuis.domain.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Port materi. Semua pencarian per pengguna agar materi pribadi tidak bocor ke akun lain. */
public interface IMateriRepository extends IRepository<Materi, Integer> {

    /** Materi milik pengguna (terbaru dulu) beserta jumlah soalnya. */
    List<MateriItem> findItemsByUser(int userId);

    /** Satu materi milik pengguna; kosong bila tidak ada atau milik orang lain. */
    Optional<MateriItem> findItem(int id, int userId);

    void touchOpened(int id, LocalDateTime openedAt);

    /** Nomor materi berikutnya (nomor tidak pernah dipakai ulang). */
    int nextNumber();

    int countByUser(int userId);
}
