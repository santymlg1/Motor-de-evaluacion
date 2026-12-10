package utp.edu.pe.domain;

import pe.edu.utp.poo.api.ExecutionContext;

@FunctionalInterface
public interface AdaptationRule {
    String selectStrategyId(ExecutionContext context);
}
