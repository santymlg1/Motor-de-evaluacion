package utp.edu.pe.plugins.java;

import pe.edu.utp.poo.api.EvaluationResult;
import pe.edu.utp.poo.api.Evaluator;
import pe.edu.utp.poo.api.ExecutionContext;

public class StyleEvaluator implements Evaluator {
    @Override
    public String id() {
        return "java-style-evaluator";
    }

    @Override
    public boolean supports(ExecutionContext context) {
        return context != null && !context.isHighPrecisionRequired();
    }

    @Override
    public EvaluationResult<String> evaluate(String submission) {
        if (submission == null || submission.isBlank()) {
            return new EvaluationResult<>(0.0, "Sin contenido para evaluar estilo.", "STYLE_EMPTY");
        }
        int lineCount = submission.split("\\R").length;
        boolean usesCamelCaseHint = submission.matches("(?s).*\\b[a-z][a-zA-Z0-9]*\\b.*");
        double score = usesCamelCaseHint ? 90.0 : 65.0;
        if (lineCount > 120) {
            score -= 15.0;
        }
        return new EvaluationResult<>(
                Math.max(0.0, score),
                "Estilo evaluado (" + lineCount + " lineas analizadas).",
                "STYLE_OK"
        );
    }
}