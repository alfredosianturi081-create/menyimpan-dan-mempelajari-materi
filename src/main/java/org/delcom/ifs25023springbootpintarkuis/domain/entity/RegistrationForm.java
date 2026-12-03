package org.delcom.ifs25023springbootpintarkuis.domain.entity;

import java.util.Set;

/** Isian langkah 1 pendaftaran, sebagaimana diketik pengguna (belum divalidasi). */
public record RegistrationForm(String username, String fullName, Integer age, Gender gender, String phone,
                               String password, Set<Kebutuhan> needs) {
}
