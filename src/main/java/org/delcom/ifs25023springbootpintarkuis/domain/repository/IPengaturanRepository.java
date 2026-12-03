package org.delcom.ifs25023springbootpintarkuis.domain.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;

/** Port preferensi belajar. Mengembalikan nilai bawaan bila pengguna belum pernah menyimpan. */
public interface IPengaturanRepository {

    Pengaturan find(int userId);

    void save(int userId, Pengaturan pengaturan);
}
