package pe.edu.utp.poo.api;

public interface Evaluator extends Strategy<String, String> {
    EvaluationResult<String> evaluate(String submission);

    @Override
    default EvaluationResult<String> execute(String input, ExecutionContext context) {
        return evaluate(input);
    }
}