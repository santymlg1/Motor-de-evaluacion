package utp.edu.pe.plugins.java;

import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.api.EvaluationResult;
import pe.edu.utp.poo.api.Evaluator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EvaluatorTest {

    @Test
    void testPolimorfismo() {
        Evaluator evaluadorSintaxis = new SyntaxEvaluator();
        Evaluator evaluadorEstilo = new StyleEvaluator();

        String codigoDePrueba = "public class Hola {\n\t int x = 5;\n}";

        EvaluationResult<String> resultadoSintaxis = evaluadorSintaxis.evaluate(codigoDePrueba);
        EvaluationResult<String> resultadoEstilo = evaluadorEstilo.evaluate(codigoDePrueba);

        assertNotNull(resultadoSintaxis);
        assertNotNull(resultadoEstilo);

        // SyntaxEvaluator otorga 50 por llaves '{ }' y 50 por punto y coma ';' -> 100.0
        assertEquals(100.0, resultadoSintaxis.getScore());

        // StyleEvaluator otorga 90.0 cuando detecta identificadores en camelCase/minúsculas en código corto
        assertEquals(90.0, resultadoEstilo.getScore());
    }
}