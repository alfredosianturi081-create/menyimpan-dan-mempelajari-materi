package org.delcom.ifs25023springbootpintarkuis.adapter.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Gender;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kebutuhan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Profil;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IProfilRepository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Implementasi JDBC untuk {@link IProfilRepository}. Tujuan penggunaan disimpan sebagai "BELAJAR,MENGAJAR". */
public class JdbcProfilRepository implements IProfilRepository {

    private static final String WHAT = "tabel profil_pengguna";
    private static final String COLUMNS = "user_id, phone, age, gender, needs, verified, verified_at";

    private final DataSource dataSource;

    public JdbcProfilRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    static String encodeNeeds(Set<Kebutuhan> needs) {
        return needs.stream().map(Enum::name).sorted().collect(Collectors.joining(","));
    }

    static Set<Kebutuhan> decodeNeeds(String text) {
        Set<Kebutuhan> needs = EnumSet.noneOf(Kebutuhan.class);
        if (text != null && !text.isBlank()) {
            Arrays.stream(text.split(",")).map(String::trim).map(Kebutuhan::valueOf).forEach(needs::add);
        }
        return needs;
    }

    private static Profil map(ResultSet rs) throws SQLException {
        return new Profil(rs.getInt("user_id"), rs.getString("phone"), rs.getInt("age"),
                Gender.valueOf(rs.getString("gender")), decodeNeeds(rs.getString("needs")),
                rs.getBoolean("verified"), JdbcSupport.dateTime(rs.getTimestamp("verified_at")));
    }

    @Override
    public Profil save(Profil p) {
        JdbcSupport.update(dataSource, "INSERT INTO profil_pengguna (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (user_id) DO UPDATE SET phone = EXCLUDED.phone, age = EXCLUDED.age, "
                + "gender = EXCLUDED.gender, needs = EXCLUDED.needs, verified = EXCLUDED.verified, "
                + "verified_at = EXCLUDED.verified_at", ps -> {
            ps.setInt(1, p.userId());
            ps.setString(2, p.phone());
            ps.setInt(3, p.age());
            ps.setString(4, p.gender().name());
            ps.setString(5, encodeNeeds(p.needs()));
            ps.setBoolean(6, p.verified());
            ps.setTimestamp(7, JdbcSupport.timestamp(p.verifiedAt()));
        }, WHAT);
        return p;
    }

    @Override
    public Optional<Profil> findByUserId(int userId) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM profil_pengguna WHERE user_id = ?",
                ps -> ps.setInt(1, userId), JdbcProfilRepository::map, WHAT).stream().findFirst();
    }

    @Override
    public Optional<Profil> findByPhone(String phone) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM profil_pengguna WHERE phone = ?",
                ps -> ps.setString(1, phone), JdbcProfilRepository::map, WHAT).stream().findFirst();
    }
}
