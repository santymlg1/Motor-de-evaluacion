\# Arquitectura del Motor de Evaluación Adaptativo



El sistema sigue una arquitectura multimodular Maven con Java 21 y Scala 3.3.4 sobre una única JVM:



\- \*\*Contrato (`plugin-api`):\*\* define `Evaluator`, `ExecutionContext` y `EvaluationResult<T>`.

\- \*\*Dominio (`domain`):\*\* define `Submission`, `DecisionRecord`, reglas (`EvaluationRules`, `MetricasYReglas`) y los tres escenarios base.

\- \*\*Núcleo adaptativo (`adaptive-core`):\*\* carga plugins dinámicamente con Java Reflection (`PluginReflectionLoader`) y selecciona estrategia en `AdaptiveEngine`.

\- \*\*Plugins (`plugins-java`, `plugins-scala`):\*\* implementan `Evaluator` con polimorfismo (`AbstractCodeEvaluator`, `StyleEvaluator`, `SyntaxEvaluator` y `ScalaDeepEvaluator`).

\- \*\*Persistencia (`persistence`):\*\* gestiona el esquema y operaciones CRUD en SQLite mediante JDBC (`DecisionRepository`).

\- \*\*Lanzador (`launcher`):\*\* orquesta la ejecución de los escenarios desde `Main`.


<!-- Documentacion tecnica de arquitectura multimodular -->

<!-- Documentacion tecnica de arquitectura multimodular -->
