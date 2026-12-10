package utp.edu.pe.adaptive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.api.Evaluator;
import pe.edu.utp.poo.api.ExecutionContext;
import utp.edu.pe.domain.DecisionRecord;
import utp.edu.pe.domain.MetricasYReglas;
import utp.edu.pe.domain.Submission;

class AdaptiveEngineTest {

    @Test
    void deberiaCargarPluginsPorReflectionYEvaluarTresEscenarios() {
        List<Evaluator> plugins = PluginReflectionLoader.instanciarEvaluadores(List.of(
                "utp.edu.pe.plugins.java.StyleEvaluator",
                "utp.edu.pe.plugins.java.SyntaxEvaluator",
                "utp.edu.pe.plugins.scala.ScalaDeepEvaluator"
        ));

        assertEquals(3, plugins.size());

        AdaptiveEngine engine = new AdaptiveEngine(plugins);
        Submission envio = new Submission(
                "ENV-TEST",
                "EST-2026",
                "public class Prueba { public static void main(String[] args) { System.out.println(1); } }"
        );

        List<ExecutionContext> escenarios = MetricasYReglas.tresEscenarios();
        assertEquals(3, escenarios.size());

        DecisionRecord r1 = engine.evaluateSubmission(envio, escenarios.get(0));
        DecisionRecord r2 = engine.evaluateSubmission(envio, escenarios.get(1));
        DecisionRecord r3 = engine.evaluateSubmission(envio, escenarios.get(2));

        assertNotNull(r1);
        assertEquals("java-style-evaluator", r1.getStrategyId());
        assertEquals("java-syntax-evaluator", r2.getStrategyId());
        assertEquals("scala-deep-evaluator", r3.getStrategyId());
        assertTrue(r3.getScore() > 0.0);
    }
}