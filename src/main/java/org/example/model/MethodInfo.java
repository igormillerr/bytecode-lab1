package org.example.model;

import java.util.List;

public record MethodInfo(
        String name,
        String descriptor,
        int access,
        List<MethodCall> bridgeCalls
) {

    public MethodInfo {
        bridgeCalls = List.copyOf(bridgeCalls);
    }

    public MethodInfo(String name, String descriptor, int access) {
        this(name, descriptor, access, List.of());
    }

    public boolean isBridge() {
        return (access & org.objectweb.asm.Opcodes.ACC_BRIDGE) != 0;
    }

    public boolean isOverrideCandidate() {
        int excludedFlags = org.objectweb.asm.Opcodes.ACC_STATIC
                | org.objectweb.asm.Opcodes.ACC_PRIVATE
                | org.objectweb.asm.Opcodes.ACC_SYNTHETIC
                | org.objectweb.asm.Opcodes.ACC_BRIDGE;

        return !name.equals("<init>")
                && !name.equals("<clinit>")
                && (access & excludedFlags) == 0;
    }

    public boolean hasSameNameAndParameters(MethodInfo other) {
        return name.equals(other.name()) && java.util.Arrays.equals(
                org.objectweb.asm.Type.getArgumentTypes(descriptor),
                org.objectweb.asm.Type.getArgumentTypes(other.descriptor())
        );
    }

    public boolean isAccessibleToSubclass(String declaringClassName, String subclassName) {
        if ((access & org.objectweb.asm.Opcodes.ACC_PRIVATE) != 0) {
            return false;
        }

        int publicOrProtected = org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_PROTECTED;
        if ((access & publicOrProtected) != 0) {
            return true;
        }

        return packageName(declaringClassName).equals(packageName(subclassName));
    }

    private static String packageName(String className) {
        int separator = className.lastIndexOf('/');
        return separator == -1
                ? ""
                : className.substring(0, separator);
    }

}
