package org.example.metrics;

import org.example.model.ClassInfo;
import org.example.model.StructureMetrics;

import java.util.Map;

public class StructureMetricsCalculator {

    public StructureMetrics calculate(Map<String, ClassInfo> classes) {
        var depthCalculator = new InheritanceDepthCalculator(classes);

        int classCount = 0;
        int maxDepth = 0;
        long totalDepth = 0;
        long totalFields = 0;

        for (var info : classes.values()) {
            if (info.isInterface()) {
                continue;
            }

            int depth = depthCalculator.depth(info.name());

            classCount++;
            maxDepth = Math.max(maxDepth, depth);
            totalDepth += depth;
            totalFields += info.fieldCount();
        }

        double averageDepth = classCount == 0
                ? 0.0
                : (double) totalDepth / classCount;

        double averageFields = classCount == 0
                ? 0.0
                : (double) totalFields / classCount;

        return new StructureMetrics(
                classCount,
                maxDepth,
                averageDepth,
                averageFields
        );
    }

}
