package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AbcMetrics(
        long a,
        long b,
        long c
) {

    @JsonProperty("value")
    public double value() {
        return Math.hypot(Math.hypot(a, b), c);
    }

    @Override
    public String toString() {
        return "AbcMetrics[a=" + a + ", b=" + b + ", c=" + c + ", value=" + value() + "]";
    }

}
