package org.example.model;

public record StructureMetrics(
        int classCount,
        int maxDepth,
        double averageDepth,
        double averageFields
) {
}

