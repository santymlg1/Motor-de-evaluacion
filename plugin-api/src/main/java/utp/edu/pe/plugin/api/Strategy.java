package pe.edu.utp.poo.api;

public interface Strategy<I, O> {
    String id();

    boolean supports(ExecutionContext context);

    EvaluationResult<O> execute(I input, ExecutionContext context);
}