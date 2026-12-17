package org.example.model;

import java.util.List;

public record ClassInfo(
        String name,
        String superName,
        List<String> interfaces,
        int access,
        int fieldCount,
        List<MethodInfo> methods,
        AbcMetrics abc
) {

    public ClassInfo {
        interfaces = List.copyOf(interfaces);
        methods = List.copyOf(methods);
    }

    public boolean isInterface() {
        return (access & org.objectweb.asm.Opcodes.ACC_INTERFACE) != 0;
    }

}
