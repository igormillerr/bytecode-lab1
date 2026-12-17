package org.example.visitor;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.example.model.MethodCall;
import org.example.model.MethodInfo;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.List;

public class ClassInfoCollector extends ClassVisitor {

    private final List<AbcMethodVisitor> methodVisitors = new ArrayList<>();

    private String name;
    private String superName;
    private List<String> interfaces;
    private int access;
    private int fieldCount;
    private final List<MethodInfo> methods = new ArrayList<>();


    public ClassInfoCollector() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        this.name = name;
        this.superName = superName;
        this.interfaces = interfaces == null
                ? List.of()
                : List.copyOf(java.util.Arrays.asList(interfaces));
        this.access = access;
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
        fieldCount++;
        return null;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        AbcMethodVisitor visitor = new AbcMethodVisitor();
        methodVisitors.add(visitor);

        return new MethodVisitor(Opcodes.ASM9, visitor) {
            private final List<MethodCall> bridgeCalls = new ArrayList<>();

            @Override
            public void visitMethodInsn(
                    int opcode,
                    String owner,
                    String calledName,
                    String calledDescriptor,
                    boolean isInterface
            ) {
                if ((access & Opcodes.ACC_BRIDGE) != 0
                        && opcode != Opcodes.INVOKESTATIC
                        && calledName.equals(name)) {
                    bridgeCalls.add(new MethodCall(owner, calledName, calledDescriptor));
                }

                super.visitMethodInsn(opcode, owner, calledName, calledDescriptor, isInterface);
            }

            @Override
            public void visitEnd() {
                methods.add(new MethodInfo(name, descriptor, access, bridgeCalls));
                super.visitEnd();
            }
        };
    }

    public ClassInfo getClassInfo() {
        long a = 0;
        long b = 0;
        long c = 0;

        for (AbcMethodVisitor visitor : methodVisitors) {
            AbcMetrics metrics = visitor.getMetrics();
            a += metrics.a();
            b += metrics.b();
            c += metrics.c();
        }
        return new ClassInfo(name, superName, interfaces, access, fieldCount, methods, new AbcMetrics(a, b, c));
    }

}
