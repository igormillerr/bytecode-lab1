package org.example.metrics;

import org.example.model.ClassInfo;
import org.example.model.MethodCall;
import org.example.model.MethodInfo;
import org.objectweb.asm.Opcodes;

import java.util.List;
import java.util.Map;

public class MethodsCalculator {

    private final AncestorResolver ancestors;
    private final ReturnTypeCompatibility returnTypes;

    public MethodsCalculator(Map<String, ClassInfo> classes) {
        ancestors = new AncestorResolver(classes);
        returnTypes = new ReturnTypeCompatibility(ancestors);
    }

    public int count(ClassInfo info) {
        List<ClassInfo> parentTypes = ancestors.resolve(info.name());
        int result = 0;

        for (MethodInfo method : info.methods()) {
            if (!method.isOverrideCandidate()) {
                continue;
            }

            boolean overrides = parentTypes.stream()
                    .anyMatch(parent -> parent.methods().stream()
                            .anyMatch(parentMethod -> matches(
                                    info, method, parent, parentMethod
                            )));

            if (overrides) {
                result++;
            }
        }

        return result;
    }

    private boolean matches(
            ClassInfo child,
            MethodInfo childMethod,
            ClassInfo parent,
            MethodInfo parentMethod
    ) {
        if (!parentMethod.isOverrideCandidate()
                || !parentMethod.isAccessibleToSubclass(parent.name(), child.name())) {
            return false;
        }

        if (childMethod.hasSameNameAndParameters(parentMethod)
                && returnTypes.isCompatible(childMethod, parentMethod)) {
            return true;
        }

        return matchesThroughBridge(child, childMethod, parentMethod);
    }

    private boolean matchesThroughBridge(
            ClassInfo child,
            MethodInfo childMethod,
            MethodInfo parentMethod
    ) {
        MethodCall target = new MethodCall(
                child.name(), childMethod.name(), childMethod.descriptor()
        );

        for (MethodInfo bridge : child.methods()) {
            if (!bridge.isBridge() || (bridge.access() & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) != 0) {
                continue;
            }

            if (bridge.name().equals(parentMethod.name())
                    && bridge.descriptor().equals(parentMethod.descriptor())
                    && bridge.bridgeCalls().contains(target)) {
                return true;
            }
        }

        return false;
    }

}
