package org.example.model;

public record ClassMetrics(
        String name,
        int inheritanceDepth,
        int fieldCount,
        int overriddenMethodCount,
        AbcMetrics abc
) {
}
