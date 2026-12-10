package utp.edu.pe.plugins.java;

import java.util.Objects;
import pe.edu.utp.poo.api.EvaluationResult;
import pe.edu.utp.poo.api.Evaluator;

public abstract class AbstractCodeEvaluator implements Evaluator {
    private final String evaluatorId;

    protected AbstractCodeEvaluator(String evaluatorId) {
        this.evaluatorId = Objects.requireNonNull(evaluatorId, "evaluatorId no puede ser nulo");
    }

    @Override
    public String id() {
        return evaluatorId;
    }

    protected int countNonEmptyLines(String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) {
            return 0;
        }
        return (int) sourceCode.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .count();
    }

    @Override
    public abstract EvaluationResult<String> evaluate(String sourceCode);
}
