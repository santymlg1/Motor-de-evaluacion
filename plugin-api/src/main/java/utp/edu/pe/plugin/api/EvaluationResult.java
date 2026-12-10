package pe.edu.utp.poo.api;

import java.util.Objects;

public final class EvaluationResult<O> {
    private final double score;
    private final String feedback;
    private final O detail;

    public EvaluationResult(double score, String feedback, O detail) {
        this.score = score;
        this.feedback = Objects.requireNonNullElse(feedback, "");
        this.detail = detail;
    }

    public EvaluationResult(double score, String feedback) {
        this(score, feedback, null);
    }

    public double getScore() {
        return score;
    }

    public String getFeedback() {
        return feedback;
    }

    public O getDetail() {
        return detail;
    }
}