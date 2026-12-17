package org.example.report;

import org.example.metrics.AbcMetricsCalculator;
import org.example.metrics.InheritanceDepthCalculator;
import org.example.metrics.MethodsCalculator;
import org.example.metrics.StructureMetricsCalculator;
import org.example.model.AnalysisReport;
import org.example.model.ClassInfo;
import org.example.model.ClassMetrics;
import org.example.model.InterfaceMetrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class ReportBuilder {

    public AnalysisReport build(String inputFile, Map<String, ClassInfo> types) {
        InheritanceDepthCalculator depthCalculator = new InheritanceDepthCalculator(types);
        MethodsCalculator methodsCalculator = new MethodsCalculator(types);
        StructureMetricsCalculator structureCalculator = new StructureMetricsCalculator();
        AbcMetricsCalculator abcCalculator = new AbcMetricsCalculator();

        List<ClassMetrics> classes = new ArrayList<>();
        List<InterfaceMetrics> interfaces = new ArrayList<>();

        List<ClassInfo> sortedTypes = types.values().stream()
                .sorted(Comparator.comparing(ClassInfo::name))
                .toList();

        long totalOverriddenMethods = 0;

        for (ClassInfo info : sortedTypes) {
            if (info.isInterface()) {
                interfaces.add(new InterfaceMetrics(info.name(), info.abc()));
                continue;
            }

            int overriddenMethods = methodsCalculator.count(info);
            totalOverriddenMethods += overriddenMethods;

            classes.add(new ClassMetrics(
                    info.name(),
                    depthCalculator.depth(info.name()),
                    info.fieldCount(),
                    overriddenMethods,
                    info.abc()
            ));
        }

        double averageOverriddenMethods = classes.isEmpty()
                ? 0.0
                : (double) totalOverriddenMethods / classes.size();

        return new AnalysisReport(
                inputFile,
                structureCalculator.calculate(types),
                averageOverriddenMethods,
                abcCalculator.calculate(types),
                classes,
                interfaces
        );
    }

}
