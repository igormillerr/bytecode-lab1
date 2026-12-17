package org.example.metrics;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.example.model.StructureMetrics;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.objectweb.asm.Opcodes.*;

class StructureMetricsCalculatorTest {

    private final StructureMetricsCalculator calculator = new StructureMetricsCalculator();

    @Test
    void calculateForInheritanceChain() {
        ClassInfo a = new ClassInfo(
                "A", "external/Base", List.of(),
                ACC_PUBLIC, 1, List.of(), new AbcMetrics(0, 0, 0)
        );
        ClassInfo b = new ClassInfo(
                "B", "A", List.of(),
                ACC_PUBLIC, 2, List.of(), new AbcMetrics(0, 0, 0)
        );
        ClassInfo c = new ClassInfo(
                "C", "B", List.of(),
                ACC_PUBLIC, 4, List.of(), new AbcMetrics(0, 0, 0)
        );

        StructureMetrics result = calculator.calculate(Map.of("A", a, "B", b, "C", c));

        assertEquals(3, result.classCount());
        assertEquals(2, result.maxDepth());
        assertEquals(1.0, result.averageDepth(), 0.000001);
        assertEquals(7.0 / 3, result.averageFields(), 0.000001);
    }

    @Test
    void calculateWithInterfaceExcluded() {
        ClassInfo contract = new ClassInfo(
                "Contract", "java/lang/Object", List.of(),
                ACC_PUBLIC | ACC_INTERFACE | ACC_ABSTRACT,
                5, List.of(), new AbcMetrics(0, 0, 0)
        );
        ClassInfo implementation = new ClassInfo(
                "Implementation", "java/lang/Object",
                List.of("Contract"),
                ACC_PUBLIC, 2, List.of(), new AbcMetrics(0, 0, 0)
        );

        StructureMetrics result = calculator.calculate(Map.of("Contract", contract, "Implementation", implementation));

        assertEquals(1, result.classCount());
        assertEquals(0, result.maxDepth());
        assertEquals(0.0, result.averageDepth(), 0.000001);
        assertEquals(2.0, result.averageFields(), 0.000001);
    }

    @Test
    void calculateForEmptyInput() {
        StructureMetrics result = calculator.calculate(Map.of());

        assertEquals(0, result.classCount());
        assertEquals(0, result.maxDepth());
        assertEquals(0.0, result.averageDepth(), 0.000001);
        assertEquals(0.0, result.averageFields(), 0.000001);
    }

    @Test
    void calculateWithIndependentRoots() {
        ClassInfo firstRoot = new ClassInfo(
                "A", "external/Base", List.of(), ACC_PUBLIC,
                0, List.of(), new AbcMetrics(0, 0, 0)
        );
        ClassInfo child = new ClassInfo(
                "B", "A", List.of(), ACC_PUBLIC,
                0, List.of(), new AbcMetrics(0, 0, 0)
        );
        ClassInfo secondRoot = new ClassInfo(
                "C", "java/lang/Object", List.of(), ACC_PUBLIC,
                0, List.of(), new AbcMetrics(0, 0, 0)
        );

        StructureMetrics result = calculator.calculate(Map.of(
                firstRoot.name(), firstRoot,
                child.name(), child,
                secondRoot.name(), secondRoot
        ));

        assertEquals(3, result.classCount());
        assertEquals(1, result.maxDepth());
        assertEquals(1.0 / 3, result.averageDepth(), 0.000001);
    }

}
