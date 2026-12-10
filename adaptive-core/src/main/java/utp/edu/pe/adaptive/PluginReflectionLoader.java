package utp.edu.pe.adaptive;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import pe.edu.utp.poo.api.Evaluator;

public final class PluginReflectionLoader {
    private static final Pattern CLASS_NAME_PATTERN =
            Pattern.compile("\"([a-zA-Z0-9_.$]+)\"");

    private PluginReflectionLoader() {
    }

    public static List<Evaluator> cargarDesdeJson(Path rutaJson) {
        try {
            String contenido = Files.readString(rutaJson, StandardCharsets.UTF_8);
            List<String> nombresClase = extraerNombresClase(contenido);
            return instanciarEvaluadores(nombresClase);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo de plugins: " + rutaJson, e);
        }
    }

    public static List<Evaluator> instanciarEvaluadores(List<String> nombresClase) {
        List<Evaluator> cargados = new ArrayList<>();
        for (String nombreClase : nombresClase) {
            cargados.add(construirEvaluador(nombreClase));
        }
        return List.copyOf(cargados);
    }

    public static Evaluator construirEvaluador(String nombreClase) {
        try {
            Class<?> rawClass = Class.forName(nombreClase);
            if (!Evaluator.class.isAssignableFrom(rawClass)) {
                throw new IllegalArgumentException("La clase no implementa Evaluator: " + nombreClase);
            }
            if (rawClass.isInterface() || Modifier.isAbstract(rawClass.getModifiers())) {
                throw new IllegalArgumentException("La clase no es instanciable: " + nombreClase);
            }
            Constructor<?> constructor = rawClass.getDeclaredConstructor();
            if (!Modifier.isPublic(constructor.getModifiers())) {
                constructor.setAccessible(true);
            }
            Object instancia = constructor.newInstance();
            return Evaluator.class.cast(instancia);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Error cargando plugin via Reflection: " + nombreClase, e);
        }
    }

    private static List<String> extraerNombresClase(String json) {
        List<String> clases = new ArrayList<>();
        Matcher matcher = CLASS_NAME_PATTERN.matcher(json);
        while (matcher.find()) {
            String candidato = matcher.group(1);
            if (candidato.contains(".")) {
                clases.add(candidato);
            }
        }
        return clases;
    }
}
