package org.delcom.ifs25023springbootpintarkuis.domain.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Profil;

import java.util.Optional;

/** Port profil akun (nomor HP terverifikasi dan data pendaftaran). */
public interface IProfilRepository {

    Profil save(Profil profil);

    Optional<Profil> findByUserId(int userId);

    Optional<Profil> findByPhone(String phone);
}
