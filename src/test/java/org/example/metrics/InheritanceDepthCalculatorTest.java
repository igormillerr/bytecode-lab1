package org.example.metrics;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.objectweb.asm.Opcodes;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InheritanceDepthCalculatorTest {

    @Test
    void depthWithCycle() {
        ClassInfo first = type("A", "B");
        ClassInfo second = type("B", "A");
        InheritanceDepthCalculator calculator = new InheritanceDepthCalculator(
                Map.of(first.name(), first, second.name(), second)
        );

        assertThrows(IllegalArgumentException.class, () -> calculator.depth(first.name()));
    }

    @Test
    void depthWithUnknownClass() {
        InheritanceDepthCalculator calculator = new InheritanceDepthCalculator(Map.of());

        assertThrows(IllegalArgumentException.class, () -> calculator.depth("Missing"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "external/Base")
    void depthWithoutParentInJar(String parentName) {
        ClassInfo root = type("Root", parentName);
        InheritanceDepthCalculator calculator = new InheritanceDepthCalculator(
                Map.of(root.name(), root)
        );

        assertEquals(0, calculator.depth(root.name()));
    }

    private static ClassInfo type(String name, String parentName) {
        return new ClassInfo(
                name, parentName, List.of(), Opcodes.ACC_PUBLIC,
                0, List.of(), new AbcMetrics(0, 0, 0)
        );
    }
}
