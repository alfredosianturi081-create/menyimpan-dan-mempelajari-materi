package org.delcom.ifs25023springbootpintarkuis.adapter.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Maskot;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Pengaturan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Tema;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPengaturanRepository;

import javax.sql.DataSource;

/** Implementasi JDBC untuk {@link IPengaturanRepository}. */
public class JdbcPengaturanRepository implements IPengaturanRepository {

    private static final String WHAT = "tabel pengaturan_pengguna";

    private final DataSource dataSource;

    public JdbcPengaturanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Pengaturan find(int userId) {
        return JdbcSupport.query(dataSource,
                        "SELECT email, target_mingguan, theme, maskot, animasi FROM pengaturan_pengguna WHERE user_id = ?",
                        ps -> ps.setInt(1, userId),
                        rs -> new Pengaturan(rs.getString("email") == null ? "" : rs.getString("email"),
                                rs.getInt("target_mingguan"), Tema.valueOf(rs.getString("theme")), Maskot.valueOf(rs.getString("maskot")),
                                rs.getBoolean("animasi")), WHAT)
                .stream().findFirst().orElse(Pengaturan.defaults());
    }

    @Override
    public void save(int userId, Pengaturan pengaturan) {
        JdbcSupport.update(dataSource,
                "INSERT INTO pengaturan_pengguna (user_id, email, target_mingguan, theme, maskot, animasi) "
                        + "VALUES (?, ?, ?, ?, ?, ?) "
                        + "ON CONFLICT (user_id) DO UPDATE SET email = EXCLUDED.email, "
                        + "target_mingguan = EXCLUDED.target_mingguan, theme = EXCLUDED.theme, "
                        + "maskot = EXCLUDED.maskot, animasi = EXCLUDED.animasi",
                ps -> {
                    ps.setInt(1, userId);
                    JdbcSupport.setString(ps, 2, pengaturan.email().isBlank() ? null : pengaturan.email());
                    ps.setInt(3, pengaturan.targetMingguan());
                    ps.setString(4, pengaturan.tema().name());
                    ps.setString(5, pengaturan.maskot().name());
                    ps.setBoolean(6, pengaturan.animasi());
                }, WHAT);
    }
}
