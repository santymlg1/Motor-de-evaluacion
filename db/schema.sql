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
-- Esquema de persistencia para auditoria de decisiones

-- Esquema de persistencia para auditoria de decisiones
