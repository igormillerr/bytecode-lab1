package org.example.report.fixtures;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.example.model.MethodInfo;
import org.objectweb.asm.Opcodes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportFixtures {

    public static final String INPUT_FILE = "test-input.jar";
    public static final String CONTRACT_NAME = "Contract";

    public static Map<String, ClassInfo> types() {
        MethodInfo method = new MethodInfo("run", "()V", Opcodes.ACC_PUBLIC);
        ClassInfo parent = new ClassInfo(
                "A", "java/lang/Object", List.of(), Opcodes.ACC_PUBLIC,
                1, List.of(method), new AbcMetrics(3, 0, 0)
        );
        ClassInfo child = new ClassInfo(
                "B", "A", List.of(CONTRACT_NAME), Opcodes.ACC_PUBLIC,
                2, List.of(method), new AbcMetrics(0, 4, 0)
        );
        ClassInfo contract = new ClassInfo(
                CONTRACT_NAME, "java/lang/Object", List.of(),
                Opcodes.ACC_PUBLIC | Opcodes.ACC_INTERFACE | Opcodes.ACC_ABSTRACT,
                10, List.of(method), new AbcMetrics(0, 0, 12)
        );

        Map<String, ClassInfo> types = new LinkedHashMap<>();
        types.put(child.name(), child);
        types.put(contract.name(), contract);
        types.put(parent.name(), parent);
        return types;
    }

}
