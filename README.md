# Motor de Evaluación Adaptativo (Java 21 + Scala 3)

Sistema multimodular desarrollado en **Java 21** y **Scala 3.3.4** con **Maven**, diseñado para seleccionar y cambiar dinámicamente en tiempo de ejecución la estrategia de evaluación de código fuente según las condiciones del entorno (`ExecutionContext`) y registrar cada decisión en **SQLite** mediante **JDBC**.

---

## Propósito y Funcionamiento

En plataformas de evaluación automática de código, aplicar siempre un análisis profundo puede saturar el servidor bajo alta demanda, mientras que usar solo reglas básicas pierde precisión cuando se requiere rigor académico. Este motor resuelve ese problema adaptando su comportamiento en tiempo real:

1. **Carga dinámica de plugins (`Reflection`):** `PluginReflectionLoader` lee `launcher/src/main/resources/plugins.json` e instancia dinámicamente los evaluadores disponibles en Java y Scala sin acoplamiento rígido.
2. **Evaluación de contexto (`AdaptationRule`):** `AdaptiveEngine` analiza el escenario, la carga del sistema (`nivelCarga`) y el nivel de rigor (`exigencia`) para elegir la estrategia adecuada.
3. **Interoperabilidad JVM (`Java + Scala`):** Combina evaluadores escritos en Java (`StyleEvaluator`, `SyntaxEvaluator`) con un analizador estructural profundo en Scala 3 (`ScalaDeepEvaluator`) ejecutándose en la misma máquina virtual.
4. **Auditoría y persistencia (`SQLite + JDBC`):** Cada evaluación genera un `DecisionRecord` con el motivo de la selección, el puntaje obtenido y el tiempo de ejecución medido en nanosegundos (`System.nanoTime()`), almacenándolo en SQLite mediante `DecisionRepository`.

---

## Arquitectura Multimodular

| Módulo | Responsabilidad |
| :--- | :--- |
| `plugin-api` | Contrato principal (`Evaluator`), contexto de ejecución (`ExecutionContext`) y resultado genérico (`EvaluationResult<T>`). |
| `domain` | Entidades (`Submission`, `DecisionRecord`), interfaz funcional (`AdaptationRule`) y reglas de decisión (`EvaluationRules`, `MetricasYReglas`). |
| `adaptive-core` | Motor adaptativo (`AdaptiveEngine`) y cargador dinámico (`PluginReflectionLoader`) con pruebas unitarias. |
| `plugins-java` | Evaluadores en Java (`AbstractCodeEvaluator`, `StyleEvaluator`, `SyntaxEvaluator`) verificados con JUnit 5. |
| `plugins-scala` | Evaluador interoperable en Scala 3 (`ScalaDeepEvaluator`) para análisis estructural profundo. |
| `persistence` | Repositorio JDBC (`DecisionRepository`) con inicialización automática de esquema y operaciones CRUD en SQLite. |
| `launcher` | Clase principal (`Main`) que orquesta la carga de plugins, ejecuta los 3 escenarios de demostración y persiste resultados. |

---

## Diagrama de Clases UML

```mermaid
classDiagram
    direction TB

    class Evaluator {
        <<interface>>
        +id() String
        +soporta(contexto ExecutionContext) boolean
        +evaluar(codigoFuente String) EvaluationResult
    }

    class EvaluationResult {
        -puntaje double
        -retroalimentacion String
        -detalles Object
        +obtenerPuntaje() double
        +obtenerRetroalimentacion() String
        +obtenerDetalles() Object
    }

    class ExecutionContext {
        -escenario String
        -nivelCarga double
        -exigencia double
        +obtenerEscenario() String
        +obtenerNivelCarga() double
        +obtenerExigencia() double
    }

    class Submission {
        -id String
        -idEstudiante String
        -codigoFuente String
        +obtenerId() String
        +obtenerIdEstudiante() String
        +obtenerCodigoFuente() String
    }

    class DecisionRecord {
        -idEnvio String
        -escenario String
        -idEstrategia String
        -motivo String
        -puntaje double
        -duracionNanos long
        -marcaTiempo Instant
        +obtenerIdEnvio() String
        +obtenerEscenario() String
        +obtenerIdEstrategia() String
        +obtenerMotivo() String
        +obtenerPuntaje() double
        +obtenerDuracionNanos() long
        +obtenerMarcaTiempo() Instant
    }

    class AdaptationRule {
        <<interface>>
        +seleccionarEstrategia(contexto ExecutionContext) String
    }

    class EvaluationRules {
        +decidirEstrategia(contexto ExecutionContext) String
        +escenariosPorDefecto() List
    }

    class AdaptiveEngine {
        -evaluadores List
        -regla AdaptationRule
        +AdaptiveEngine(evaluadores List)
        +AdaptiveEngine(evaluadores List, regla AdaptationRule)
        +evaluarEnvio(envio Submission, contexto ExecutionContext) DecisionRecord
    }

    class StyleEvaluator {
        +id() String
        +soporta(contexto ExecutionContext) boolean
        +evaluar(codigoFuente String) EvaluationResult
    }

    class SyntaxEvaluator {
        +id() String
        +soporta(contexto ExecutionContext) boolean
        +evaluar(codigoFuente String) EvaluationResult
    }

    class ScalaDeepEvaluator {
        +id() String
        +soporta(contexto ExecutionContext) boolean
        +evaluar(codigoFuente String) EvaluationResult
    }

    class DecisionRepository {
        -urlJdbc String
        +DecisionRepository(rutaArchivoBd String)
        -inicializarEsquema() void
        +guardar(registro DecisionRecord) void
        +listarTodos() List
    }

    class Main {
        +main(args String[]) void
    }

    Evaluator ..> ExecutionContext : usa
    Evaluator ..> EvaluationResult : devuelve
    StyleEvaluator ..|> Evaluator : implementa
    SyntaxEvaluator ..|> Evaluator : implementa
    ScalaDeepEvaluator ..|> Evaluator : implementa

    AdaptationRule ..> ExecutionContext : evalua
    EvaluationRules ..> ExecutionContext : define / decide
    AdaptiveEngine --> Evaluator : selecciona y ejecuta
    AdaptiveEngine --> AdaptationRule : aplica regla
    AdaptiveEngine ..> Submission : lee
    AdaptiveEngine ..> DecisionRecord : genera

    DecisionRepository ..> DecisionRecord : guarda y consulta (SQLite)

    Main ..> Evaluator : registra
    Main ..> AdaptiveEngine : coordina
    Main ..> Submission : crea envio
    Main ..> EvaluationRules : carga escenarios
    Main ..> DecisionRepository : persiste resultados
    Main ..> StyleEvaluator : instancia
    Main ..> SyntaxEvaluator : instancia
    Main ..> ScalaDeepEvaluator : instancia
```

