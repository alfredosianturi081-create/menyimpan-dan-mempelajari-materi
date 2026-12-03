package org.delcom.ifs25023springbootpintarkuis.adapter.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Materi;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriItem;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.MateriJenis;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IMateriRepository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Implementasi JDBC untuk {@link IMateriRepository}. */
public class JdbcMateriRepository implements IMateriRepository {

    private static final String WHAT = "tabel materi";
    private static final String COLUMNS = "m.id, m.user_id, m.title, m.jenis, m.content, m.file_path, m.course_name, "
            + "m.extra_note, m.pages, m.file_size, m.saved_date, m.last_opened";
    private static final String SOAL_COUNT = "(SELECT COUNT(*) FROM soal s JOIN kuis k ON k.id = s.kuis_id "
            + "WHERE k.materi_id = m.id) AS soal_count";

    private final DataSource dataSource;

    public JdbcMateriRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static Materi map(ResultSet rs) throws SQLException {
        return new Materi(rs.getInt("id"), rs.getInt("user_id"), rs.getString("title"),
                MateriJenis.valueOf(rs.getString("jenis")), rs.getString("content"), rs.getString("file_path"),
                rs.getString("course_name"), rs.getString("extra_note"),
                rs.getObject("pages", Integer.class), rs.getObject("file_size", Long.class),
                rs.getObject("saved_date", LocalDate.class), JdbcSupport.dateTime(rs.getTimestamp("last_opened")));
    }

    private static MateriItem mapItem(ResultSet rs) throws SQLException {
        return new MateriItem(map(rs), rs.getInt("soal_count"));
    }

    @Override
    public Materi save(Materi m) {
        String sql = "INSERT INTO materi (user_id, title, jenis, content, file_path, course_name, extra_note, pages, "
                + "file_size, saved_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int id = JdbcSupport.insert(dataSource, sql, ps -> {
            ps.setInt(1, m.userId());
            ps.setString(2, m.title());
            ps.setString(3, m.jenis().name());
            JdbcSupport.setString(ps, 4, m.content());
            JdbcSupport.setString(ps, 5, m.filePath());
            JdbcSupport.setString(ps, 6, m.courseName());
            JdbcSupport.setString(ps, 7, m.extraNote());
            JdbcSupport.setInt(ps, 8, m.pages());
            JdbcSupport.setLong(ps, 9, m.fileSize());
            ps.setObject(10, m.savedDate());
        }, WHAT);
        return new Materi(id, m.userId(), m.title(), m.jenis(), m.content(), m.filePath(), m.courseName(),
                m.extraNote(), m.pages(), m.fileSize(), m.savedDate(), m.lastOpened());
    }

    @Override
    public List<Materi> findAll() {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM materi m ORDER BY m.id",
                JdbcSupport.NONE, JdbcMateriRepository::map, WHAT);
    }

    @Override
    public Optional<Materi> findById(Integer id) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM materi m WHERE m.id = ?",
                ps -> ps.setInt(1, id), JdbcMateriRepository::map, WHAT).stream().findFirst();
    }

    @Override
    public List<Materi> findBy(Predicate<Materi> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return JdbcSupport.update(dataSource, "DELETE FROM materi WHERE id = ?", ps -> ps.setInt(1, id), WHAT) > 0;
    }

    @Override
    public void update(Materi m) {
        JdbcSupport.update(dataSource,
                "UPDATE materi SET title = ?, course_name = ?, extra_note = ? WHERE id = ?", ps -> {
                    ps.setString(1, m.title());
                    JdbcSupport.setString(ps, 2, m.courseName());
                    JdbcSupport.setString(ps, 3, m.extraNote());
                    ps.setInt(4, m.id());
                }, WHAT);
    }

    @Override
    public List<MateriItem> findItemsByUser(int userId) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + ", " + SOAL_COUNT
                        + " FROM materi m WHERE m.user_id = ? ORDER BY m.saved_date DESC, m.id DESC",
                ps -> ps.setInt(1, userId), JdbcMateriRepository::mapItem, WHAT);
    }

    @Override
    public Optional<MateriItem> findItem(int id, int userId) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + ", " + SOAL_COUNT
                        + " FROM materi m WHERE m.id = ? AND m.user_id = ?",
                ps -> {
                    ps.setInt(1, id);
                    ps.setInt(2, userId);
                }, JdbcMateriRepository::mapItem, WHAT).stream().findFirst();
    }

    @Override
    public void touchOpened(int id, LocalDateTime openedAt) {
        JdbcSupport.update(dataSource, "UPDATE materi SET last_opened = ? WHERE id = ?", ps -> {
            ps.setTimestamp(1, JdbcSupport.timestamp(openedAt));
            ps.setInt(2, id);
        }, WHAT);
    }

    @Override
    public int nextNumber() {
        // Nomor diambil dari sequence identity, sehingga nomor materi yang sudah dihapus tidak dipakai ulang.
        String sequence = JdbcSupport.query(dataSource, "SELECT pg_get_serial_sequence('materi', 'id')",
                JdbcSupport.NONE, rs -> rs.getString(1), WHAT).stream().findFirst().orElse(null);
        if (sequence == null) {
            return 1;
        }
        return JdbcSupport.query(dataSource,
                "SELECT CASE WHEN is_called THEN last_value + 1 ELSE last_value END FROM " + sequence,
                JdbcSupport.NONE, rs -> rs.getInt(1), WHAT).stream().findFirst().orElse(1);
    }

    @Override
    public int countByUser(int userId) {
        return JdbcSupport.query(dataSource, "SELECT COUNT(*) FROM materi WHERE user_id = ?",
                ps -> ps.setInt(1, userId), rs -> rs.getInt(1), WHAT).get(0);
    }
}
