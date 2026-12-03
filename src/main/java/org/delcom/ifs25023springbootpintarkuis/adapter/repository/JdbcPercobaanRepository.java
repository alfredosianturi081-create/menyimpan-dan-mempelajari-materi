package org.delcom.ifs25023springbootpintarkuis.adapter.repository;

import org.delcom.ifs25023springbootpintarkuis.domain.entity.Percobaan;
import org.delcom.ifs25023springbootpintarkuis.domain.entity.RiwayatItem;
import org.delcom.ifs25023springbootpintarkuis.domain.repository.IPercobaanRepository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Implementasi JDBC untuk {@link IPercobaanRepository}. Jawaban disimpan sebagai "1,-1,0" (-1 = tidak dijawab). */
public class JdbcPercobaanRepository implements IPercobaanRepository {

    private static final String WHAT = "tabel percobaan";
    private static final String COLUMNS = "p.id, p.kuis_id, p.user_id, p.benar, p.total, p.jawaban, p.created_at";
    private static final String ITEM_COLUMNS = COLUMNS + ", k.title AS kuis_title, k.materi_id";

    private final DataSource dataSource;

    public JdbcPercobaanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    static String encode(List<Integer> answers) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < answers.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(answers.get(i) == null ? -1 : answers.get(i));
        }
        return sb.toString();
    }

    static List<Integer> decode(String text) {
        List<Integer> answers = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return answers;
        }
        for (String part : text.split(",")) {
            int value = Integer.parseInt(part.trim());
            answers.add(value < 0 ? null : value);
        }
        return answers;
    }

    private static Percobaan map(ResultSet rs) throws SQLException {
        return new Percobaan(rs.getInt("id"), rs.getInt("kuis_id"), rs.getInt("user_id"), rs.getInt("benar"),
                rs.getInt("total"), decode(rs.getString("jawaban")), JdbcSupport.dateTime(rs.getTimestamp("created_at")));
    }

    private static RiwayatItem mapItem(ResultSet rs) throws SQLException {
        return new RiwayatItem(map(rs), rs.getString("kuis_title"), rs.getInt("materi_id"));
    }

    @Override
    public Percobaan save(Percobaan p) {
        int id = JdbcSupport.insert(dataSource,
                "INSERT INTO percobaan (kuis_id, user_id, benar, total, jawaban, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                ps -> {
                    ps.setInt(1, p.kuisId());
                    ps.setInt(2, p.userId());
                    ps.setInt(3, p.benar());
                    ps.setInt(4, p.total());
                    ps.setString(5, encode(p.jawaban()));
                    ps.setTimestamp(6, JdbcSupport.timestamp(p.createdAt()));
                }, WHAT);
        return new Percobaan(id, p.kuisId(), p.userId(), p.benar(), p.total(), p.jawaban(), p.createdAt());
    }

    @Override
    public List<Percobaan> findAll() {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM percobaan p ORDER BY p.id",
                JdbcSupport.NONE, JdbcPercobaanRepository::map, WHAT);
    }

    @Override
    public Optional<Percobaan> findById(Integer id) {
        return JdbcSupport.query(dataSource, "SELECT " + COLUMNS + " FROM percobaan p WHERE p.id = ?",
                ps -> ps.setInt(1, id), JdbcPercobaanRepository::map, WHAT).stream().findFirst();
    }

    @Override
    public List<Percobaan> findBy(Predicate<Percobaan> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return JdbcSupport.update(dataSource, "DELETE FROM percobaan WHERE id = ?", ps -> ps.setInt(1, id), WHAT) > 0;
    }

    @Override
    public void update(Percobaan p) {
        JdbcSupport.update(dataSource, "UPDATE percobaan SET benar = ?, total = ?, jawaban = ? WHERE id = ?", ps -> {
            ps.setInt(1, p.benar());
            ps.setInt(2, p.total());
            ps.setString(3, encode(p.jawaban()));
            ps.setInt(4, p.id());
        }, WHAT);
    }

    @Override
    public List<RiwayatItem> findItemsByUser(int userId) {
        return JdbcSupport.query(dataSource, "SELECT " + ITEM_COLUMNS
                        + " FROM percobaan p JOIN kuis k ON k.id = p.kuis_id WHERE p.user_id = ? "
                        + "ORDER BY p.created_at DESC, p.id DESC",
                ps -> ps.setInt(1, userId), JdbcPercobaanRepository::mapItem, WHAT);
    }

    @Override
    public Optional<RiwayatItem> findItem(int id, int userId) {
        return JdbcSupport.query(dataSource, "SELECT " + ITEM_COLUMNS
                        + " FROM percobaan p JOIN kuis k ON k.id = p.kuis_id WHERE p.id = ? AND p.user_id = ?",
                ps -> {
                    ps.setInt(1, id);
                    ps.setInt(2, userId);
                }, JdbcPercobaanRepository::mapItem, WHAT).stream().findFirst();
    }
}
