package utp.edu.pe.plugins.scala

import pe.edu.utp.poo.api.{EvaluationResult, Evaluator, ExecutionContext}

class ScalaDeepEvaluator extends Evaluator:
  override def id(): String = "scala-deep-evaluator"

  override def supports(context: ExecutionContext): Boolean =
    context != null

  override def evaluate(submission: String): EvaluationResult[String] =
    val text = Option(submission).getOrElse("")
    if text.trim.isEmpty then
      new EvaluationResult[String](0.0, "ScalaDeepEvaluator: envio vacio.", "SCALA_EMPTY")
    else
      val lines = text.linesIterator.toList
      val nonEmptyLines = lines.count(_.trim.nonEmpty)
      val avgLineLen = if nonEmptyLines == 0 then 0.0 else text.length.toDouble / nonEmptyLines
      val penalty = if avgLineLen > 100.0 then 15.0 else 0.0
      val rawScore = math.max(0.0, math.min(100.0, 95.0 - penalty))
      val rounded = math.round(rawScore * 10.0) / 10.0
      new EvaluationResult[String](
        rounded,
        s"Scala 3 analisis profundo: $nonEmptyLines lineas utiles, prom=${math.round(avgLineLen * 10.0) / 10.0} chars.",
        "SCALA_DEEP_OK"
      )
