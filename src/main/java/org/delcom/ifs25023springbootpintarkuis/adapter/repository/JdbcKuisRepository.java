package org.delcom.ifs25023springbootpintarkuis.adapter.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Kuis;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisSumber;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.KuisStatus;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.Soal;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IKuisRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Implementasi JDBC untuk {@link IKuisRepository}. Pilihan jawaban disimpan satu kolom, dipisah karakter U+001F. */
public class JdbcKuisRepository implements IKuisRepository {

    private static final String WHAT = "tabel kuis";
    private static final String SEPARATOR = "\u001F";
    private static final String COLUMNS = "k.id, k.user_id, k.materi_id, k.title, k.sumber, k.status, k.updated_at";
    private static final String ITEM_COLUMNS = COLUMNS + ", m.title AS materi_title, "
            + "(SELECT COUNT(*) FROM soal s WHERE s.kuis_id = k.id) AS soal_count";

    private final DataSource dataSource;

    public JdbcKuisRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static Kuis map(ResultSet rs) throws SQLException {
        return new Kuis(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("materi_id"), rs.getString("title"),
                KuisSumber.valueOf(rs.getString("sumber")), KuisStatus.valueOf(rs.getString("status")),
                JdbcSupport.dateTime(rs.getTimestamp("updated_at")));
    }

    private static KuisItem mapItem(ResultSet rs) throws SQLException {
        return new KuisItem(map(rs), rs.getString("materi_title"), rs.getInt("soal_count"));
    }

    private static void insertSoal(Connection connection, int kuisId, List<Soal> soal) throws SQLException {
        String sql = "INSERT INTO soal (kuis_id, urutan, pertanyaan, opsi, kunci, topik, pembahasan, rujukan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < soal.size(); i++) {
                Soal s = soal.get(i);
                ps.setInt(1, kuisId);
                ps.setInt(2, i);
                ps.setString(3, s.pertanyaan());
                ps.setString(4, String.join(SEPARATOR, s.opsi()));
                ps.setInt(5, s.kunci());
                JdbcSupport.setString(ps, 6, blankToNull(s.topik()));
                JdbcSupport.setString(ps, 7, s.pembahasan());
                JdbcSupport.setString(ps, 8, blankToNull(s.rujukan()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    @Override
    public Kuis saveWithSoal(Kuis kuis, List<Soal> soal) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int id = JdbcSupport.insert(connection,
                        "INSERT INTO kuis (user_id, materi_id, title, sumber, status, updated_at) VALUES (?, ?, ?, ?, ?, ?)",
                        ps -> {
                            ps.setInt(1, kuis.userId());
                            ps.setInt(2, kuis.materiId());
                            ps.setString(3, kuis.title());
                            ps.setString(4, kuis.sumber().name());
                            ps.setString(5, kuis.status().name());
                            ps.setTimestamp(6, JdbcSupport.timestamp(kuis.updatedAt()));
                        });
                insertSoal(connection, id, soal);
                connection.commit();
                return new Kuis(id, kuis.userId(), kuis.materiId(), kuis.title(), kuis.sumber(), kuis.status(), kuis.updatedAt());
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw JdbcSupport.failure(WHAT, e);
        }
    }

    @Override
    public void replaceSoal(int kuisId, String title, List<Soal> soal) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ps = connection.prepareStatement(
                        "UPDATE kuis SET title = ?, status = ?, updated_at = ? WHERE id = ?")) {
                    ps.setString(1, title);
                    ps.setString(2, KuisStatus.DRAF.name());
                    ps.setTimestamp(3, JdbcSupport.timestamp(LocalDateTime.now()));
                    ps.setInt(4, kuisId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = connection.prepareStatement("DELETE FROM soal WHERE kuis_id = ?")) {
                    ps.setInt(1, kuisId);
                    ps.executeUpdate();
                }
                insertSoal(connection, kuisId, soal);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw JdbcSupport.failure(WHAT, e);
        }
    }

    @Override
    public void updateStatus(int kuisId, KuisStatus status) {
        JdbcSupport.update(dataSource, "UPDATE kuis SET status = ?, updated_at = ? WHERE id = ?", ps -> {
            ps.setString(1, status.name());
            ps.setTimestamp(2, JdbcSupport.timestamp(LocalDateTime.now()));
            ps.setInt(3, kuisId);
        }, WHAT);
    }

    @Override
    public List<Soal> findSoal(int kuisId) {
        return JdbcSupport.query(dataSource,
                "SELECT pertanyaan, opsi, kunci, topik, pembahasan, rujukan FROM soal WHERE kuis_id = ? ORDER BY urutan",
                ps -> ps.setInt(1, kuisId),
                rs -> new Soal(rs.getString("pertanyaan"), Arrays.asList(rs.getString("opsi").split(SEPARATOR, -1)),
                        rs.getInt("kunci"), rs.getString("topik") == null ? "" : rs.getString("topik"),
                        rs.getString("pembahasan") == null ? "" : rs.getString("pembahasan"),
                        rs.getString("rujukan") == null ? "" : rs.getString("rujukan")), WHAT);
    }

    @Override
    public List<KuisItem> findItemsByUser(int userId) {
        return JdbcSupport.query(dataSource, "SELECT " + ITEM_COLUMNS
                        + " FROM kuis k JOIN materi m ON m.id = k.materi_id WHERE k.user_id = ? "
                        + "ORDER BY k.updated_at DESC, k.id DESC",
                ps -> ps.setInt(1, userId), JdbcKuisRepository::mapItem, WHAT);
    }

    @Override
    public Optional<KuisItem> findItem(int kuisId, int userId) {
        return JdbcSupport.query(dataSource, "SELECT " + ITEM_COLUMNS
                        + " FROM kuis k JOIN materi m ON m.id = k.materi_id WHERE k.id = ? AND k.user_id = ?",
                ps -> {
                    ps.setInt(1, kuisId);
                    ps.setInt(2, userId);
                }, JdbcKuisRepository::mapItem, WHAT).stream().findFirst();
    }

    @Override
    public Kuis save(Kuis kuis) {
        return saveWithSoal(kuis, List.of());
    }

    @Override
    public List<Kuis> findAll() {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM kuis k ORDER BY k.id",
                JdbcSupport.NONE, JdbcKuisRepository::map, WHAT);
    }

    @Override
    public Optional<Kuis> findById(Integer id) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM kuis k WHERE k.id = ?",
                ps -> ps.setInt(1, id), JdbcKuisRepository::map, WHAT).stream().findFirst();
    }

    @Override
    public List<Kuis> findBy(Predicate<Kuis> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return JdbcSupport.update(dataSource, "DELETE FROM kuis WHERE id = ?", ps -> ps.setInt(1, id), WHAT) > 0;
    }

    @Override
    public void update(Kuis kuis) {
        JdbcSupport.update(dataSource, "UPDATE kuis SET title = ?, status = ?, updated_at = ? WHERE id = ?", ps -> {
            ps.setString(1, kuis.title());
            ps.setString(2, kuis.status().name());
            ps.setTimestamp(3, JdbcSupport.timestamp(LocalDateTime.now()));
            ps.setInt(4, kuis.id());
        }, WHAT);
    }
}
