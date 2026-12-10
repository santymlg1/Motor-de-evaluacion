package utp.edu.pe.adaptive;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import pe.edu.utp.poo.api.EvaluationResult;
import pe.edu.utp.poo.api.Evaluator;
import pe.edu.utp.poo.api.ExecutionContext;
import utp.edu.pe.domain.AdaptationRule;
import utp.edu.pe.domain.DecisionRecord;
import utp.edu.pe.domain.EvaluationRules;
import utp.edu.pe.domain.Submission;

public final class AdaptiveEngine {
    private final List<Evaluator> evaluators;
    private final AdaptationRule rule;

    public AdaptiveEngine(List<Evaluator> evaluators) {
        this(evaluators, EvaluationRules::decideStrategyId);
    }

    public AdaptiveEngine(List<Evaluator> evaluators, AdaptationRule rule) {
        this.evaluators = List.copyOf(Objects.requireNonNull(evaluators, "evaluators no puede ser nulo"));
        this.rule = Objects.requireNonNull(rule, "rule no puede ser nulo");
    }

    public DecisionRecord evaluateSubmission(Submission submission, ExecutionContext context) {
        Objects.requireNonNull(submission, "submission no puede ser nulo");
        Objects.requireNonNull(context, "context no puede ser nulo");

        long start = System.nanoTime();
        String chosenId = rule.selectStrategyId(context);

        Evaluator selected = evaluators.stream()
                .filter(ev -> ev.id().equals(chosenId) && ev.supports(context))
                .findFirst()
                .or(() -> evaluators.stream().filter(ev -> ev.supports(context)).findFirst())
                .orElseThrow(() -> new IllegalStateException("Ningun evaluador soporta el contexto: " + context.getScenario()));

        EvaluationResult<?> result = selected.evaluate(submission.getSourceCode());
        long elapsed = System.nanoTime() - start;

        double score = result != null ? result.getScore() : 0.0;
        String reason = result != null && result.getFeedback() != null
                ? "[" + selected.id() + "] " + result.getFeedback()
                : "Evaluado con " + selected.id();

        return new DecisionRecord(
                submission.getId(),
                context.getScenario(),
                selected.id(),
                reason,
                score,
                elapsed,
                Instant.now()
        );
    }
}