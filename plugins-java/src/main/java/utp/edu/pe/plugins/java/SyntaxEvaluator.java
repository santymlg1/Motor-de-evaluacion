package utp.edu.pe.plugins.java;

import pe.edu.utp.poo.api.EvaluationResult;
import pe.edu.utp.poo.api.Evaluator;
import pe.edu.utp.poo.api.ExecutionContext;

public class SyntaxEvaluator implements Evaluator {
    @Override
    public String id() {
        return "java-syntax-evaluator";
    }

    @Override
    public boolean supports(ExecutionContext context) {
        return context != null && !context.isHighPrecisionRequired();
    }

    @Override
    public EvaluationResult<String> evaluate(String submission) {
        if (submission == null || submission.isBlank()) {
            return new EvaluationResult<>(0.0, "Envio vacio: no se encontro codigo para validar sintaxis.", "SYNTAX_EMPTY");
        }
        boolean hasBraces = submission.contains("{") && submission.contains("}");
        boolean hasSemicolon = submission.contains(";");
        double score = (hasBraces ? 50.0 : 15.0) + (hasSemicolon ? 50.0 : 20.0);
        String feedback = hasBraces && hasSemicolon
                ? "Sintaxis basica valida en Java."
                : "Revisar llaves '{ }' o punto y coma ';'.";
        return new EvaluationResult<>(Math.min(100.0, score), feedback, "SYNTAX_OK");
    }
}