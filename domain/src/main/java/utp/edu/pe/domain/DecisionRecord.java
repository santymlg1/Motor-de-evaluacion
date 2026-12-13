package utp.edu.pe.domain;

import java.time.Instant;
import java.util.Objects;

public final class DecisionRecord {
    private final String submissionId;
    private final String scenario;
    private final String strategyId;
    private final String reason;
    private final double score;
    private final long durationNanos;
    private final Instant timestamp;

    public DecisionRecord(
            String submissionId,
            String scenario,
            String strategyId,
            String reason,
            double score,
            long durationNanos,
            Instant timestamp
    ) {
        this.submissionId = Objects.requireNonNull(submissionId);
        this.scenario = Objects.requireNonNull(scenario);
        this.strategyId = Objects.requireNonNull(strategyId);
        this.reason = Objects.requireNonNull(reason);
        this.score = score;
        this.durationNanos = durationNanos;
        this.timestamp = Objects.requireNonNullElseGet(timestamp, Instant::now);
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public String getScenario() {
        return scenario;
    }

    public String getStrategyId() {
        return strategyId;
    }

    public String getReason() {
        return reason;
    }

    public double getScore() {
        return score;
    }

    public long getDurationNanos() {
        return durationNanos;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
