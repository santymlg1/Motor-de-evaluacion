package utp.edu.pe.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import utp.edu.pe.domain.DecisionRecord;

public final class DecisionRepository {
    private final String jdbcUrl;

    public DecisionRepository(String dbFilePath) {
        this.jdbcUrl = "jdbc:sqlite:" + dbFilePath;
        initSchema();
    }

    private void initSchema() {
        String sql = """
                CREATE TABLE IF NOT EXISTS decision_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    submission_id TEXT NOT NULL,
                    scenario TEXT NOT NULL,
                    strategy_id TEXT NOT NULL,
                    reason TEXT NOT NULL,
                    score REAL NOT NULL,
                    duration_nanos INTEGER NOT NULL,
                    created_at TEXT NOT NULL
                );
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Error inicializando base de datos SQLite", e);
        }
    }

    // CREATE
    public void save(DecisionRecord record) {
        String sql = """
                INSERT INTO decision_records
                (submission_id, scenario, strategy_id, reason, score, duration_nanos, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?);
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getSubmissionId());
            ps.setString(2, record.getScenario());
            ps.setString(3, record.getStrategyId());
            ps.setString(4, record.getReason());
            ps.setDouble(5, record.getScore());
            ps.setLong(6, record.getDurationNanos());
            ps.setString(7, record.getTimestamp().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error guardando DecisionRecord en SQLite", e);
        }
    }

    // READ (todos)
    public List<DecisionRecord> findAll() {
        String sql = """
                SELECT submission_id, scenario, strategy_id, reason, score, duration_nanos, created_at
                FROM decision_records
                ORDER BY id ASC;
                """;
        List<DecisionRecord> out = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                out.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error consultando decision_records en SQLite", e);
        }
        return out;
    }

    // READ (por id)
    public DecisionRecord findById(long id) {
        String sql = """
                SELECT submission_id, scenario, strategy_id, reason, score, duration_nanos, created_at
                FROM decision_records
                WHERE id = ?;
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error buscando registro por id en SQLite", e);
        }
    }

    // UPDATE
    public boolean updateScore(long id, double nuevoPuntaje, String nuevoMotivo) {
        String sql = """
                UPDATE decision_records
                SET score = ?, reason = ?
                WHERE id = ?;
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoPuntaje);
            ps.setString(2, nuevoMotivo);
            ps.setLong(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error actualizando registro en SQLite", e);
        }
    }

    // DELETE (por id)
    public boolean deleteById(long id) {
        String sql = "DELETE FROM decision_records WHERE id = ?;";
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error eliminando registro en SQLite", e);
        }
    }

    // DELETE (todos)
    public int deleteAll() {
        String sql = "DELETE FROM decision_records;";
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Error limpiando decision_records en SQLite", e);
        }
    }

    private DecisionRecord mapRow(ResultSet rs) throws SQLException {
        return new DecisionRecord(
                rs.getString("submission_id"),
                rs.getString("scenario"),
                rs.getString("strategy_id"),
                rs.getString("reason"),
                rs.getDouble("score"),
                rs.getLong("duration_nanos"),
                Instant.parse(rs.getString("created_at"))
        );
    }
}