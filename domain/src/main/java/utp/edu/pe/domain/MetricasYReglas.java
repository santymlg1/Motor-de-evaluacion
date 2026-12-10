package utp.edu.pe.domain;

import java.util.List;
import pe.edu.utp.poo.api.ExecutionContext;

public final class MetricasYReglas {
    private MetricasYReglas() {
    }

    public static double calcularMetricaCarga(ExecutionContext contexto) {
        if (contexto == null || contexto.getScenario() == null) {
            return 0.2;
        }
        return switch (contexto.getScenario()) {
            case "ESCENARIO_2_ALTA_CARGA_SINTAXIS" -> 0.9;
            case "ESCENARIO_3_PRECISION_SCALA" -> 0.4;
            default -> 0.25;
        };
    }

    public static double calcularMetricaExigencia(ExecutionContext contexto, Submission envio) {
        double baseExigencia = 0.3;
        if (contexto != null && contexto.getScenario() != null) {
            baseExigencia = switch (contexto.getScenario()) {
                case "ESCENARIO_3_PRECISION_SCALA" -> 0.85;
                case "ESCENARIO_2_ALTA_CARGA_SINTAXIS" -> 0.5;
                default -> 0.35;
            };
        }
        int longitud = (envio != null && envio.getSourceCode() != null)
                ? envio.getSourceCode().length()
                : 0;
        double factorLongitud = Math.min(0.15, longitud / 600.0);
        return Math.min(1.0, Math.max(0.0, baseExigencia + factorLongitud));
    }

    public static String reglaPorCargaYExigencia(ExecutionContext contexto, Submission envio) {
        double carga = calcularMetricaCarga(contexto);
        double exigencia = calcularMetricaExigencia(contexto, envio);
        if (carga >= 0.75) {
            return "java-syntax-evaluator";
        }
        if (exigencia >= 0.75) {
            return "scala-deep-evaluator";
        }
        return "java-style-evaluator";
    }

    public static String reglaPorEscenario(ExecutionContext contexto) {
        if (contexto == null || contexto.getScenario() == null) {
            return "java-style-evaluator";
        }
        return switch (contexto.getScenario()) {
            case "ESCENARIO_2_ALTA_CARGA_SINTAXIS" -> "java-syntax-evaluator";
            case "ESCENARIO_3_PRECISION_SCALA" -> "scala-deep-evaluator";
            default -> "java-style-evaluator";
        };
    }

    public static List<ExecutionContext> tresEscenarios() {
        return EvaluationRules.defaultScenarios();
    }
}