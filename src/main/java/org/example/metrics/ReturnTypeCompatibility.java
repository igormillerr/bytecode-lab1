package org.example.metrics;

import org.example.model.MethodInfo;
import org.objectweb.asm.Type;

public class ReturnTypeCompatibility {

    private final AncestorResolver ancestors;

    public ReturnTypeCompatibility(AncestorResolver ancestors) {
        this.ancestors = ancestors;
    }

    public boolean isCompatible(MethodInfo childMethod, MethodInfo parentMethod) {
        Type child = Type.getReturnType(childMethod.descriptor());
        Type parent = Type.getReturnType(parentMethod.descriptor());

        return isSubtype(child, parent);
    }

    private boolean isSubtype(Type child, Type parent) {
        if (child.equals(parent)) {
            return true;
        }

        if (!isReference(child) || !isReference(parent)) {
            return false;
        }

        if (parent.getSort() == Type.OBJECT && parent.getInternalName().equals("java/lang/Object")) {
            return true;
        }

        if (child.getSort() == Type.ARRAY) {
            if (parent.getSort() == Type.OBJECT) {
                String name = parent.getInternalName();
                return name.equals("java/lang/Cloneable") || name.equals("java/io/Serializable");
            }

            if (parent.getSort() == Type.ARRAY) {
                Type childComponent = Type.getType(child.getDescriptor().substring(1));
                Type parentComponent = Type.getType(parent.getDescriptor().substring(1));

                return isSubtype(childComponent, parentComponent);
            }

            return false;
        }

        if (parent.getSort() == Type.ARRAY) {
            return false;
        }

        if (!ancestors.contains(child.getInternalName())) {
            return false;
        }

        return ancestors.resolve(child.getInternalName()).stream().anyMatch(info ->
                        info.name().equals(parent.getInternalName())
        );
    }

    private boolean isReference(Type type) {
        return type.getSort() == Type.OBJECT || type.getSort() == Type.ARRAY;
    }

}
