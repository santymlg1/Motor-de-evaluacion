package utp.edu.pe.domain;

import java.util.List;
import pe.edu.utp.poo.api.ExecutionContext;

public final class EvaluationRules {
    private EvaluationRules() {
    }

    public static String decideStrategyId(ExecutionContext context) {
        if (context.isHighPrecisionRequired() || context.getInputLength() > 400) {
            return "scala-deep-evaluator";
        }
        if (context.getErrorRate() > 0.25 || context.getLatencyMs() > 150) {
            return "java-syntax-evaluator";
        }
        return "java-style-evaluator";
    }

    public static List<ExecutionContext> defaultScenarios() {
        return List.of(
                ExecutionContext.builder()
                        .scenario("ESCENARIO_1_RAPIDO_ESTILO")
                        .errorRate(0.05)
                        .latencyMs(20)
                        .inputLength(120)
                        .highPrecisionRequired(false)
                        .build(),
                ExecutionContext.builder()
                        .scenario("ESCENARIO_2_ALTA_CARGA_SINTAXIS")
                        .errorRate(0.40)
                        .latencyMs(210)
                        .inputLength(250)
                        .highPrecisionRequired(false)
                        .build(),
                ExecutionContext.builder()
                        .scenario("ESCENARIO_3_PRECISION_SCALA")
                        .errorRate(0.10)
                        .latencyMs(45)
                        .inputLength(650)
                        .highPrecisionRequired(true)
                        .build()
        );
    }
}