---

## Guía de Uso

### Requisitos
* **JDK 21 o superior** (validado en JDK 21 y JDK 26) configurado en la variable de entorno `JAVA_HOME`. Debe ser un **JDK completo** (con `javac`), no solo un JRE.
* **Maven:** No requiere instalación previa; el repositorio incluye Maven Wrapper (`.\mvnw.cmd` en Windows y `./mvnw` en Linux/macOS).

---

### 1. Clonar o descargar el repositorio

    git clone https://github.com/santymlg1/Motor-de-evaluacion.git
    cd Motor-de-evaluacion

---

### 2. Configurar `JAVA_HOME` (si aún no está configurado)

**En Windows (PowerShell):**

    $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"

**En Linux / macOS:**

    export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
    export PATH="$JAVA_HOME/bin:$PATH"

---

### 3. Compilar y ejecutar pruebas unitarias (JUnit 5)

**En Windows (PowerShell):**

    .\mvnw.cmd clean verify

**En Linux / macOS:**

    ./mvnw clean verify

*(El proceso debe finalizar con **`BUILD SUCCESS`** en los 7 módulos del sistema).*

---

### 4. Ejecutar el motor adaptativo con los 3 escenarios

**En Windows (PowerShell):**

    .\mvnw.cmd -pl launcher exec:java

**En Linux / macOS:**

    ./mvnw -pl launcher exec:java

---

### Escenarios ejecutados por defecto
* **Escenario 1 (`ESCENARIO_1_RAPIDO_ESTILO`):** Carga moderada y baja exigencia; activa `StyleEvaluator` (Java) para una revisión rápida de formato y convenciones.
* **Escenario 2 (`ESCENARIO_2_ALTA_CARGA_SINTAXIS`):** Alta demanda del sistema; activa `SyntaxEvaluator` (Java) para validar estructura sintáctica sin penalizar el rendimiento.
* **Escenario 3 (`ESCENARIO_3_PRECISION_SCALA`):** Alta exigencia de calidad; activa `ScalaDeepEvaluator` (Scala 3) para inspección estructural profunda.

### Solución rápida de problemas

* **Error `The JAVA_HOME environment variable is not defined correctly`:**
  Asegúrate de que `JAVA_HOME` apunte a la carpeta raíz de tu JDK completo (donde está `bin\javac.exe`), sin incluir `\bin` al final. En Windows (PowerShell), puedes fijarlo en la sesión actual y guardarlo de forma permanente ejecutando:

      $env:JAVA_HOME = "C:\Program Files\Java\jdk-26"
      $env:Path = "$env:JAVA_HOME\bin;$env:Path"
      [Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Java\jdk-26", "User")

  *(Reemplaza `jdk-26` por `jdk-21` u otra versión instalada según tu equipo).*

* **Base de datos SQLite:**
  El módulo `persistence` crea y gestiona automáticamente la base de datos local al ejecutarse; verifica tener permisos de escritura en la carpeta del proyecto.

### Solución rápida de problemas
* **Error con `JAVA_HOME`:** Verifica que `javac -version` funcione en tu terminal y que `JAVA_HOME` apunte a la carpeta raíz del JDK (no a `/bin`).
* **Base de datos SQLite:** El módulo `persistence` crea y gestiona automáticamente la base de datos local al ejecutarse; asegúrate de tener permisos de escritura en la carpeta del proyecto.

Si deseas Ver Una version anterior y mejorarla a tu gusto o usar de base el codigo mira el branch anterior
