package utp.edu.pe.launcher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import pe.edu.utp.poo.api.Evaluator;
import pe.edu.utp.poo.api.ExecutionContext;
import utp.edu.pe.adaptive.AdaptiveEngine;
import utp.edu.pe.adaptive.PluginReflectionLoader;
import utp.edu.pe.domain.DecisionRecord;
import utp.edu.pe.domain.MetricasYReglas;
import utp.edu.pe.domain.Submission;
import utp.edu.pe.persistence.DecisionRepository;

public final class Main {
    public static void main(String[] args) {
        List<Evaluator> evaluators = cargarEvaluadores();
        AdaptiveEngine engine = new AdaptiveEngine(evaluators);

        String dbFile = System.getenv().getOrDefault("DB_PATH", Path.of("target", "evaluaciones.db").toString());
        prepararDirectorioBd(dbFile);
        DecisionRepository repository = new DecisionRepository(dbFile);

        Submission envio = new Submission(
                "ENV-001",
                "EST-2026",
                "public class Ejemplo { public static void main(String[] args) { int total = 10; } }"
        );

        for (ExecutionContext ctx : MetricasYReglas.tresEscenarios()) {
            DecisionRecord registro = engine.evaluateSubmission(envio, ctx);
            repository.save(registro);
            System.out.printf("[%s] estrategia=%s | puntaje=%.1f | detalle=%s%n",
                    registro.getScenario(),
                    registro.getStrategyId(),
                    registro.getScore(),
                    registro.getReason());
        }

        System.out.println("Total registros guardados en SQLite: " + repository.findAll().size());
    }

    private static List<Evaluator> cargarEvaluadores() {
        Path desdeRaiz = Path.of("launcher", "src", "main", "resources", "plugins.json");
        Path desdeModulo = Path.of("src", "main", "resources", "plugins.json");

        if (Files.exists(desdeRaiz)) {
            return PluginReflectionLoader.cargarDesdeJson(desdeRaiz);
        }
        if (Files.exists(desdeModulo)) {
            return PluginReflectionLoader.cargarDesdeJson(desdeModulo);
        }

        try (InputStream in = Main.class.getResourceAsStream("/plugins.json")) {
            if (in != null) {
                Path temporal = Files.createTempFile("plugins-config-", ".json");
                temporal.toFile().deleteOnExit();
                Files.writeString(temporal, new String(in.readAllBytes(), StandardCharsets.UTF_8));
                return PluginReflectionLoader.cargarDesdeJson(temporal);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar plugins.json desde recursos", e);
        }

        throw new IllegalStateException(
                "No se encontro plugins.json en " + desdeRaiz.toAbsolutePath() + " ni en " + desdeModulo.toAbsolutePath()
        );
    }

    private static void prepararDirectorioBd(String dbFile) {
        Path rutaBd = Path.of(dbFile);
        Path padre = rutaBd.getParent();
        if (padre != null) {
            try {
                Files.createDirectories(padre);
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo crear el directorio de la BD: " + padre, e);
            }
        }
    }
}