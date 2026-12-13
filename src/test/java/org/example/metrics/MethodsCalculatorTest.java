package org.example.metrics;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.example.model.MethodInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.objectweb.asm.Opcodes.*;

class MethodsCalculatorTest {

    @Test
    void countWithOverload() {
        ClassInfo parent = type(
                "Parent", "java/lang/Object", List.of(), ACC_PUBLIC,
                new MethodInfo("run", "(I)V", ACC_PUBLIC)
        );
        ClassInfo child = type(
                "Child", "Parent", List.of(), ACC_PUBLIC,
                new MethodInfo("run", "(I)V", ACC_PUBLIC),
                new MethodInfo("run", "(Ljava/lang/String;)V", ACC_PUBLIC)
        );

        MethodsCalculator calculator = new MethodsCalculator(Map.of(
                parent.name(), parent,
                child.name(), child
        ));

        assertEquals(1, calculator.count(child));
    }

    @Test
    void countWithTwoInterfaceContracts() {
        ClassInfo first = type(
                "First", "java/lang/Object", List.of(),
                ACC_PUBLIC | ACC_INTERFACE | ACC_ABSTRACT,
                new MethodInfo("run", "()V", ACC_PUBLIC | ACC_ABSTRACT)
        );
        ClassInfo second = type(
                "Second", "java/lang/Object", List.of(),
                ACC_PUBLIC | ACC_INTERFACE | ACC_ABSTRACT,
                new MethodInfo("run", "()V", ACC_PUBLIC | ACC_ABSTRACT)
        );
        ClassInfo child = type(
                "Child", "java/lang/Object",
                List.of("First", "Second"), ACC_PUBLIC,
                new MethodInfo("run", "()V", ACC_PUBLIC)
        );

        MethodsCalculator calculator = new MethodsCalculator(Map.of(
                first.name(), first,
                second.name(), second,
                child.name(), child
        ));

        assertEquals(1, calculator.count(child));
    }

    @Test
    void countWithCovariantReturn() {
        ClassInfo parent = type(
                "Parent", "java/lang/Object", List.of(), ACC_PUBLIC,
                new MethodInfo("get", "()Ljava/lang/Object;", ACC_PUBLIC)
        );
        ClassInfo child = type(
                "Child", "Parent", List.of(), ACC_PUBLIC,
                new MethodInfo("get", "()Ljava/lang/String;", ACC_PUBLIC),
                new MethodInfo(
                        "get", "()Ljava/lang/Object;",
                        ACC_PUBLIC | ACC_BRIDGE | ACC_SYNTHETIC
                )
        );

        MethodsCalculator calculator = new MethodsCalculator(Map.of(
                parent.name(), parent,
                child.name(), child
        ));

        assertEquals(1, calculator.count(child));
    }

    private static ClassInfo type(
            String name,
            String superName,
            List<String> interfaces,
            int access,
            MethodInfo... methods
    ) {
        return new ClassInfo(
                name,
                superName,
                interfaces,
                access,
                0,
                List.of(methods),
                new AbcMetrics(0, 0, 0)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "same/Parent, same/Child, 1",
            "first/Parent, second/Child, 0"
    })
    void countWithPackagePrivateMethod(
            String parentName,
            String childName,
            int expectedCount
    ) {
        ClassInfo parent = type(
                parentName, "java/lang/Object", List.of(), ACC_PUBLIC,
                new MethodInfo("run", "()V", 0)
        );
        ClassInfo child = type(
                childName, parentName, List.of(), ACC_PUBLIC,
                new MethodInfo("run", "()V", ACC_PUBLIC)
        );

        MethodsCalculator calculator = new MethodsCalculator(Map.of(
                parent.name(), parent,
                child.name(), child
        ));

        assertEquals(expectedCount, calculator.count(child));
    }

    @ParameterizedTest
    @ValueSource(ints = {
            ACC_STATIC,
            ACC_PRIVATE,
            ACC_SYNTHETIC,
            ACC_BRIDGE | ACC_SYNTHETIC
    })
    void countWithExcludedMethod(int excludedFlag) {
        ClassInfo contract = type(
                "Contract", "java/lang/Object", List.of(),
                ACC_PUBLIC | ACC_INTERFACE | ACC_ABSTRACT,
                new MethodInfo("run", "()V", ACC_PUBLIC | ACC_ABSTRACT)
        );
        ClassInfo child = type(
                "Child", "java/lang/Object",
                List.of("Contract"), ACC_PUBLIC,
                new MethodInfo("run", "()V", excludedFlag)
        );

        MethodsCalculator calculator = new MethodsCalculator(Map.of(
                contract.name(), contract,
                child.name(), child
        ));

        assertEquals(0, calculator.count(child));
    }


}