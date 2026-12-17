package org.example.visitor;

import org.example.model.AbcMetrics;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class AbcMethodVisitor extends MethodVisitor {

    private long a;
    private long b;
    private long c;

    public AbcMethodVisitor() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visitVarInsn(int opcode, int varIndex) {
        switch (opcode) {
            case Opcodes.ISTORE,
                 Opcodes.LSTORE,
                 Opcodes.FSTORE,
                 Opcodes.DSTORE,
                 Opcodes.ASTORE -> a++;
        }
    }

    @Override
    public void visitMethodInsn(
            int opcode,
            String owner,
            String name,
            String descriptor,
            boolean isInterface
    ) {
        b++;
    }

    @Override
    public void visitInvokeDynamicInsn(
            String name,
            String descriptor,
            org.objectweb.asm.Handle bootstrapMethodHandle,
            Object... bootstrapMethodArguments
    ) {
        b++;
    }

    @Override
    public void visitJumpInsn(int opcode, Label label) {
        if ((opcode >= Opcodes.IFEQ && opcode <= Opcodes.IF_ACMPNE)
                || opcode == Opcodes.IFNULL
                || opcode == Opcodes.IFNONNULL) {
            c++;
        }
    }

    @Override
    public void visitTableSwitchInsn(
            int min,
            int max,
            Label defaultLabel,
            Label... labels
    ) {
        c++;
    }

    @Override
    public void visitLookupSwitchInsn(
            Label defaultLabel,
            int[] keys,
            Label[] labels
    ) {
        c++;
    }

    public AbcMetrics getMetrics() {
        return new AbcMetrics(a, b, c);
    }

}
