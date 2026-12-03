package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.time.LocalDateTime;
import java.util.Set;

/** Data tambahan akun: nomor HP terverifikasi (format E.164, mis. +6281234567890), umur, gender, tujuan. */
public record Profil(int userId, String phone, int age, Gender gender, Set<Kebutuhan> needs,
                     boolean verified, LocalDateTime verifiedAt) {
}
