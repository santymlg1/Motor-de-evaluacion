package pe.edu.utp.poo.api;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class ExecutionContext {
    private final String scenario;
    private final double errorRate;
    private final long latencyMs;
    private final int inputLength;
    private final boolean highPrecisionRequired;
    private final Map<String, String> attributes;

    private ExecutionContext(Builder builder) {
        this.scenario = builder.scenario;
        this.errorRate = builder.errorRate;
        this.latencyMs = builder.latencyMs;
        this.inputLength = builder.inputLength;
        this.highPrecisionRequired = builder.highPrecisionRequired;
        this.attributes = Collections.unmodifiableMap(new HashMap<>(builder.attributes));
    }

    public String getScenario() {
        return scenario;
    }

    public double getErrorRate() {
        return errorRate;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public int getInputLength() {
        return inputLength;
    }

    public boolean isHighPrecisionRequired() {
        return highPrecisionRequired;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String scenario = "ESCENARIO_1_RAPIDO";
        private double errorRate = 0.0;
        private long latencyMs = 0L;
        private int inputLength = 0;
        private boolean highPrecisionRequired = false;
        private final Map<String, String> attributes = new HashMap<>();

        public Builder scenario(String scenario) {
            this.scenario = scenario;
            return this;
        }

        public Builder errorRate(double errorRate) {
            this.errorRate = errorRate;
            return this;
        }

        public Builder latencyMs(long latencyMs) {
            this.latencyMs = latencyMs;
            return this;
        }

        public Builder inputLength(int inputLength) {
            this.inputLength = inputLength;
            return this;
        }

        public Builder highPrecisionRequired(boolean highPrecisionRequired) {
            this.highPrecisionRequired = highPrecisionRequired;
            return this;
        }

        public Builder attribute(String key, String value) {
            this.attributes.put(key, value);
            return this;
        }

        public ExecutionContext build() {
            return new ExecutionContext(this);
        }
    }
}