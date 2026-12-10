\# Motor de Evaluación Adaptativo (Java + Scala)



Sistema multimodular construido en \*\*Java 21\*\* y \*\*Scala 3.3.4\*\* con \*\*Maven\*\*, capaz de seleccionar y cambiar automáticamente en tiempo de ejecución la estrategia de evaluación de envíos de código fuente según el escenario y las métricas de contexto (`ExecutionContext`), registrando cada decisión y resultado en una base de datos \*\*SQLite\*\* mediante \*\*JDBC\*\*.



\---



\## Arquitectura Multimodular



El proyecto está organizado en 7 módulos Maven bajo el proyecto padre `motor--evaluacion`:



| Módulo | Responsabilidad |

| :--- | :--- |

| `plugin-api` | Contrato principal (`Evaluator`), contexto de ejecución (`ExecutionContext`) y resultado genérico (`EvaluationResult<T>`). |

| `domain` | Entidades del dominio (`Submission`, `DecisionRecord`), interfaz funcional de adaptación (`AdaptationRule`) y reglas/escenarios (`EvaluationRules`, `MetricasYReglas`). |

| `adaptive-core` | Núcleo adaptativo (`AdaptiveEngine` y `PluginReflectionLoader`) que carga plugins por Reflection, evalúa métricas/contexto y mide el tiempo en nanosegundos. |

| `plugins-java` | Implementaciones en Java del contrato `Evaluator` (`AbstractCodeEvaluator`, `StyleEvaluator` y `SyntaxEvaluator`) con pruebas unitarias en JUnit 5. |

| `plugins-scala` | Implementación interoperable en Scala 3 (`ScalaDeepEvaluator`) para análisis estructural profundo sobre la misma JVM. |

| `persistence` | Repositorio JDBC en SQLite (`DecisionRepository`) encargado de inicializar el esquema y ejecutar operaciones CRUD sobre `DecisionRecord`. |

| `launcher` | Punto de entrada (`Main`) que carga los plugins desde `plugins.json`, ejecuta los tres escenarios por defecto y guarda los resultados en SQLite. |



\---



\## Diagrama de Clases UML



```mermaid

classDiagram

&#x20;   direction TB



&#x20;   class Evaluator {

&#x20;       <<interfaz>>

&#x20;       +id() String

&#x20;       +soporta(contexto ExecutionContext) boolean

&#x20;       +evaluar(codigoFuente String) EvaluationResult\~?\~

&#x20;   }



&#x20;   class EvaluationResult\~T\~ {

&#x20;       -puntaje double

&#x20;       -retroalimentacion String

&#x20;       -detalles T

&#x20;       +obtenerPuntaje() double

&#x20;       +obtenerRetroalimentacion() String

&#x20;       +obtenerDetalles() T

&#x20;   }



&#x20;   class ExecutionContext {

&#x20;       -escenario String

&#x20;       -nivelCarga double

&#x20;       -exigencia double

&#x20;       +obtenerEscenario() String

&#x20;       +obtenerNivelCarga() double

&#x20;       +obtenerExigencia() double

&#x20;   }



&#x20;   class Submission {

&#x20;       -id String

&#x20;       -idEstudiante String

&#x20;       -codigoFuente String

&#x20;       +obtenerId() String

&#x20;       +obtenerIdEstudiante() String

&#x20;       +obtenerCodigoFuente() String

&#x20;   }



&#x20;   class DecisionRecord {

&#x20;       -idEnvio String

&#x20;       -escenario String

&#x20;       -idEstrategia String

&#x20;       -motivo String

&#x20;       -puntaje double

&#x20;       -duracionNanos long

&#x20;       -marcaTiempo Instant

&#x20;       +obtenerIdEnvio() String

&#x20;       +obtenerEscenario() String

&#x20;       +obtenerIdEstrategia() String

&#x20;       +obtenerMotivo() String

&#x20;       +obtenerPuntaje() double

&#x20;       +obtenerDuracionNanos() long

&#x20;       +obtenerMarcaTiempo() Instant

&#x20;   }



&#x20;   class AdaptationRule {

&#x20;       <<interfaz funcional>>

&#x20;       +seleccionarEstrategia(contexto ExecutionContext) String

&#x20;   }



&#x20;   class EvaluationRules {

&#x20;       +decidirEstrategia(contexto ExecutionContext)$ String

&#x20;       +escenariosPorDefecto()$ List\~ExecutionContext\~

&#x20;   }



&#x20;   class AdaptiveEngine {

&#x20;       -evaluadores List\~Evaluator\~

&#x20;       -regla AdaptationRule

&#x20;       +AdaptiveEngine(evaluadores List\~Evaluator\~)

&#x20;       +AdaptiveEngine(evaluadores List\~Evaluator\~, regla AdaptationRule)

&#x20;       +evaluarEnvio(envio Submission, contexto ExecutionContext) DecisionRecord

&#x20;   }



&#x20;   class StyleEvaluator {

&#x20;       +id() String

&#x20;       +soporta(contexto ExecutionContext) boolean

&#x20;       +evaluar(codigoFuente String) EvaluationResult\~String\~

&#x20;   }



&#x20;   class SyntaxEvaluator {

&#x20;       +id() String

&#x20;       +soporta(contexto ExecutionContext) boolean

&#x20;       +evaluar(codigoFuente String) EvaluationResult\~String\~

&#x20;   }



&#x20;   class ScalaDeepEvaluator {

&#x20;       +id() String

&#x20;       +soporta(contexto ExecutionContext) boolean

&#x20;       +evaluar(codigoFuente String) EvaluationResult\~String\~

&#x20;   }



&#x20;   class DecisionRepository {

&#x20;       -urlJdbc String

&#x20;       +DecisionRepository(rutaArchivoBd String)

&#x20;       -inicializarEsquema() void

&#x20;       +guardar(registro DecisionRecord) void

&#x20;       +listarTodos() List\~DecisionRecord\~

&#x20;   }



&#x20;   class Main {

&#x20;       +main(args String\[])$ void

&#x20;   }



&#x20;   Evaluator ..> ExecutionContext : usa

&#x20;   Evaluator ..> EvaluationResult : devuelve

&#x20;   StyleEvaluator ..|> Evaluator : implementa

&#x20;   SyntaxEvaluator ..|> Evaluator : implementa

&#x20;   ScalaDeepEvaluator ..|> Evaluator : implementa



&#x20;   AdaptationRule ..> ExecutionContext : evalúa

&#x20;   EvaluationRules ..> ExecutionContext : define / decide

&#x20;   AdaptiveEngine --> Evaluator : selecciona y ejecuta

&#x20;   AdaptiveEngine --> AdaptationRule : aplica regla

&#x20;   AdaptiveEngine ..> Submission : lee

&#x20;   AdaptiveEngine ..> DecisionRecord : genera



&#x20;   DecisionRepository ..> DecisionRecord : guarda y consulta (SQLite)



&#x20;   Main ..> Evaluator : registra

&#x20;   Main ..> AdaptiveEngine : coordina

&#x20;   Main ..> Submission : crea envío

&#x20;   Main ..> EvaluationRules : carga escenarios

&#x20;   Main ..> DecisionRepository : persiste resultados

&#x20;   Main ..> StyleEvaluator : instancia

&#x20;   Main ..> SyntaxEvaluator : instancia

&#x20;   Main ..> ScalaDeepEvaluator : instancia

```



\---



\## Compilación, Pruebas y Ejecución



```powershell

.\\mvnw.cmd clean verify

.\\mvnw.cmd -pl launcher exec:java

```

